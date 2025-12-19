package zjh_online_car_202300300363.online_car.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name ="user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name= "user_id")
    private int userId;

    @Column(name="role")
    private int role;

    @Column(name="phone")
    private String phone;

    @Column(name="password")
    private String password;

    @Column(name= "card_id")
    private String cardId;

    @Column(name="name")
    private String name;

    @Column(name="status")
    private int status;

    @Lob
    @Column(columnDefinition = "MEDIUMBLOB",name="avatar")
    private byte[] avatar;

    @Column(name = "register_time")
    private LocalDateTime registerTime=LocalDateTime.now();
}
