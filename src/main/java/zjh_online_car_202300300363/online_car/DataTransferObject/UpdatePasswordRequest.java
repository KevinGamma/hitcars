package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;

@Data
public class UpdatePasswordRequest {
    private int userId;
    private String oldPassword;
    private String newPassword;
    private String confirmPassword;
}
