package zjh_online_car_202300300363.online_car.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zjh_online_car_202300300363.online_car.entity.Customer;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer,Integer> {
    Customer findByUserId(Integer id);
    @Query("SELECT c FROM Customer c JOIN User u ON u.userId = c.userId WHERE " +
            "u.name LIKE %:keyword% OR " +
            "u.phone LIKE %:keyword% OR " +
            "c.homeAddress LIKE %:keyword% "
    )
    Page<Customer> findByKeyword(@Param("keyword") String keyword, Pageable pageable);

    Page<Customer> findByUserIdIn(List<Integer> userIds, Pageable pageable);
    Optional<Customer> findByUserId(int userId);
    void deleteByUserId(int userId);

}
