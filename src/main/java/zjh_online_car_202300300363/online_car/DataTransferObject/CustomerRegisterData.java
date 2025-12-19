package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;

@Data
public class CustomerRegisterData {
    private String phone;
    private String password;
    private String name;
    private String cardId;
    private String homeAddress;
    private String companySchoolAddress;
}
