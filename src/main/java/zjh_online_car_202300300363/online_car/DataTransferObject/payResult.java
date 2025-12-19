package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;

@Data
public class payResult {
    private boolean success;
    private String message;

    public payResult(boolean success,String message){
        this.success=success;
        this.message=message;
    }
}
