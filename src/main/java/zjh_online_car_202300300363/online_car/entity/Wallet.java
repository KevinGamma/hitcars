package zjh_online_car_202300300363.online_car.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "wallet")
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "wallet_id")
    private int walletId;

    @Column(name = "user_id", nullable = false)
    private int userId;

    @Column(name = "money", nullable = false)
    private BigDecimal money = BigDecimal.valueOf(2000.00);
}