package zjh_online_car_202300300363.online_car.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import zjh_online_car_202300300363.online_car.DataTransferObject.LoginRequest;
import zjh_online_car_202300300363.online_car.DataTransferObject.LoginResult;
import zjh_online_car_202300300363.online_car.entity.Driver;
import zjh_online_car_202300300363.online_car.entity.User;
import zjh_online_car_202300300363.online_car.repository.DriverRepository;
import zjh_online_car_202300300363.online_car.repository.UserRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

@RestController
@CrossOrigin
public class LoginController {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DriverRepository driverRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostMapping("/api/login")
    public LoginResult login(@RequestBody LoginRequest loginRequest) {
        String phone = loginRequest.getPhone();
        if (phone == null || !phone.matches("^\\d+$")) {
            return new LoginResult(false, "请输入有效的手机号（仅支持数字）");
        }
        User user = userRepository.findByPhone(phone);
        if (user == null) {
            return new LoginResult(false, "手机号未注册");
        }
        if(!passwordEncoder.matches(loginRequest.getPassword(),user.getPassword())){
            return new LoginResult(false, "账号或密码输入错误");
        }

        if (user.getRole() == 1) {
            Driver driver = driverRepository.findByUserId(user.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("未找到用户ID为" + user.getUserId() + "的司机信息"));
            if (driver != null && driver.getBanEndTime() != null) {
                LocalDateTime banEndTime = driver.getBanEndTime();
                LocalDateTime now = LocalDateTime.now();

                if (now.isBefore(banEndTime)) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    String formattedTime = banEndTime.format(formatter);
                    return new LoginResult(false, "账号已被封禁至" + formattedTime + "，若有异议，请联系管理员");
                } else {
                    user.setStatus(1);
                    driver.setBanEndTime(null);
                    userRepository.save(user);
                    driverRepository.save(driver);
                }
            }
        }
        if(user.getStatus()==0){
            return new LoginResult(false, "账号已被禁用");
        }
        String avatarBase64 = null;
        if (user.getAvatar() != null) {
            avatarBase64 = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(user.getAvatar());
        }
        return new LoginResult(
                true,
                "success",
                user.getRole(),
                user.getUserId(),
                avatarBase64,
                user.getPhone(),
                user.getName(),
                user.getStatus(),
                user.getCardId()
        );
    }
}