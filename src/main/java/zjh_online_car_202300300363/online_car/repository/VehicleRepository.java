package zjh_online_car_202300300363.online_car.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zjh_online_car_202300300363.online_car.entity.Vehicle;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, String> {

    List<Vehicle> findAllByDriverId(int driverId);

    boolean existsByVehicleId(String vehicleId);

    Vehicle findByDriverIdAndStatus(int driverId, int status);

    Optional<Vehicle> findByVehicleIdAndDriverId(String vehicleId, int driverId);

    Optional<Vehicle> findByDriverIdAndVehicleId(int driverId, String vehicleId);

    long countByDriverId(int driverId);

    List<Vehicle> findByDriverId(int driverId);

    Vehicle findByVehicleId(String vehicleId);

    @Query("SELECT v FROM Vehicle v WHERE " +
            "(:keyword IS NULL OR " +
            "v.vehicleId LIKE %:keyword% OR " +
            "v.color LIKE %:keyword%)")
    Page<Vehicle> findByKeyword(@Param("keyword") String keyword, Pageable pageable);

    void deleteById(String vehicleId);
}