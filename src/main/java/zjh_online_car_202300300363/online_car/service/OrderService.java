package zjh_online_car_202300300363.online_car.service;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import zjh_online_car_202300300363.online_car.DataTransferObject.OrderDistanceDTO;
import zjh_online_car_202300300363.online_car.DataTransferObject.DriverScoreDTO;
import zjh_online_car_202300300363.online_car.entity.Order;
import zjh_online_car_202300300363.online_car.entity.Driver;
import zjh_online_car_202300300363.online_car.entity.OrderRejection;
import zjh_online_car_202300300363.online_car.repository.OrderRepository;
import zjh_online_car_202300300363.online_car.repository.DriverRepository;
import zjh_online_car_202300300363.online_car.repository.OrderRejectionRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private OrderRejectionRepository orderRejectionRepository;

    @Autowired
    private DriverOnlineStatusService driverOnlineStatusService;

    private final ConcurrentHashMap<Integer, java.util.Map.Entry<LocalDateTime, Integer>> dispatchedOrders = new ConcurrentHashMap<>();

    private static final int DISPATCH_TIMEOUT_SECONDS = 30;

    public Page<Order> findDriverOrdersByStatus(Integer driverId, Integer status, Pageable pageable){
        return orderRepository.findByDriverIdAndStatus(driverId, status, pageable);
    };
    public Page<Order> findDriverAllOrders(Integer driverId, Pageable pageable){
        return orderRepository.findByDriverId(driverId, pageable);
    };

    public Page<Order> findCustomerOrdersByStatus(Integer customerId, Integer status, Pageable pageable){
        return orderRepository.findByCustomerIdAndStatus(customerId, status, pageable);
    };
    public Page<Order> findCustomerAllOrders(Integer customerId, Pageable pageable){
        return orderRepository.findByCustomerId(customerId, pageable);
    };

    public Order getByOrderId(Integer orderId){
        return orderRepository.findByOrderId(orderId);
    }


    @Transactional
    public List<OrderDistanceDTO> findNearbyOrdersForDriver(Double driverLng, Double driverLat, Integer userId, Double radius) {
        try {
            System.out.println("开始智能派单，司机ID: " + userId + ", 位置: (" + driverLng + ", " + driverLat + ")");

            Set<Integer> onlineDriverIds = driverOnlineStatusService.getOnlineDriverIds();
            if (!onlineDriverIds.contains(userId)) {
                return new ArrayList<>();
            }

            List<Order> pendingOrders = orderRepository.findByStatus(0);
            List<Order> reservationOrders = orderRepository.findByStatus(6);
            LocalDateTime now = LocalDateTime.now();
            for (Order order : reservationOrders) {
                if  (order.getReservationTime() != null
                        && (order.getReservationTime().isBefore(now) || order.getReservationTime().isEqual(now))) {

                    int updated = orderRepository.updateStatusById(
                            order.getOrderId(), 6, 0);

                    if (updated > 0) {
                        Order updatedOrder = orderRepository.findById(order.getOrderId()).orElse(null);
                        if (updatedOrder != null) {
                            pendingOrders.add(updatedOrder);
                            System.out.println("预约单 " + order.getOrderId() + " 已到时间，转为待接单");
                        }
                    }
                }
            }


            List<OrderDistanceDTO> result = new ArrayList<>();

            for (Order order : pendingOrders) {
                if (isOrderDispatched(order.getOrderId(), userId)) {
                    System.out.println("订单 " + order.getOrderId() + " 已派发给其他司机且仍在等待期内，跳过");
                    continue;
                }

                Order currentOrder = orderRepository.findById(order.getOrderId()).orElse(null);
                if (currentOrder == null || currentOrder.getStatus() != 0) {
                    System.out.println("订单 " + order.getOrderId() + " 已被抢单或不存在，跳过");
                    continue;
                }
                boolean hasRejected = hasDriverRejectedOrder(order.getOrderId(), userId);
                if (hasRejected) {
                    System.out.println("司机 " + userId + " 已经拒单过订单 " + order.getOrderId() + "，跳过");
                    continue;
                }

                // 步骤4：计算当前司机到订单出发点的距离
                double driverDistance = calculateDistance(
                        driverLng, driverLat,
                        order.getStartLng(), order.getStartLat()
                );
                if (driverDistance <= radius) {
                    List<DriverScoreDTO> availableDrivers = findAvailableDriversForOrder(order.getOrderId(), radius);

                    if (!availableDrivers.isEmpty()) {
                        if (availableDrivers.size() == 1) {
                            DriverScoreDTO onlyDriver = availableDrivers.get(0);
                            if (onlyDriver.getDriver().getUserId() == userId) {
                                markOrderAsDispatched(order.getOrderId(), userId);
                                result.add(new OrderDistanceDTO(order, driverDistance));
                                System.out.println("订单 " + order.getOrderId() + " 只有司机 " + userId + " 在线，直接派单");
                            }
                        } else {
                            DriverScoreDTO bestDriver = availableDrivers.get(0);

                            if (bestDriver.getDriver().getUserId() == userId) {
                                markOrderAsDispatched(order.getOrderId(), userId);
                                result.add(new OrderDistanceDTO(order, driverDistance));
                                System.out.println("订单 " + order.getOrderId() + " 最适合司机 " + userId + "，已添加");
                            } else {
                                System.out.println("订单 " + order.getOrderId() + " 更适合司机 " + bestDriver.getDriver().getUserId() + "，司机 " + userId + " 需要等待");
                            }
                        }
                    } else {
                        markOrderAsDispatched(order.getOrderId(), userId);
                        result.add(new OrderDistanceDTO(order, driverDistance));
                        System.out.println("订单 " + order.getOrderId() + " 无其他司机，司机 " + userId + " 可以接单");
                    }
                } else {
                }
            }

            System.out.println("最终返回订单数量: " + result.size());
            result.sort(Comparator.comparingDouble(OrderDistanceDTO::getDistance));
            return result;
        } catch (Exception e) {
            System.err.println("智能派单出错: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private void markOrderAsDispatched(Integer orderId, Integer dispatchedToUserId) {
        dispatchedOrders.put(orderId, java.util.Map.entry(LocalDateTime.now(), dispatchedToUserId));
        System.out.println("订单 " + orderId + " 已标记为派发状态，派发给司机: " + dispatchedToUserId);
    }

    private boolean isOrderDispatched(Integer orderId, Integer userId) {
        java.util.Map.Entry<LocalDateTime, Integer> dispatchInfo = dispatchedOrders.get(orderId);
        if (dispatchInfo == null) {
            return false;
        }

        LocalDateTime dispatchTime = dispatchInfo.getKey();
        Integer dispatchedToUserId = dispatchInfo.getValue();

        long secondsSinceDispatch = java.time.Duration.between(dispatchTime, LocalDateTime.now()).getSeconds();
        if (secondsSinceDispatch > DISPATCH_TIMEOUT_SECONDS) {
            dispatchedOrders.remove(orderId);
            System.out.println("订单 " + orderId + " 派发超时，清除派发记录");
            return false;
        }

        if (dispatchedToUserId != null && !dispatchedToUserId.equals(userId)) {
            System.out.println("订单 " + orderId + " 已派发给司机 " + dispatchedToUserId + "，当前司机 " + userId + " 跳过");
            return true;
        }

        return false;
    }

    public void clearOrderDispatchStatus(Integer orderId) {
        dispatchedOrders.remove(orderId);
        System.out.println("清除订单 " + orderId + " 的派发状态");
    }

    public List<DriverScoreDTO> findAvailableDriversForOrder(Integer orderId, Double radius) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null || order.getStatus() != 0) {
            return new ArrayList<>();
        }

        Set<Integer> userIds = driverOnlineStatusService.getOnlineDriverIds();
        System.out.println("在线司机ID列表: " + userIds);

        if (userIds.isEmpty()) {
            System.out.println("没有在线司机");
            return new ArrayList<>();
        }

        List<DriverScoreDTO> driverScores = new ArrayList<>();
        for (Integer userId : userIds) {
            if (hasDriverRejectedOrder(orderId, userId)) {
                System.out.println("司机 " + userId + " 已拒绝订单 " + orderId + "，跳过");
                continue;
            }

            Driver driver = driverRepository.findByUserId(userId)
                    .orElseThrow(() -> new IllegalArgumentException("未找到用户ID为" + userId + "的司机信息"));
            if (driver == null) {
                System.out.println("司机ID " + driver.getDriverId() + " 不存在，跳过");
                continue;
            }

            System.out.println("查询结果 - 司机ID: " + driver.getDriverId() +
                    ", 用户ID: " + driver.getUserId() +
                    ", 评分: " + driver.getScore());

            double distance = calculateDistance(
                    117.000923, 36.675807,
                    order.getStartLng(), order.getStartLat()
            );

            if (distance <= radius) {
                double score = driver.getScore() != null ? driver.getScore().doubleValue() : 3.0;
                double distanceScore = Math.max(0, 5.0 - distance);
                double compositeScore = score * 0.7 + distanceScore * 0.3;

                driverScores.add(new DriverScoreDTO(driver, distance, score, compositeScore));
                System.out.println("用户ID " + driver.getUserId() + " (司机ID: " + driver.getDriverId() + ") 在线，距离: " + distance + "km，评分: " + compositeScore);
            }
        }

        driverScores.sort(Comparator.comparingDouble(DriverScoreDTO::getCompositeScore).reversed());

        System.out.println("排序后的司机列表:");
        for (int i = 0; i < driverScores.size(); i++) {
            DriverScoreDTO driver = driverScores.get(i);
            System.out.println("  第" + (i+1) + "名: 用户ID " + driver.getDriver().getUserId() +
                    " (司机ID: " + driver.getDriver().getDriverId() + ")" +
                    ", 评分: " + driver.getCompositeScore() +
                    ", 距离: " + driver.getDistance() + "km");
        }

        System.out.println("订单 " + orderId + " 找到在线司机数量: " + driverScores.size());
        return driverScores;
    }
    private double getDriverCompositeScore(Integer driverId, double distance) {
        Driver driver = driverRepository.findById(driverId).orElse(null);
        if (driver == null) return 0.0;

        double score = driver.getScore() != null ? driver.getScore().doubleValue() : 3.0;
        double distanceScore = Math.max(0, 5.0 - distance);
        return score * 0.7 + distanceScore * 0.3;
    }

    public List<OrderDistanceDTO> findNearbyOrders(Double driverLng, Double driverLat, Double radius, Integer driverId) {
        System.out.println("使用普通派单方法，司机ID: " + driverId);

        List<Order> pendingOrders = orderRepository.findByStatus(0);

        List<OrderDistanceDTO> result = new ArrayList<>();
        for (Order order : pendingOrders) {
            if (driverId != null) {
                boolean hasRejected = hasDriverRejectedOrder(order.getOrderId(), driverId);
                if (hasRejected) {
                    System.out.println("司机 " + driverId + " 已经拒单过订单 " + order.getOrderId() + "，跳过");
                    continue;
                }
            }

            double distance = calculateDistance(
                    driverLng, driverLat,
                    order.getStartLng(), order.getStartLat()
            );

            if (distance <= radius) {
                result.add(new OrderDistanceDTO(order, distance));
            }
        }

        result.sort(Comparator.comparingDouble(OrderDistanceDTO::getDistance));
        return result;
    }

    @Transactional
    public boolean grabOrder(Integer orderId, Integer driverId) {
        Order order = orderRepository.findByIdWithLock(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (order.getStatus() != 0) {
            clearOrderDispatchStatus(orderId);
            return false;
        }

        order.setStatus(1);
        order.setDriverId(driverId);
        order.setAcceptTime(LocalDateTime.now());
        orderRepository.save(order);

        clearOrderDispatchStatus(orderId);

        return true;
    }

    public void abandonOrder(Integer orderId) {
    }

    @Transactional
    public void rejectOrder(Integer orderId, Integer driverId, String reason) {
        try {
            System.out.println("司机 " + driverId + " 拒单 " + orderId + "，原因：" + reason);

            OrderRejection rejection = new OrderRejection();
            rejection.setOrderId(orderId);
            rejection.setUserId(driverId);
            rejection.setReason(reason);
            rejection.setRejectionTime(LocalDateTime.now());

            OrderRejection savedRejection = orderRejectionRepository.save(rejection);
            System.out.println("拒单记录已保存，ID: " + savedRejection.getId());

            clearOrderDispatchStatus(orderId);

        } catch (Exception e) {
            System.err.println("保存拒单记录失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("拒单记录保存失败", e);
        }
    }

    private boolean hasDriverRejectedOrder(Integer orderId, Integer userId) {
        try {
            System.out.println("检查司机 " + userId + " 是否拒单过订单 " + orderId);

            boolean hasRejected = orderRejectionRepository.existsByOrderIdAndUserId(orderId, userId);

            System.out.println("司机 " + userId + " 拒单过订单 " + orderId + ": " + hasRejected);
            return hasRejected;

        } catch (Exception e) {
            System.err.println("查询拒单记录失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    private double calculateDistance(double lng1, double lat1, double lng2, double lat2) {
        double R = 6371;
        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);
        double a = radLat1 - radLat2;
        double b = Math.toRadians(lng1) - Math.toRadians(lng2);
        double s = 2 * Math.asin(Math.sqrt(
                Math.pow(Math.sin(a/2), 2) +
                        Math.cos(radLat1) * Math.cos(radLat2) * Math.pow(Math.sin(b/2), 2)
        ));
        return s * R;
    }
}
