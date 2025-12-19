package zjh_online_car_202300300363.online_car.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zjh_online_car_202300300363.online_car.entity.Admin;

import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Integer> {
    Optional<Admin> findByUsername(String username);

    boolean existsByUsername(String username);

    @Query("select count(a)>0 from Admin a where a.username= :username and a.password= :password")
    boolean findByUsernameAndPassword(@Param("username") String username,@Param("password") String password);
}