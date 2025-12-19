package zjh_online_car_202300300363.online_car.controller;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import zjh_online_car_202300300363.online_car.entity.Order;
import zjh_online_car_202300300363.online_car.entity.User;
import zjh_online_car_202300300363.online_car.entity.Wallet;
import zjh_online_car_202300300363.online_car.entity.WalletTransaction;
import zjh_online_car_202300300363.online_car.repository.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@CrossOrigin
public class WalletController {
    @Autowired
    private WalletRepository walletRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private WalletTransactionRepository walletTransactionRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private DriverRepository driverRepository;
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/api/wallet/transaction/check")
    public Map<String, Object> checkPaymentStatus(@RequestParam Integer orderId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Order order = orderRepository.findByOrderId(orderId);
            if (order == null) {
                result.put("exists", false);
                return result;
            }

            Integer customerId = order.getCustomerId();
            Integer passengerUserId = customerRepository.findById(customerId)
                    .orElseThrow(() -> new RuntimeException("乘客信息不存在"))
                    .getUserId();

            List<WalletTransaction> transactions = walletTransactionRepository
                    .findByUserIdAndType(passengerUserId, 1);

            result.put("exists", !transactions.isEmpty());
        } catch (Exception e) {
            result.put("exists", false);
        }
        return result;
    }

    @PostMapping("/api/wallet/pay")
    @Transactional
    public Map<String, Object> payOrder(@RequestBody Map<String, Integer> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Integer orderId = params.get("orderId");
            if (orderId == null) {
                result.put("success", false);
                result.put("message", "订单ID不能为空");
                return result;
            }
            Order order = orderRepository.findByOrderId(orderId);
            if (order == null) {
                result.put("success", false);
                result.put("message", "订单不存在");
                return result;
            }
            if (order.getStatus() != 3) {
                result.put("success", false);
                result.put("message", "只有已完成的订单才能支付");
                return result;
            }

            Integer customerId = order.getCustomerId();
            Integer driverId = order.getDriverId();
            if (customerId == null || driverId == null) {
                result.put("success", false);
                result.put("message", "订单关联信息不完整");
                return result;
            }
            Integer passengerUserId;
            try {
                passengerUserId = customerRepository.findById(customerId)
                        .orElseThrow(() -> new RuntimeException("乘客信息不存在"))
                        .getUserId();
            } catch (Exception e) {
                result.put("success", false);
                result.put("message", "乘客信息不存在：" + e.getMessage());
                return result;
            }

            Integer driverUserId;
            try {
                driverUserId = driverRepository.findByUserId(driverId)
                        .orElseThrow(() -> new RuntimeException("司机信息不存在"))
                        .getUserId();
            } catch (Exception e) {
                result.put("success", false);
                result.put("message", "司机信息不存在：" + e.getMessage());
                return result;
            }

            Wallet passengerWallet = walletRepository.findByUserId(passengerUserId);
            if (passengerWallet == null) {
                passengerWallet = new Wallet();
                passengerWallet.setUserId(passengerUserId);
                passengerWallet.setMoney(new BigDecimal("2000.00"));
                walletRepository.save(passengerWallet);
            }

            Wallet driverWallet = walletRepository.findByUserId(driverUserId);
            if (driverWallet == null) {
                driverWallet = new Wallet();
                driverWallet.setUserId(driverUserId);
                driverWallet.setMoney(BigDecimal.ZERO);
                walletRepository.save(driverWallet);
            }

            BigDecimal orderAmount = BigDecimal.valueOf(order.getEstimatedPrice());
            if (orderAmount.compareTo(BigDecimal.ZERO) <= 0) {
                result.put("success", false);
                result.put("message", "订单金额异常");
                return result;
            }

            if (passengerWallet.getMoney().compareTo(orderAmount) >= 0) {
                passengerWallet.setMoney(passengerWallet.getMoney().subtract(orderAmount));
                walletRepository.save(passengerWallet);

                driverWallet.setMoney(driverWallet.getMoney().add(orderAmount));
                walletRepository.save(driverWallet);

                WalletTransaction passengerTrans = new WalletTransaction();
                passengerTrans.setWalletId(passengerWallet.getWalletId());
                passengerTrans.setAmount(orderAmount);
                passengerTrans.setType(1);
                passengerTrans.setUserId(passengerUserId);
                walletTransactionRepository.save(passengerTrans);

                WalletTransaction driverTrans = new WalletTransaction();
                driverTrans.setWalletId(driverWallet.getWalletId());
                driverTrans.setAmount(orderAmount);
                driverTrans.setType(2);
                driverTrans.setUserId(driverUserId);
                walletTransactionRepository.save(driverTrans);

                result.put("success", true);
                result.put("message", "支付成功");
                return result;
            } else {
                result.put("success", false);
                result.put("message", "余额不足");
                return result;
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "支付失败：" + e.getMessage());
            return result;
        }
    }

    @GetMapping("/api/wallet")
    public Map<String, Object> getWallet(@RequestParam int userId) {
        Wallet wallet = walletRepository.findByUserId(userId);
        Map<String, Object> map = new HashMap<>();
        map.put("money", wallet != null ? wallet.getMoney() : BigDecimal.ZERO);
        return map;
    }

    @GetMapping("/api/wallet/transactions")
    public Map<String, Object> getTransactions(@RequestParam int userId) {
        Map<String, Object> result = new HashMap<>();
        List<WalletTransaction> transactions = walletTransactionRepository.findByUserId(userId);
        result.put("transactions", transactions);
        return result;
    }

    @GetMapping("/api/users/getRole")
    public ResponseEntity<Map<String, Object>> getUserRole(@RequestParam Integer userId) {
        Map<String, Object> response = new HashMap<>();

        try {
            if (userId == null || userId <= 0) {
                response.put("error", "无效的用户ID");
                return ResponseEntity.badRequest().body(response);
            }

            User user = userRepository.findByUserId(userId);
            if (user == null) {
                response.put("error", "用户不存在");
                return ResponseEntity.notFound().build();
            }

            response.put("role", user.getRole());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", "查询角色失败：" + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
