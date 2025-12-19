package zjh_online_car_202300300363.online_car.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zjh_online_car_202300300363.online_car.entity.OrderRejection;

import java.util.List;

@Repository
public interface OrderRejectionRepository extends JpaRepository<OrderRejection, Long> {

    @Query("SELECT COUNT(or) > 0 FROM OrderRejection or WHERE or.orderId = :orderId AND or.userId = :userId")
    boolean existsByOrderIdAndUserId(@Param("orderId") Integer orderId, @Param("userId") Integer userId);

    @Query("SELECT or FROM OrderRejection or WHERE or.orderId = :orderId ORDER BY or.rejectionTime ASC")
    List<OrderRejection> findByOrderIdOrderByRejectionTimeAsc(@Param("orderId") Integer orderId);

    @Query("SELECT or.userId FROM OrderRejection or WHERE or.orderId = :orderId")
    List<Integer> findUserIdsByOrderId(@Param("orderId") Integer orderId);
}
