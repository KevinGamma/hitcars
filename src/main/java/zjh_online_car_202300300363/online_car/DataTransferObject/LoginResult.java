package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;

@Data
public class LoginResult {
    private boolean loginSuccess;
    private String message;

    private int role;
    private int userId;
    private String avatar;
    private String phone;
    private String name;
    private int status;
    private String cardId;

    public LoginResult(boolean loginSuccess, String message) {
        this.loginSuccess = loginSuccess;
        this.message = message;
    }

    public LoginResult(boolean loginSuccess, String message,
                       int role, int userId,
                       String avatar, String phone, String name, int status, String cardId) {
        this.loginSuccess = loginSuccess;
        this.message = message;
        this.role = role;
        this.userId = userId;
        this.avatar = avatar;
        this.phone = phone;
        this.name = name;
        this.status = status;
        this.cardId = cardId;
    }
}
