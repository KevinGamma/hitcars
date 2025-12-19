package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;

@Data
public class UpdatePasswordResult {
    private boolean success;
    private String message;

    public UpdatePasswordResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
}
