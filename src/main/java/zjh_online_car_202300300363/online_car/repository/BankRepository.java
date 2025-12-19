package zjh_online_car_202300300363.online_car.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import zjh_online_car_202300300363.online_car.entity.Bank;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BankRepository extends JpaRepository<Bank, Long> {

    List<Bank> findByUserId(int userId);

    Optional<Bank> findByUserIdAndBankId(int userId, Long bankId);

    boolean existsByUserIdAndBankId(int userId, Long bankId);

    @Modifying
    @Query("UPDATE Bank b SET b.money = b.money - :amount, b.updateTime = CURRENT_TIMESTAMP WHERE b.bankId = :bankId")
    void deductBalance(@Param("bankId") Long bankId, @Param("amount") BigDecimal amount);

    @Modifying
    @Query("UPDATE Bank b SET b.money = b.money + :amount, b.updateTime = CURRENT_TIMESTAMP WHERE b.bankId = :bankId")
    void addBalance(@Param("bankId") Long bankId, @Param("amount") BigDecimal amount);

    @Modifying
    @Query("UPDATE Bank b SET b.isBound = :isBound, b.updateTime = CURRENT_TIMESTAMP WHERE b.bankId = :bankId AND b.userId = :userId")
    void updateBindStatus(@Param("bankId") Long bankId, @Param("userId") int userId, @Param("isBound") boolean isBound);

    @Query("SELECT COUNT(b) > 0 FROM Bank b WHERE b.userId = :userId AND b.isBound = true")
    boolean hasBoundBank(@Param("userId") int userId);
}
