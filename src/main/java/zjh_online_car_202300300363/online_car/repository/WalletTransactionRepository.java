package zjh_online_car_202300300363.online_car.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import zjh_online_car_202300300363.online_car.entity.WalletTransaction;

import java.util.List;

public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Integer> {

    List<WalletTransaction> findByUserIdAndType(int userId, int type);
    List<WalletTransaction> findByUserId(int userId);
}
