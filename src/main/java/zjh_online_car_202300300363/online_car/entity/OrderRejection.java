package zjh_online_car_202300300363.online_car.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "order_rejection")
public class OrderRejection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "order_id")
    private Integer orderId;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "rejection_time")
    private LocalDateTime rejectionTime;

    @Column(name = "reason")
    private String reason;

    @PrePersist
    public void prePersist() {
        if (rejectionTime == null) {
            rejectionTime = LocalDateTime.now();
        }
    }
}
