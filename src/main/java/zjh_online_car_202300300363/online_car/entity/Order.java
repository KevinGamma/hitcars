package zjh_online_car_202300300363.online_car.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "`order`")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Integer orderId;

    @Column(name = "customer_id")
    private Integer customerId;

    @Column(name = "driver_id")
    private Integer driverId;

    @Column(name = "start_address")
    private String startAddress;

    @Column(name = "end_address")
    private String endAddress;

    @Column(name = "start_lng")
    private Double startLng;

    @Column(name = "start_lat")
    private Double startLat;

    @Column(name = "end_lng")
    private Double endLng;

    @Column(name = "end_lat")
    private Double endLat;

    @Column(name = "car_type")
    private Integer carType;

    @Column(name = "status")
    private Integer status=0;

    @Column(name = "estimated_price")
    private Double estimatedPrice;

    @Column(name = "actual_price")
    private Double actualPrice;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "accept_time")
    private LocalDateTime acceptTime;

    @Column(name = "arrive_time")
    private LocalDateTime arriveTime;

    @Column(name = "complete_time")
    private LocalDateTime completeTime;

    @Column(name = "reservation_time")
    private LocalDateTime reservationTime;

    @Transient
    private double distance;

    @PrePersist
    public void prePersist() {
        if (createTime == null) {
            createTime = LocalDateTime.now();
        }
    }
}