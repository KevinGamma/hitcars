package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CustomerAdminDTO {
    private int customerId;
    private int userId;
    private String homeAddress;
    private String companySchoolAddress;
    private String bankId;

    private String name;
    private String phone;
    private String cardId;
    private int status;
    private String password;
    private LocalDateTime registerTime;
}
