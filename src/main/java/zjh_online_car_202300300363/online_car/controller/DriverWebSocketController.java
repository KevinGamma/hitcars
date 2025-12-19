package zjh_online_car_202300300363.online_car.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import zjh_online_car_202300300363.online_car.service.DriverOnlineStatusService;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DriverWebSocketController extends TextWebSocketHandler {
    
    @Autowired
    private DriverOnlineStatusService driverOnlineStatusService;

    private final Map<Integer, WebSocketSession> driverSessions = new ConcurrentHashMap<>();
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Integer driverId = extractDriverIdFromSession(session);
        
        if (driverId != null) {
            driverSessions.put(driverId, session);
            driverOnlineStatusService.driverOnline(driverId);
            System.out.println("司机 " + driverId + " WebSocket连接建立成功");
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Integer driverId = extractDriverIdFromSession(session);
        
        if (driverId != null) {
            driverSessions.remove(driverId);
            driverOnlineStatusService.driverOffline(driverId);
            System.out.println("司机 " + driverId + " WebSocket连接断开，状态: " + status);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            String payload = message.getPayload();
            Map<String, Object> data = objectMapper.readValue(payload, Map.class);
            
            String type = (String) data.get("type");
            Integer driverId = extractDriverIdFromSession(session);
            
            if (driverId == null) {
                return;
            }
            
            switch (type) {
                case "heartbeat":
                    handleHeartbeat(driverId);
                    break;
                case "location":
                    handleLocationUpdate(driverId, data);
                    break;
                default:
                    System.out.println("未知消息类型: " + type);
            }
            
        } catch (Exception e) {
            System.err.println("处理WebSocket消息出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
    

    private void handleHeartbeat(Integer driverId) {
        driverOnlineStatusService.driverHeartbeat(driverId);
        System.out.println("收到司机 " + driverId + " 心跳");
    }
    

    private void handleLocationUpdate(Integer driverId, Map<String, Object> data) {
        System.out.println("司机 " + driverId + " 位置更新: " + data);
    }

    private Integer extractDriverIdFromSession(WebSocketSession session) {
        try {
            String query = session.getUri().getQuery();
            if (query != null && query.contains("driverId=")) {
                String driverIdStr = query.split("driverId=")[1].split("&")[0];
                return Integer.parseInt(driverIdStr);
            }

            Object driverIdObj = session.getAttributes().get("driverId");
            if (driverIdObj != null) {
                return Integer.parseInt(driverIdObj.toString());
            }

            String driverIdHeader = session.getHandshakeHeaders().getFirst("driverId");
            if (driverIdHeader != null) {
                return Integer.parseInt(driverIdHeader);
            }
            
        } catch (Exception e) {
            System.err.println("提取司机ID失败: " + e.getMessage());
        }
        
        return null;
    }
    

    public void sendMessageToDriver(Integer driverId, String message) {
        WebSocketSession session = driverSessions.get(driverId);
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(message));
            } catch (Exception e) {
                System.err.println("发送消息给司机 " + driverId + " 失败: " + e.getMessage());
                driverSessions.remove(driverId);
                driverOnlineStatusService.driverOffline(driverId);
            }
        }
    }

    public int getOnlineDriverCount() {
        return driverOnlineStatusService.getOnlineDriverCount();
    }
}
