package zjh_online_car_202300300363.online_car.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Entity
@Table(name = "bank")
public class Bank {
    @Id
    @Column(name = "bank_id", nullable = false)
    private Long bankId;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "bank_name", nullable = false)
    private String bankName;

    @Column(name = "real_name", nullable = false)
    private String realName;

    @Column(name = "money", nullable = false)
    private BigDecimal money = BigDecimal.ZERO;

    @Column(name = "is_bound", nullable = false)
    private boolean isBound = false;

    @Column(name = "create_time", nullable = false)
    private Date createTime = new Date();

    @Column(name = "update_time", nullable = false)
    private Date updateTime = new Date();


    @PreUpdate
    protected void onUpdate() {
        updateTime = new Date();
    }
}
