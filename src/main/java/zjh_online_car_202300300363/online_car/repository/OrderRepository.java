package zjh_online_car_202300300363.online_car.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zjh_online_car_202300300363.online_car.entity.Order;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {
    List<Order> findByStatusOrderByCreateTimeAsc(Integer status);

    List<Order> findByStatus(Integer status);

    @Modifying
    @Query("UPDATE Order o SET o.status = :newStatus WHERE o.orderId = :orderId AND o.status = :oldStatus")
    int updateStatusById(@Param("orderId") Integer orderId,
                         @Param("oldStatus") Integer oldStatus,
                         @Param("newStatus") Integer newStatus);

    @Override
    Optional<Order> findById(Integer orderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Order o WHERE o.orderId = :id")
    Optional<Order> findByIdWithLock(@Param("id") Integer id);

    Page<Order> findByCustomerIdAndStatus(Integer customerId, Integer status, Pageable pageable);
    Page<Order> findByCustomerId(Integer customerId, Pageable pageable);


    Order findFirstByDriverIdAndStatusIn(Integer driverId, int[] statuses);

    Page<Order> findByDriverIdAndStatus(Integer driverId, Integer driverId1, Pageable attr0);

    Page<Order> findByDriverId(Integer driverId, Pageable attr0);

    Order findByOrderId(Integer orderId);

    @Query("SELECT o FROM Order o WHERE " +
            "(CONCAT(o.orderId, '') LIKE %:keyword% OR " +
            "o.startAddress LIKE %:keyword% OR " +
            "o.endAddress LIKE %:keyword%) AND " +
            "o.status = :status")
    Page<Order> findByMultipleConditions(
            @Param("keyword") String keyword,
            @Param("status") Integer status,
            Pageable pageable);

    @Query("SELECT o FROM Order o WHERE " +
            "(:keyword IS NULL OR :keyword = '' OR " +
            "CONCAT(o.orderId, '') LIKE %:keyword% OR " +
            "o.startAddress LIKE %:keyword% OR " +
            "o.endAddress LIKE %:keyword%)")
    Page<Order> findByKeyword(@Param("keyword") String keyword, Pageable pageable);

    Page<Order> findByStatus(Integer status, Pageable pageable);

}