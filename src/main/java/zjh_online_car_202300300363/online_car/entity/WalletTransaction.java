package zjh_online_car_202300300363.online_car.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Entity
@Table(name = "wallet_transaction")
public class WalletTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id")
    private int transactionId;

    @Column(name = "wallet_id", nullable = false)
    private int walletId;

    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @Column(name = "type", nullable = false)
    private int type;

    @Column(name = "transaction_time", nullable = false, updatable = false)
    private Date transactionTime;

    @PrePersist
    public void prePersist() {
        this.transactionTime = new Date();
    }

    @Column(name= "user_id")
    private int userId;
}
