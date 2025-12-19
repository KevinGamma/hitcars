package zjh_online_car_202300300363.online_car.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import zjh_online_car_202300300363.online_car.DataTransferObject.OrderAdminDTO;
import zjh_online_car_202300300363.online_car.entity.Order;
import zjh_online_car_202300300363.online_car.entity.Review;
import zjh_online_car_202300300363.online_car.repository.OrderRepository;
import zjh_online_car_202300300363.online_car.repository.ReviewRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@CrossOrigin
@RequestMapping("/api/admin/orders")
public class OrderAdminController {
    private final OrderRepository orderRepository;
    private final ReviewRepository reviewRepository;

    @Autowired
    public OrderAdminController(OrderRepository orderRepository, ReviewRepository reviewRepository) {
        this.orderRepository = orderRepository;
        this.reviewRepository = reviewRepository;
    }

    @GetMapping
    public Map<String, Object> getAdminOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Order> orderPage;

        if (keyword != null && status != null) {
            orderPage = orderRepository.findByMultipleConditions(keyword, status, pageable);
        } else if (keyword != null) {
            orderPage = orderRepository.findByKeyword(keyword, pageable);
        } else if (status != null) {
            orderPage = orderRepository.findByStatus(status, pageable);
        } else {
            orderPage = orderRepository.findAll(pageable);
        }

        List<OrderAdminDTO> orderDTOs = orderPage.getContent().stream()
                .map(this::convertToAdminDTO)
                .collect(Collectors.toList());

        return new HashMap<String, Object>() {{
            put("content", orderDTOs);
            put("totalElements", orderPage.getTotalElements());
            put("totalPages", orderPage.getTotalPages());
            put("currentPage", page);
        }};
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrderDetail(@PathVariable Integer orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        return ResponseEntity.ok(convertToAdminDTO(order));
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<?> deleteAdminOrder(@PathVariable Integer orderId) {
        try {
            if (!orderRepository.existsById(orderId)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("订单不存在（ID：" + orderId + "）");
            }
            orderRepository.deleteById(orderId);
            return ResponseEntity.ok("订单删除成功（ID：" + orderId + "）");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("删除订单失败：" + e.getMessage());
        }
    }

    @PutMapping("/{orderId}")
    public ResponseEntity<?> updateAdminOrder(
            @PathVariable Integer orderId,
            @RequestBody OrderAdminDTO orderDTO) {

        try {
            Order existingOrder = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("订单不存在（ID：" + orderId + "）"));

            if (orderDTO.getActualPrice() != null) {
                existingOrder.setActualPrice(orderDTO.getActualPrice());
            }

            Order updatedOrder = orderRepository.save(existingOrder);
            return ResponseEntity.ok(convertToAdminDTO(updatedOrder));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("编辑订单失败：" + e.getMessage());
        }
    }

    private OrderAdminDTO convertToAdminDTO(Order order) {
        OrderAdminDTO dto = new OrderAdminDTO();
        dto.setOrderId(order.getOrderId());
        dto.setCustomerId(order.getCustomerId());
        dto.setDriverId(order.getDriverId());
        dto.setStartAddress(order.getStartAddress());
        dto.setEndAddress(order.getEndAddress());
        dto.setStartLng(order.getStartLng());
        dto.setStartLat(order.getStartLat());
        dto.setEndLng(order.getEndLng());
        dto.setEndLat(order.getEndLat());
        dto.setCarType(order.getCarType());
        dto.setStatus(order.getStatus());

        dto.setEstimatedPrice(order.getEstimatedPrice());
        dto.setActualPrice(order.getActualPrice());

        dto.setCreateTime(order.getCreateTime());
        dto.setAcceptTime(order.getAcceptTime());
        dto.setArriveTime(order.getArriveTime());
        dto.setCompleteTime(order.getCompleteTime());
        dto.setReservationTime(order.getReservationTime());

        Optional<Review> reviewOptional = reviewRepository.findByOrderId(order.getOrderId());
        reviewOptional.ifPresent(review -> {
            dto.setReviewRating(review.getRating());
            dto.setReviewContent(review.getContent());
            dto.setReviewCreateTime(review.getCreateTime());
        });

        return dto;
    }
}
