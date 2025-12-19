package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;

@Data
public class VehicleRegisterData {
    private int driverId;
    private String vehicleId;
    private int type;
    private String color;
}
