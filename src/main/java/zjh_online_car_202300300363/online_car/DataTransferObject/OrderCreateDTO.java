// 乘客下单请求DTO
package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderCreateDTO {
    private Integer customerId;
    private String startAddress;
    private String endAddress;
    private Double startLng;
    private Double startLat;
    private Double endLng;
    private Double endLat;
    private Integer carType;
    private Double estimatedPrice;
    private LocalDateTime reservationTime;
}