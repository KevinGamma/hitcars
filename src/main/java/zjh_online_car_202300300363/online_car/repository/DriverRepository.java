package zjh_online_car_202300300363.online_car.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zjh_online_car_202300300363.online_car.entity.Customer;
import zjh_online_car_202300300363.online_car.entity.Driver;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver,Integer> {
    boolean existsById(Integer driverId);


    Optional<Driver> findByUserId(Integer userId);

    @Query("SELECT d FROM Driver d WHERE d.banEndTime IS NULL OR d.banEndTime < :now")
    List<Driver> findAvailableDrivers(LocalDateTime now);

    @Query("SELECT d FROM Driver d WHERE " +
            "(:keyword IS NULL OR " +
            "CONCAT(d.driverId, '') LIKE %:keyword% OR " +
            "d.driverLicenseId LIKE %:keyword%)")
    Page<Driver> findByKeyword(@Param("keyword") String keyword, Pageable pageable);

    Page<Driver> findByUserIdIn(List<Integer> userIds, Pageable pageable);

}
