package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DriverAdminDTO {
    private int driverId;
    private int userId;
    private String name;
    private String phone;
    private String password;
    private String cardId;
    private int gender;
    private int age;
    private int drivingYears;
    private String driverLicenseId;
    private String bankId;
    private BigDecimal score;
    private int status;
    private LocalDateTime registerTime;
}
