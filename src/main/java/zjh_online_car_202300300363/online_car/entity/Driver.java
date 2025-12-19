package zjh_online_car_202300300363.online_car.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "driver")
public class Driver {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name= "driver_id")
    private int driverId;

    @Column(name= "user_id")
    private int userId;

    @Column(name= "driver_license_id")
    private String driverLicenseId;

    @Column(name= "bank_id")
    private String bankId;

    @Column(name="score")
    private BigDecimal score;

    @Column(name="banEndTime")
    private LocalDateTime banEndTime;
}
