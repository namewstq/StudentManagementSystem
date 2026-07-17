package com.example.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 图片访问Servlet - 提供上传的图片访问
 */
@WebServlet("/api/images/*")
public class ImageServlet extends HttpServlet {
    
    private static final String UPLOAD_DIR = "uploads";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String pathInfo = request.getPathInfo();
        
        if (pathInfo == null || pathInfo.equals("/")) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "图片不存在");
            return;
        }
        
        // 获取文件名
        String fileName = pathInfo.substring(1);
        
        // 安全检查：防止路径穿越
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "非法文件名");
            return;
        }
        
        // 获取文件路径
        String uploadPath = request.getServletContext().getRealPath("/") + UPLOAD_DIR;
        Path filePath = Paths.get(uploadPath, fileName);
        
        // 检查文件是否存在
        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "图片不存在");
            return;
        }
        
        // 根据文件扩展名设置 Content-Type
        String contentType = getContentType(fileName);
        response.setContentType(contentType);
        
        // 设置缓存头（图片缓存1天）
        response.setHeader("Cache-Control", "public, max-age=86400");
        response.setHeader("Expires", java.time.ZonedDateTime.now().plusDays(1)
                .format(java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME));
        
        // 读取并返回文件
        byte[] fileBytes = Files.readAllBytes(filePath);
        response.setContentLength(fileBytes.length);
        response.getOutputStream().write(fileBytes);
        response.getOutputStream().flush();
    }
    
    /**
     * 根据文件扩展名获取 Content-Type
     */
    private String getContentType(String fileName) {
        if (fileName == null) {
            return "application/octet-stream";
        }
        
        String lowerCaseFileName = fileName.toLowerCase();
        if (lowerCaseFileName.endsWith(".jpg") || lowerCaseFileName.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (lowerCaseFileName.endsWith(".png")) {
            return "image/png";
        } else if (lowerCaseFileName.endsWith(".gif")) {
            return "image/gif";
        } else if (lowerCaseFileName.endsWith(".bmp")) {
            return "image/bmp";
        } else if (lowerCaseFileName.endsWith(".webp")) {
            return "image/webp";
        } else {
            return "application/octet-stream";
        }
    }
}
