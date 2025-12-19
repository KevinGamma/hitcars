package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderPayDTO {
    private Integer orderId;
    private BigDecimal amount;
    private Integer status;
    private String orderNo;
}
