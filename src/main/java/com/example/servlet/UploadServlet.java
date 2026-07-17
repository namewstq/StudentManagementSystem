package com.example.servlet;

import com.example.bean.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@WebServlet("/api/upload")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024, // 1MB
    maxFileSize = 1024 * 1024 * 10,   // 10MB
    maxRequestSize = 1024 * 1024 * 20 // 20MB
)
public class UploadServlet extends HttpServlet {
    private static final String UPLOAD_DIR = "uploads";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        
        // 检查用户登录
        User currentUser = (User) request.getSession().getAttribute("user");
        if (currentUser == null) {
            response.setStatus(401);
            response.getWriter().write("{\"success\":false,\"message\":\"请先登录\"}");
            return;
        }
        
        PrintWriter out = response.getWriter();
        
        try {
            // 获取上传的文件
            Part filePart = request.getPart("file");
            
            if (filePart == null || filePart.getSize() == 0) {
                out.print("{\"success\":false,\"message\":\"请选择要上传的文件\"}");
                return;
            }
            
            // 验证文件类型
            String fileName = filePart.getSubmittedFileName();
            if (!isImageFile(fileName)) {
                out.print("{\"success\":false,\"message\":\"只允许上传图片文件(jpg, jpeg, png, gif)\"}");
                return;
            }
            
            // 验证文件大小（10MB）
            if (filePart.getSize() > 10 * 1024 * 1024) {
                out.print("{\"success\":false,\"message\":\"文件大小不能超过10MB\"}");
                return;
            }
            
            // 获取上传目录的绝对路径
            String uploadPath = getUploadPath(request);
            
            // 确保目录存在
            Path uploadDir = Paths.get(uploadPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
            
            // 生成唯一文件名（添加日期前缀）
            String extension = getFileExtension(fileName);
            String datePrefix = java.time.LocalDate.now().toString().replace("-", "");
            String newFileName = datePrefix + "_" + UUID.randomUUID().toString() + "." + extension;
            
            // 保存文件
            Path filePath = uploadDir.resolve(newFileName);
            filePart.write(filePath.toString());
            
            // 构建访问URL
            String contextPath = request.getContextPath();
            String fileUrl = contextPath + "/api/images/" + newFileName;
            
            out.print("{\"success\":true,\"message\":\"上传成功\",\"url\":\"" + fileUrl + "\",\"fileName\":\"" + newFileName + "\",\"size\":" + filePart.getSize() + "}");
            
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(500);
            out.print("{\"success\":false,\"message\":\"上传失败：" + e.getMessage() + "\"}");
        }
    }

    /**
     * 验证是否为图片文件
     */
    private boolean isImageFile(String fileName) {
        if (fileName == null) {
            return false;
        }
        String lowerCaseFileName = fileName.toLowerCase();
        return lowerCaseFileName.endsWith(".jpg") ||
               lowerCaseFileName.endsWith(".jpeg") ||
               lowerCaseFileName.endsWith(".png") ||
               lowerCaseFileName.endsWith(".gif");
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }

    /**
     * 获取上传目录的绝对路径
     */
    private String getUploadPath(HttpServletRequest request) {
        return request.getServletContext().getRealPath("/") + UPLOAD_DIR;
    }
}
