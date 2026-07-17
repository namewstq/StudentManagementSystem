package com.example.websocket;

import com.google.gson.Gson;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket 实时通知服务
 * 用于推送工单状态变更、公告发布等实时消息
 */
@ServerEndpoint("/ws/notification/{userId}")
public class NotificationWebSocket {
    
    private static final Map<Integer, Session> userSessions = new ConcurrentHashMap<>();
    private static final Gson gson = new Gson();
    
    /**
     * 连接建立成功时调用
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("userId") Integer userId) {
        if (userId == null || userId <= 0) {
            closeSession(session, "无效的用户ID");
            return;
        }
        
        // 如果该用户已有连接，关闭旧连接
        Session oldSession = userSessions.get(userId);
        if (oldSession != null && oldSession.isOpen()) {
            try {
                oldSession.close();
            } catch (IOException e) {
                System.err.println("[WebSocket] 关闭旧连接失败: " + e.getMessage());
            }
        }
        
        userSessions.put(userId, session);
        System.out.println("[WebSocket] 用户 " + userId + " 已连接，当前在线人数: " + userSessions.size());
        
        // 发送欢迎消息
        sendToUser(userId, Map.of(
            "type", "SYSTEM",
            "message", "WebSocket 连接成功",
            "timestamp", System.currentTimeMillis()
        ));
    }
    
    /**
     * 连接关闭时调用
     */
    @OnClose
    public void onClose(@PathParam("userId") Integer userId) {
        userSessions.remove(userId);
        System.out.println("[WebSocket] 用户 " + userId + " 已断开连接，当前在线人数: " + userSessions.size());
    }
    
    /**
     * 收到消息时调用（客户端心跳）
     */
    @OnMessage
    public void onMessage(String message, @PathParam("userId") Integer userId) {
        System.out.println("[WebSocket] 收到用户 " + userId + " 的消息: " + message);
        
        // 处理心跳消息
        if ("ping".equals(message)) {
            sendToUser(userId, Map.of(
                "type", "PONG",
                "timestamp", System.currentTimeMillis()
            ));
        }
    }
    
    /**
     * 发生错误时调用
     */
    @OnError
    public void onError(Session session, Throwable error, @PathParam("userId") Integer userId) {
        System.err.println("[WebSocket] 用户 " + userId + " 发生错误: " + error.getMessage());
        error.printStackTrace();
    }
    
    /**
     * 向指定用户发送消息
     */
    public static void sendToUser(Integer userId, Object data) {
        Session session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                String jsonMessage = gson.toJson(data);
                session.getBasicRemote().sendText(jsonMessage);
            } catch (IOException e) {
                System.err.println("[WebSocket] 发送消息失败: " + e.getMessage());
            }
        }
    }
    
    /**
     * 向所有在线用户广播消息
     */
    public static void broadcast(Object data) {
        String jsonMessage = gson.toJson(data);
        userSessions.forEach((userId, session) -> {
            if (session.isOpen()) {
                try {
                    session.getBasicRemote().sendText(jsonMessage);
                } catch (IOException e) {
                    System.err.println("[WebSocket] 广播消息给用户 " + userId + " 失败: " + e.getMessage());
                }
            }
        });
    }
    
    /**
     * 向指定角色的所有用户推送消息
     */
    public static void sendToRole(String role, Object data) {
        // TODO: 需要维护 userId -> role 的映射关系
        // 目前简化实现，广播给所有用户，由前端过滤
        broadcast(data);
    }
    
    /**
     * 获取在线用户数量
     */
    public static int getOnlineCount() {
        return userSessions.size();
    }
    
    /**
     * 检查用户是否在线
     */
    public static boolean isUserOnline(Integer userId) {
        Session session = userSessions.get(userId);
        return session != null && session.isOpen();
    }
    
    /**
     * 关闭会话
     */
    private void closeSession(Session session, String reason) {
        try {
            CloseReason closeReason = new CloseReason(CloseReason.CloseCodes.CANNOT_ACCEPT, reason);
            session.close(closeReason);
        } catch (IOException e) {
            System.err.println("[WebSocket] 关闭会话失败: " + e.getMessage());
        }
    }
}
