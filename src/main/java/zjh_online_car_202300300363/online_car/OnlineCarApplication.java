package zjh_online_car_202300300363.online_car;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

@SpringBootApplication(exclude = {SecurityAutoConfiguration.class})
public class OnlineCarApplication {


    public static void main(String[] args) {
        SpringApplication.run(OnlineCarApplication.class, args);
    }

}
