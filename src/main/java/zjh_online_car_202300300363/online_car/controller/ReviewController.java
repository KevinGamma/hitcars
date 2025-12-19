package zjh_online_car_202300300363.online_car.controller;

import jakarta.persistence.Column;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import zjh_online_car_202300300363.online_car.DataTransferObject.ReviewData;
import zjh_online_car_202300300363.online_car.entity.Review;
import zjh_online_car_202300300363.online_car.repository.ReviewRepository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin
public class ReviewController {
    @Autowired
    private ReviewRepository reviewRepository;

    @PostMapping("/api/review")
    public ResponseEntity<Map<String, Object>> submitReview(@RequestBody ReviewData reviewData) {
        Map<String, Object> response = new HashMap<>();

        try {
            if (reviewData.getRating() < 1 || reviewData.getRating() > 5) {
                response.put("success", false);
                response.put("msg", "评分必须在1-5星之间");
                return ResponseEntity.badRequest().body(response);
            }
            Review review =  new Review();
            review.setOrderId(reviewData.getOrderId());
            review.setRating(reviewData.getRating());
            review.setContent(review.getContent());
            review.setCreateTime(LocalDateTime.now());

            Review savedReview=reviewRepository.save(review);

            response.put("success", true);
            response.put("msg", "评价提交成功成功");
            response.put("data", Map.of(
                    "reviewId", savedReview.getReviewId(),
                    "createTime", savedReview.getCreateTime()
            ));
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("msg", "评价提交失败：" + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
