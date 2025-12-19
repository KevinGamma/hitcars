package zjh_online_car_202300300363.online_car.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zjh_online_car_202300300363.online_car.entity.User;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User,Integer> {
    User findByUserId(int userId);
    User findByPhone(String phone);
    Boolean existsByPhone(String phone);

    List<User> findByRole(int role);
    List<User> findByNameContainingOrPhoneContainingOrCardIdContaining(String name, String phone, String cardId);

    void deleteByUserId(int userId);

    @Query("SELECT u FROM User u WHERE u.role = 1 AND " +
            "(u.name LIKE %:keyword% OR " +
            "u.phone LIKE %:keyword% OR " +
            "u.cardId LIKE %:keyword%)")
    List<User> findDriversByKeyword(@Param("keyword") String keyword);
}
