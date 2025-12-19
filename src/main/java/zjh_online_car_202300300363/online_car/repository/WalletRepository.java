package zjh_online_car_202300300363.online_car.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import zjh_online_car_202300300363.online_car.entity.Wallet;

import java.math.BigDecimal;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Integer> {

    Wallet findByUserId(int userId);

    @Modifying
    @Query("UPDATE Wallet w SET w.money = w.money + :amount WHERE w.walletId = :walletId")
    void updateBalanceByWalletId(@Param("walletId") int walletId, @Param("amount") BigDecimal amount);
}
