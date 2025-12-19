package zjh_online_car_202300300363.online_car.entity;

import jakarta.persistence.*;
import lombok.Data;


@Data
@Entity
@Table(name = "admin")
public class Admin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username")
    private String username;

    @Column(name = "password")
    private String password;
}
