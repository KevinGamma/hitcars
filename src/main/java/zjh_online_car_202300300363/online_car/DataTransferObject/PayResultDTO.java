package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;

@Data
public class PayResultDTO {
    private boolean success;
    private String message;
    private Double remainingBalance;
}
