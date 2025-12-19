package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class DriverRegisterData {
    private String phone;
    private String password;
    private String name;
    private String cardId;
    private String driverLicenseId;
    private String bankId;
}
