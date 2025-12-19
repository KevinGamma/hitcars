package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;
import zjh_online_car_202300300363.online_car.entity.Order;

@Data
public class OrderDistanceDTO {
    private Order order;
    private double distance;

    public OrderDistanceDTO(Order order, double distance) {
        this.order = order;
        this.distance = distance;
    }
}
