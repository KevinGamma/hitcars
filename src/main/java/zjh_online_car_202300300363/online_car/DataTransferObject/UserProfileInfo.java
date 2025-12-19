package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;

@Data
public class UserProfileInfo {
    private int userId;
    private int role;
    private String avatar;
    private String phone;
    private String name;
    private String status;
    private String roleName;

    private String companyAddress;
    private String homeAddress;

    private String driverLicenseId;
    private String bankId;
}
