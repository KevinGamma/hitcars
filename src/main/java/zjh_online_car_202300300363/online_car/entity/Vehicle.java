package zjh_online_car_202300300363.online_car.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "vehicle")
public class Vehicle {
    @Id
    @Column(name = "vehicle_id")
    private String vehicleId;

    @JoinColumn(name = "driver_id", nullable = false)
    private int driverId;

    @Column(name = "status")
    private int status;

    @Column(name = "color")
    private  String color;

    @Column(name = "type")
    private int type;
}