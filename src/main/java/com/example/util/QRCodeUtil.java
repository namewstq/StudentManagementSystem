package com.example.util;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * 二维码工具类
 */
public class QRCodeUtil {

    /**
     * 生成开门二维码内容
     * @param userId 用户ID
     * @param username 用户名
     * @param dormitoryNo 宿舍号
     * @param timestamp 时间戳
     * @return Base64编码的二维码内容
     */
    public static String generateQRCode(int userId, String username, String dormitoryNo, long timestamp) {
        // 构造JSON格式的数据
        String data = String.format("{\"userId\":%d,\"username\":\"%s\",\"dormitoryNo\":\"%s\",\"timestamp\":%d}",
                userId, username, dormitoryNo, timestamp);
        
        // Base64编码
        return Base64.getEncoder().encodeToString(data.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 解析二维码内容
     * @param qrCode Base64编码的二维码内容
     * @return 解析后的数据数组 [userId, username, dormitoryNo, timestamp]
     */
    public static String[] parseQRCode(String qrCode) {
        try {
            // Base64解码
            byte[] decodedBytes = Base64.getDecoder().decode(qrCode);
            String data = new String(decodedBytes, StandardCharsets.UTF_8);
            
            // 简单的JSON解析(不使用第三方库)
            String userId = extractJsonValue(data, "userId");
            String username = extractJsonValue(data, "username");
            String dormitoryNo = extractJsonValue(data, "dormitoryNo");
            String timestamp = extractJsonValue(data, "timestamp");
            
            return new String[]{userId, username, dormitoryNo, timestamp};
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 验证二维码是否过期
     * @param timestamp 二维码中的时间戳
     * @param expireSeconds 过期时间(秒)
     * @return true-未过期, false-已过期
     */
    public static boolean isQRCodeValid(long timestamp, int expireSeconds) {
        long currentTime = System.currentTimeMillis() / 1000;
        return (currentTime - timestamp) <= expireSeconds;
    }

    /**
     * 从简单的JSON字符串中提取值
     */
    private static String extractJsonValue(String json, String key) {
        String searchKey = "\"" + key + "\":";
        int startIndex = json.indexOf(searchKey);
        if (startIndex == -1) {
            return null;
        }
        
        startIndex += searchKey.length();
        int endIndex = json.indexOf(",", startIndex);
        if (endIndex == -1) {
            endIndex = json.indexOf("}", startIndex);
        }
        
        if (endIndex == -1) {
            return null;
        }
        
        String value = json.substring(startIndex, endIndex).trim();
        // 去除引号
        if (value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
        }
        
        return value;
    }
}
