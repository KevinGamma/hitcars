package zjh_online_car_202300300363.online_car.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "customer")
public class Customer{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name= "customer_id")
    private int customerId;

    @Column(name= "user_id")
    private int userId;

    @Column(name="home_address")
    private String homeAddress;

    @Column(name="company_school_address")
    private String companySchoolAddress;

    @Column(name="bank_id")
    private String bankId;
}
