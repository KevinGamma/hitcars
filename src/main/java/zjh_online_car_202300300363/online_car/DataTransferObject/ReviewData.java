package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;

@Data
public class ReviewData {
    private int orderId;
    private int rating;
    private String content;
}
