package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OrderAdminDTO {
    private Integer orderId;
    private Integer customerId;
    private Integer driverId;
    private String startAddress;
    private String endAddress;
    private Double startLng;
    private Double startLat;
    private Double endLng;
    private Double endLat;
    private Integer carType;
    private Integer status;

    private Double estimatedPrice;
    private Double actualPrice;

    private LocalDateTime createTime;
    private LocalDateTime acceptTime;
    private LocalDateTime arriveTime;
    private LocalDateTime completeTime;
    private LocalDateTime reservationTime;

    private Integer reviewRating;
    private String reviewContent;
    private LocalDateTime reviewCreateTime;
}
