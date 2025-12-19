package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;

@Data
public class VehicleDTO {
    private String vehicleId;
    private int driverId;
    private String driverName;
    private int status;
    private String color;
    private int type;
    private String typeName;
}
