package com.example.util;

import com.google.gson.Gson;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * API响应工具类
 */
public class ApiResponse {
    private static final Gson gson = new Gson();

    /**
     * 成功响应
     */
    public static void success(HttpServletResponse response, Object data) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", data);
        
        response.getWriter().write(gson.toJson(result));
    }

    /**
     * 成功响应（带自定义消息）
     */
    public static void success(HttpServletResponse response, String message, Object data) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", message);
        result.put("data", data);
        
        response.getWriter().write(gson.toJson(result));
    }

    /**
     * 错误响应
     */
    public static void error(HttpServletResponse response, int code, String message) throws IOException {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", code);
        result.put("message", message);
        result.put("data", null);
        
        response.getWriter().write(gson.toJson(result));
    }

    /**
     * 未授权响应
     */
    public static void unauthorized(HttpServletResponse response, String message) throws IOException {
        error(response, 401, message);
    }

    /**
     * 禁止访问响应
     */
    public static void forbidden(HttpServletResponse response, String message) throws IOException {
        error(response, 403, message);
    }

    /**
     * 未找到响应
     */
    public static void notFound(HttpServletResponse response, String message) throws IOException {
        error(response, 404, message);
    }

    /**
     * 服务器错误响应
     */
    public static void serverError(HttpServletResponse response, String message) throws IOException {
        error(response, 500, message);
    }

    /**
     * 参数错误响应
     */
    public static void badRequest(HttpServletResponse response, String message) throws IOException {
        error(response, 400, message);
    }
}
