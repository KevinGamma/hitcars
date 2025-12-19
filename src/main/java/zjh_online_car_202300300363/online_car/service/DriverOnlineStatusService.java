package zjh_online_car_202300300363.online_car.service;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
public class DriverOnlineStatusService {

    private final ConcurrentHashMap<Integer, LocalDateTime> onlineDrivers = new ConcurrentHashMap<>();

    private static final int HEARTBEAT_TIMEOUT_SECONDS = 10;

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    
    public DriverOnlineStatusService() {
        startHeartbeatCheck();
    }

    public void driverOnline(Integer userId) {
        onlineDrivers.put(userId, LocalDateTime.now());
        System.out.println("司机 " + userId + " 上线，当前在线司机数量: " + onlineDrivers.size());
    }

    public void driverOffline(Integer userId) {
        onlineDrivers.remove(userId);
        System.out.println("司机 " + userId + " 下线，当前在线司机数量: " + onlineDrivers.size());
    }

    public void driverHeartbeat(Integer userId) {
        onlineDrivers.put(userId, LocalDateTime.now());
        System.out.println("司机 " + userId + " 心跳更新");
    }

    public boolean isDriverOnline(Integer userId) {
        return onlineDrivers.containsKey(userId);
    }

    public java.util.Set<Integer> getOnlineDriverIds() {
        return onlineDrivers.keySet();
    }

    public int getOnlineDriverCount() {
        return onlineDrivers.size();
    }

    private void startHeartbeatCheck() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                checkHeartbeats();
            } catch (Exception e) {
                System.err.println("心跳检查出错: " + e.getMessage());
                e.printStackTrace();
            }
        }, 3, 3, TimeUnit.SECONDS);
    }

    private void checkHeartbeats() {
        LocalDateTime now = LocalDateTime.now();
        java.util.List<Integer> timeoutDrivers = new java.util.ArrayList<>();
        
        for (java.util.Map.Entry<Integer, LocalDateTime> entry : onlineDrivers.entrySet()) {
            Integer userId = entry.getKey();
            LocalDateTime lastHeartbeat = entry.getValue();
            
            long secondsSinceLastHeartbeat = java.time.Duration.between(lastHeartbeat, now).getSeconds();
            
            if (secondsSinceLastHeartbeat > HEARTBEAT_TIMEOUT_SECONDS) {
                timeoutDrivers.add(userId);
                System.out.println("司机 " + userId + " 心跳超时 " + secondsSinceLastHeartbeat + " 秒，自动下线");
            }
        }

        for (Integer userId : timeoutDrivers) {
            onlineDrivers.remove(userId);
        }
        
        if (!timeoutDrivers.isEmpty()) {
            System.out.println("自动下线 " + timeoutDrivers.size() + " 个超时司机，当前在线司机数量: " + onlineDrivers.size());
        }
    }

    public void shutdown() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
