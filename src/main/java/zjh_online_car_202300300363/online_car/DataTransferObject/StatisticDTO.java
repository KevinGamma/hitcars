package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;

@Data
public class StatisticDTO {
    private long totalCustomers;
    private long totalDrivers;
    private long totalVehicles;
    private long totalOrders;

    public StatisticDTO(long totalCustomers, long totalDrivers, long totalVehicles, long totalOrders) {
        this.totalCustomers = totalCustomers;
        this.totalDrivers = totalDrivers;
        this.totalVehicles = totalVehicles;
        this.totalOrders = totalOrders;
    }
}
