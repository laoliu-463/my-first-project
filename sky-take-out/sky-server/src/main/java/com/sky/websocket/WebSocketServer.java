package com.sky.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket服务端
 * 提供WebSocket实时通信功能，用于订单消息推送、催单通知等
 * 支持单播和广播消息
 * 
 * @author sky
 * @since 2024-01-01
 */
@Component
@ServerEndpoint("/ws/{sid}")
@Slf4j
public class WebSocketServer {

    /**
     * 使用线程安全的ConcurrentHashMap存放会话对象
     * key：客户端ID（sid），value：WebSocket会话对象
     */
    private static Map<String, Session> sessionMap = new ConcurrentHashMap<>();

    /**
     * 连接建立成功调用的方法
     * WebSocket客户端连接时自动调用
     * 
     * @param session WebSocket会话对象
     * @param sid 客户端ID（从路径参数获取）
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("sid") String sid) {
        log.info("WebSocket连接建立成功，客户端ID：{}", sid);
        sessionMap.put(sid, session);
        log.info("当前在线连接数：{}", sessionMap.size());
        
        // 发送连接成功消息
        try {
            sendToClient(sid, "连接成功");
        } catch (Exception e) {
            log.error("发送连接成功消息失败：{}", e.getMessage());
        }
    }

    /**
     * 收到客户端消息后调用的方法
     * 当WebSocket客户端发送消息时自动调用
     * 
     * @param message 客户端发送过来的消息内容
     * @param sid 客户端ID（从路径参数获取）
     */
    @OnMessage
    public void onMessage(String message, @PathParam("sid") String sid) {
        log.info("收到来自客户端：{}的消息：{}", sid, message);
        
        // 处理心跳消息
        if ("ping".equalsIgnoreCase(message)) {
            try {
                sendToClient(sid, "pong");
            } catch (Exception e) {
                log.error("发送心跳响应失败：{}", e.getMessage());
            }
        }
    }

    /**
     * 连接关闭调用的方法
     * WebSocket客户端断开连接时自动调用
     * 
     * @param sid 客户端ID（从路径参数获取）
     */
    @OnClose
    public void onClose(@PathParam("sid") String sid) {
        log.info("WebSocket连接断开，客户端ID：{}", sid);
        sessionMap.remove(sid);
        log.info("当前在线连接数：{}", sessionMap.size());
    }

    /**
     * 连接错误时调用的方法
     * WebSocket连接发生错误时自动调用
     * 
     * @param session WebSocket会话对象
     * @param error 错误对象
     * @param sid 客户端ID（从路径参数获取）
     */
    @OnError
    public void onError(Session session, Throwable error, @PathParam("sid") String sid) {
        log.error("WebSocket连接错误，客户端ID：{}，错误信息：{}", sid, error.getMessage(), error);
        sessionMap.remove(sid);
    }

    /**
     * 群发消息
     * 向所有在线客户端发送消息（广播）
     * 
     * @param message 消息内容
     */
    public void sendToAllClient(String message) {
        log.info("开始群发消息，在线连接数：{}，消息内容：{}", sessionMap.size(), message);
        
        Collection<Session> sessions = sessionMap.values();
        int successCount = 0;
        int failCount = 0;
        
        for (Session session : sessions) {
            try {
                if (session.isOpen()) {
                    // 服务器向客户端发送消息
                    session.getBasicRemote().sendText(message);
                    successCount++;
                } else {
                    log.warn("会话已关闭，跳过发送");
                    failCount++;
                }
            } catch (IOException e) {
                log.error("发送消息失败：{}", e.getMessage(), e);
                failCount++;
            }
        }
        
        log.info("群发消息完成，成功：{}，失败：{}", successCount, failCount);
    }

    /**
     * 向指定客户端发送消息
     * 向指定的客户端ID发送消息（单播）
     * 
     * @param sid 客户端ID
     * @param message 消息内容
     */
    public void sendToClient(String sid, String message) {
        Session session = sessionMap.get(sid);
        if (session != null && session.isOpen()) {
            try {
                session.getBasicRemote().sendText(message);
                log.info("向客户端{}发送消息成功：{}", sid, message);
            } catch (IOException e) {
                log.error("向客户端{}发送消息失败：{}", sid, e.getMessage(), e);
            }
        } else {
            log.warn("客户端{}不在线或会话已关闭", sid);
        }
    }

    /**
     * 获取在线连接数
     * 返回当前在线WebSocket连接的数量
     * 
     * @return int 在线连接数
     */
    public int getOnlineCount() {
        return sessionMap.size();
    }

    /**
     * 检查客户端是否在线
     * 检查指定客户端ID是否在线且连接正常
     * 
     * @param sid 客户端ID
     * @return boolean true表示在线，false表示离线
     */
    public boolean isOnline(String sid) {
        Session session = sessionMap.get(sid);
        return session != null && session.isOpen();
    }
}
