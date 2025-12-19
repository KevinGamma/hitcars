package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DriverDTO {
    private Integer driverId;
    private Integer userId;
    private String name;
    private String phone;
    private String password;
    private String cardId;
    private Integer gender;
    private Integer age;
    private Integer drivingYears;
    private String driverLicenseId;
    private String bankId;
    private BigDecimal score;
    private Integer status;
    private LocalDateTime registerTime;
}
