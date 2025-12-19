package zjh_online_car_202300300363.online_car.controller;

import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import zjh_online_car_202300300363.online_car.DataTransferObject.UpdatePasswordRequest;
import zjh_online_car_202300300363.online_car.DataTransferObject.UpdatePasswordResult;
import zjh_online_car_202300300363.online_car.DataTransferObject.UploadData;
import zjh_online_car_202300300363.online_car.DataTransferObject.UserProfileInfo;
import zjh_online_car_202300300363.online_car.entity.Customer;
import zjh_online_car_202300300363.online_car.entity.Driver;
import zjh_online_car_202300300363.online_car.entity.User;
import zjh_online_car_202300300363.online_car.repository.CustomerRepository;
import zjh_online_car_202300300363.online_car.repository.DriverRepository;
import zjh_online_car_202300300363.online_car.repository.UserRepository;

import java.util.Base64;
import java.util.Optional;

@RestController
@CrossOrigin
@RequestMapping("/api/user-profile")
public class UserProfileController {
    @Autowired
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final DriverRepository driverRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();

    public UserProfileController(
            UserRepository userRepository,
            CustomerRepository customerRepository,
            DriverRepository driverRepository
    ) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.driverRepository = driverRepository;
    }

    @GetMapping
    public ResponseEntity<UserProfileInfo> getUserProfile(
            @RequestParam("userId") Integer userId,
            @RequestParam("role") Integer role) {

        if (userId == null || role == null || (role != 0 && role != 1)) {
            return ResponseEntity.badRequest().body(null);
        }

        User user = userRepository.findByUserId(userId);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        UserProfileInfo profile = new UserProfileInfo();
        profile.setUserId(user.getUserId());
        profile.setRole(role);
        profile.setRoleName(role == 0 ? "乘客" : "司机");
        profile.setName(user.getName());
        profile.setPhone(user.getPhone());
        profile.setStatus(user.getStatus() == 1 ? "正常" : "禁用");

        if (user.getAvatar() != null) {
            String base64Avatar = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(user.getAvatar());
            profile.setAvatar(base64Avatar);
        }

        if (role == 0) {
            Customer customer = customerRepository.findByUserId(userId);
            if (customer != null) {
                profile.setCompanyAddress(customer.getCompanySchoolAddress());
                profile.setHomeAddress(customer.getHomeAddress());
            }
        }
        else {
            Driver driver = driverRepository.findByUserId(userId)
                    .orElseThrow(() -> new IllegalArgumentException("未找到用户ID为" + userId + "的司机信息"));
            if (driver != null) {
                profile.setDriverLicenseId(driver.getDriverLicenseId());
                profile.setBankId(driver.getBankId());
            }
        }

        return ResponseEntity.ok(profile);
    }

    @PutMapping("/update-password")
    public ResponseEntity<UpdatePasswordResult> updatePassword(@RequestBody UpdatePasswordRequest request) {
        User user = userRepository.findByUserId(request.getUserId());
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new UpdatePasswordResult(false, "用户不存在"));
        }

        if (!bCryptPasswordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            return ResponseEntity.ok(new UpdatePasswordResult(false, "原密码错误"));
        }

        if (request.getNewPassword().length() < 6 || request.getNewPassword().length() > 20) {
            return ResponseEntity.ok(new UpdatePasswordResult(false, "新密码长度需在6-20位之间"));
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            return ResponseEntity.ok(new UpdatePasswordResult(false, "两次输入的新密码不一致"));
        }

        user.setPassword(bCryptPasswordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        return ResponseEntity.ok(new UpdatePasswordResult(true, "密码修改成功"));
    }

    @PostMapping("/upload-avatar")
    public UploadData upLoadAvatar(@RequestParam("userId") int userId, @RequestParam("avatar") MultipartFile avatar){
        User user=userRepository.findByUserId(userId);
        if(user==null){
            return new UploadData(false,"用户不存在");
        }
        if(avatar.isEmpty()){
            return new UploadData(false,null);
        }
        long maxSize = 2 * 1024 * 1024;
        if (avatar.getSize() > maxSize) {
            return new UploadData(false, "头像文件大小不能超过2MB");
        }

        String contentType = avatar.getContentType();
        if (contentType == null || !contentType.matches("image/(jpeg|png)")) {
            return new UploadData(false, "仅支持JPG、PNG格式的头像");
        }

        try {
            byte[] avatarBytes = avatar.getBytes();

            user.setAvatar(avatarBytes);
            userRepository.save(user);

            String avatarBase64 = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(avatarBytes);

            return new UploadData(true, "头像上传成功", avatarBase64);

        } catch (Exception e) {
            e.printStackTrace();
            return new UploadData(false, "头像上传失败：" + e.getMessage());
        }
    }
}
