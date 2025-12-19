package zjh_online_car_202300300363.online_car.controller;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import zjh_online_car_202300300363.online_car.DataTransferObject.*;
import zjh_online_car_202300300363.online_car.entity.*;
import zjh_online_car_202300300363.online_car.repository.*;
import zjh_online_car_202300300363.online_car.service.OrderService;

import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static java.lang.Thread.sleep;

@RestController
@CrossOrigin
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderService orderService;

    private final Map<Integer, Integer> pendingOrders = new ConcurrentHashMap<>();
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private DriverRepository driverRepository;
    @Autowired
    private WalletRepository walletRepository;
    @Autowired
    private UserRepository userRepository;

    @PostMapping("/pay")
    @Transactional
    public payResult getOrderPayInfo(@RequestBody Map<String, Integer> params) {

        try {
            Integer orderId = params.get("orderId");
            Order order = orderRepository.findByOrderId(orderId);
            System.out.println("订单关联的客户ID: " + order.getCustomerId());

            Customer customer = customerRepository.findById(order.getCustomerId()).get();
            System.out.println("客户关联的用户ID: " + customer.getUserId());

            User user1 = userRepository.findByUserId(customer.getUserId());
            Wallet wallet1 = walletRepository.findByUserId(user1.getUserId());
            System.out.println("钱包的用户ID: " + wallet1.getUserId());
            System.out.println("钱包余额: " + wallet1.getMoney());
            Driver driver = driverRepository.findById(order.getDriverId())
                    .orElseThrow(() -> new RuntimeException("司机不存在"));

            User user2 = userRepository.findByUserId(driver.getUserId());
            Wallet wallet2 = walletRepository.findByUserId(user2.getUserId());

            if (wallet1 == null) {
                wallet1 = new Wallet();
                wallet1.setUserId(user1.getUserId());
                wallet1.setMoney(new BigDecimal("2000"));
                walletRepository.save(wallet1);
            }
            if (wallet2 == null) {
                wallet2 = new Wallet();
                wallet2.setUserId(user2.getUserId());
                wallet2.setMoney(new BigDecimal("2000"));
                walletRepository.save(wallet2);
            }

            BigDecimal orderAmount = BigDecimal.valueOf(order.getEstimatedPrice());
            if (orderAmount == null) {
                return new payResult(false, "订单金额异常");
            }
            if (wallet1.getMoney().compareTo(orderAmount) >= 0) {
                wallet1.setMoney(wallet1.getMoney().subtract(orderAmount));
                wallet2.setMoney(wallet2.getMoney().add(orderAmount));
                walletRepository.save(wallet1);
                walletRepository.save(wallet2);
                return new payResult(true, "success");
            } else {
                return new payResult(false, "余额不足");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new payResult(false, "支付失败：" + e.getMessage());
        }
    }

    @GetMapping("/customer")
    public ResponseEntity<?> getCustomerOrders(
            @RequestParam Integer customerId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Pageable pageable = PageRequest.of(page - 1, size);

            Page<Order> orderPage;
            if (status != null) {
                orderPage = orderService.findCustomerOrdersByStatus(customerId, status, pageable);
            } else {
                orderPage = orderService.findCustomerAllOrders(customerId, pageable);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("records", orderPage.getContent());
            response.put("totalPages", orderPage.getTotalPages());
            response.put("totalElements", orderPage.getTotalElements());
            response.put("currentPage", page);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("查询订单失败：" + e.getMessage());
        }
    }
    @GetMapping("/driver")
    public ResponseEntity<?> getDriverOrders(
            @RequestParam Integer driverId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Pageable pageable = PageRequest.of(page - 1, size);

            Page<Order> orderPage;
            if (status != null) {
                orderPage = orderService.findDriverOrdersByStatus(driverId, status, pageable);
            } else {
                orderPage = orderService.findDriverAllOrders(driverId, pageable);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("records", orderPage.getContent());
            response.put("totalPages", orderPage.getTotalPages());
            response.put("totalElements", orderPage.getTotalElements());
            response.put("currentPage", page);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("查询订单失败：" + e.getMessage());
        }
    }
    @PostMapping("/finish")
    public ResponseEntity<Map<String, Object>> finishOrder(@RequestBody Map<String, Object> requestData) {
        Map<String, Object> response = new HashMap<>();

        try {
            Integer driverId = (Integer) requestData.get("driverId");
            String reason = (String) requestData.get("reason");

            if (driverId == null) {
                response.put("success", false);
                response.put("message", "司机ID不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            Order currentOrder = orderRepository.findFirstByDriverIdAndStatusIn(
                    driverId,
                    new int[]{1}
            );

            if (currentOrder == null) {
                response.put("success", false);
                response.put("message", "未找到当前进行中的订单");
                return ResponseEntity.ok(response);
            }

            currentOrder.setStatus(3);
            currentOrder.setCompleteTime(LocalDateTime.now());

            orderRepository.save(currentOrder);

            response.put("success", true);
            response.put("message", "订单已成功结束");
            response.put("orderId", currentOrder.getOrderId());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "结束订单失败：" + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("cancel")
    public Map<String, Object> cancelCancelOrder(@RequestBody Map<String, Integer> request) {
        Map<String, Object> response = new HashMap<>();
        Integer orderId = request.get("orderId");

        try {
            Optional<Order> orderOptional = orderRepository.findById(orderId);
            if (!orderOptional.isPresent()) {
                response.put("success", false);
                response.put("msg", "订单不存在");
                return response;
            }

            Order order = orderOptional.get();


            if (order.getStatus() != 0) {
                response.put("success", false);
                response.put("msg", "只有待接单单状态的订单可以取消");
                return response;
            }


            order.setStatus(4);
            orderRepository.save(order);

            response.put("success", true);
            response.put("msg", "订单取消成功");
            return response;

        } catch (Exception e) {
            response.put("success", false);
            response.put("msg", "取消失败：" + e.getMessage());
            return response;
        }
    }


    @GetMapping("/nearby/smart")
    public List<OrderDistanceDTO> getNearbyOrdersForDriver(
            @RequestParam Double lng,
            @RequestParam Double lat,
            @RequestParam Integer userId,
            @RequestParam(defaultValue = "5.0") Double radius
    ) {
        return orderService.findNearbyOrdersForDriver(lng, lat, userId, radius);
    }


    @GetMapping("/nearby")
    public List<OrderDistanceDTO> getNearbyOrders(
            @RequestParam Double lng,
            @RequestParam Double lat,
            @RequestParam(defaultValue = "5.0") Double radius,
            @RequestParam(required = false) Integer driverId
    ) {
        return orderService.findNearbyOrders(lng, lat, radius, driverId);
    }

    @PostMapping("/grab/{orderId}/{driverId}")
    public String grabOrder(
            @PathVariable Integer orderId,
            @PathVariable Integer driverId
    ) {
        boolean success = orderService.grabOrder(orderId, driverId);
        return success ? "抢单成功" : "订单已被抢";
    }

    @PostMapping("/abandon/{orderId}")
    public void abandonOrder(@PathVariable Integer orderId) {
        orderService.abandonOrder(orderId);
    }

    @PostMapping("/reject/{orderId}/{driverId}")
    public ResponseEntity<?> rejectOrder(
            @PathVariable Integer orderId,
            @PathVariable Integer driverId,
            @RequestParam(required = false) String reason
    ) {
        try {
            orderService.rejectOrder(orderId, driverId, reason);
            return ResponseEntity.ok("拒单成功");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("拒单失败：" + e.getMessage());
        }
    }

    @PostMapping("/create")
    public ResponseEntity<?> createOrder(@RequestBody OrderCreateDTO dto) {
        if (dto.getCustomerId() == null || dto.getStartAddress() == null || dto.getEndAddress() == null) {
            return ResponseEntity.badRequest().body("参数不完整");
        }

        Order order = new Order();
        order.setCustomerId(dto.getCustomerId());
        order.setStartAddress(dto.getStartAddress());
        order.setEndAddress(dto.getEndAddress());
        order.setStartLng(dto.getStartLng());
        order.setStartLat(dto.getStartLat());
        order.setEndLng(dto.getEndLng());
        order.setEndLat(dto.getEndLat());
        order.setCarType(dto.getCarType());
        order.setEstimatedPrice(dto.getEstimatedPrice());
        if(dto.getReservationTime()==null){
            order.setStatus(0);
            order.setCreateTime(LocalDateTime.now());
            order.setReservationTime(null);
        }
        else{
            order.setStatus(6);
            order.setCreateTime(LocalDateTime.now());
            order.setReservationTime(dto.getReservationTime());
        }


        Order savedOrder = orderRepository.save(order);
        return ResponseEntity.ok(savedOrder);
    }

    @PostMapping("/getCustomer")
    public Integer getCustomerIdFromUserId(@RequestBody Map<String, Integer> params){
        try{
            Customer customer = customerRepository.findByUserId(params.get("userId"));
            if(customer==null){
                return null;
            }
            else {
                return customer.getCustomerId();
            }
        }catch (Exception e){
            return null;
        }
    }


    @GetMapping("/pending")
    public List<Order> getPendingOrders() {
        return orderRepository.findByStatusOrderByCreateTimeAsc(0);
    }


    @PostMapping("/accept/{orderId}/{driverId}")
    public ResponseEntity<?> acceptOrder(@PathVariable Integer orderId, @PathVariable Integer driverId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            return ResponseEntity.badRequest().body("订单不存在");
        }
        if (order.getStatus() != 0) {
            return ResponseEntity.badRequest().body("订单已被接单");
        }

        order.setStatus(1);
        order.setDriverId(driverId);
        order.setAcceptTime(LocalDateTime.now());
        orderRepository.save(order);
        return ResponseEntity.ok("接单成功");
    }

    @PostMapping("/start/{orderId}")
    public ResponseEntity<?> startTrip(@PathVariable Integer orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            return ResponseEntity.badRequest().body("订单不存在");
        }
        if (order.getStatus() != 1) {
            return ResponseEntity.badRequest().body("订单状态不正确");
        }

        order.setStatus(2);
        order.setArriveTime(LocalDateTime.now());
        orderRepository.save(order);
        return ResponseEntity.ok("行程开始");
    }

    @PostMapping("/complete")
    public ResponseEntity<?> completeOrder(@PathVariable Integer orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            return ResponseEntity.badRequest().body("订单不存在");
        }
        if (order.getStatus() != 2) {
            return ResponseEntity.badRequest().body("订单状态不正确");
        }

        order.setStatus(3);
        order.setCompleteTime(LocalDateTime.now());
        orderRepository.save(order);
        return ResponseEntity.ok("订单完成");
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrder(@PathVariable Integer orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            return ResponseEntity.badRequest().body("订单不存在");
        }
        return ResponseEntity.ok(order);
    }

}