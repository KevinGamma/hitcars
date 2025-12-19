package zjh_online_car_202300300363.online_car.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import zjh_online_car_202300300363.online_car.DataTransferObject.DriverAdminDTO;
import zjh_online_car_202300300363.online_car.DataTransferObject.DriverDTO;
import zjh_online_car_202300300363.online_car.entity.Driver;
import zjh_online_car_202300300363.online_car.entity.User;
import zjh_online_car_202300300363.online_car.repository.DriverRepository;
import zjh_online_car_202300300363.online_car.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@CrossOrigin
public class DriverController {
    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private UserRepository userRepository;

    private final BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();

    @GetMapping("/api/driver/getDriverIdByUserId/{userId}")
    public ResponseEntity<?> getDriverIdByUserId(@PathVariable Integer userId) {
        if (userId == null || userId <= 0) {
            return ResponseEntity.badRequest().body("无效的用户ID");
        }

        Driver driver = driverRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("未找到用户ID为" + userId + "的司机信息"));
        if (driver == null) {
            return ResponseEntity.ok("该用户未注册为司机");
        }

        return ResponseEntity.ok(driver.getDriverId());
    }

    @GetMapping("/api/admin/drivers")
    public Map<String, Object> getDrivers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {

        try {
            Pageable pageable;
            pageable = PageRequest.of(page, size);
            Page<Driver> driverPage;

            List<User> driverUsers = userRepository.findByRole(1);
            List<Integer> driverUserIds = driverUsers.stream()
                    .map(User::getUserId)
                    .collect(Collectors.toList());

            if (keyword == null || keyword.trim().isEmpty()) {
                driverPage = driverRepository.findByUserIdIn(driverUserIds, pageable);
            } else {
                driverPage = driverRepository.findByKeyword(keyword, pageable);
            }

            Map<Integer, User> userMap = driverUsers.stream()
                    .collect(Collectors.toMap(User::getUserId, user -> user));

            List<DriverAdminDTO> dtos = driverPage.getContent().stream()
                    .map(driver -> {
                        DriverAdminDTO dto = new DriverAdminDTO();
                        dto.setDriverId(driver.getDriverId());
                        dto.setUserId(driver.getUserId());
                        dto.setDriverLicenseId(driver.getDriverLicenseId());
                        dto.setBankId(driver.getBankId());
                        dto.setScore(driver.getScore());

                        User user = userMap.get(driver.getUserId());
                        if (user != null) {
                            dto.setName(user.getName());
                            dto.setPhone(user.getPhone());
                            dto.setCardId(user.getCardId());
                            dto.setStatus(user.getStatus());
                            dto.setPassword(user.getPassword());
                            dto.setRegisterTime(user.getRegisterTime());
                        }
                        return dto;
                    })
                    .collect(Collectors.toList());

            return Map.of(
                    "content", dtos,
                    "totalElements", driverPage.getTotalElements()
            );
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("获取司机数据失败: " + e.getMessage());
        }
    }

    @PostMapping("/api/admin/drivers/add")
    public ResponseEntity<?> addDriver(@RequestBody DriverDTO dto) {
        try {
            if (dto.getName() == null || dto.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("姓名不能为空");
            }
            if (dto.getPhone() == null || dto.getPhone().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("手机号不能为空");
            }
            if (dto.getPassword() == null || dto.getPassword().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("密码不能为空");
            }
            if (dto.getDriverLicenseId() == null || dto.getDriverLicenseId().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("驾驶证号不能为空");
            }

            if (userRepository.findByPhone(dto.getPhone()) != null) {
                return ResponseEntity.badRequest().body("手机号已被注册");
            }

            User user = new User();
            user.setName(dto.getName().trim());
            user.setPhone(dto.getPhone().trim());
            user.setPassword(bCryptPasswordEncoder.encode(dto.getPassword().trim()));
            user.setCardId(dto.getCardId() != null && !dto.getCardId().trim().isEmpty()
                    ? dto.getCardId().trim()
                    : null);
            user.setRole(1);
            user.setStatus(1);
            user.setRegisterTime(LocalDateTime.now());
            User savedUser = userRepository.save(user);

            Driver driver = new Driver();
            driver.setUserId(savedUser.getUserId());
            driver.setDriverLicenseId(dto.getDriverLicenseId().trim());
            driver.setBankId(dto.getBankId() != null ? dto.getBankId().trim() : "");
            driver.setScore(dto.getScore() != null ? dto.getScore() : new BigDecimal("5.0"));
            driverRepository.save(driver);

            return ResponseEntity.ok("司机添加成功");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("添加失败: " + e.getMessage());
        }
    }

    @PutMapping("/api/admin/drivers/ban/{driverId}")
    public ResponseEntity<?> banDriver(
            @PathVariable int driverId,
            @RequestBody Map<String, Integer> request) {
        try {
            Integer banHours = request.get("banHours");
            if (banHours == null) {
                return ResponseEntity.badRequest().body("封禁时长不能为空");
            }

            Optional<Driver> driverOptional = driverRepository.findById(driverId);
            if (!driverOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("司机不存在");
            }

            Driver driver = driverOptional.get();
            Optional<User> userOptional = userRepository.findById(driver.getUserId());
            if (!userOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("用户不存在");
            }

            User user = userOptional.get();
            user.setStatus(0);

            LocalDateTime banEndTime;
            if (banHours == -1) {
                banEndTime = LocalDateTime.of(2999, 12, 31, 23, 59, 59);
            } else {
                banEndTime = LocalDateTime.now().plusHours(banHours);
            }
            driver.setBanEndTime(banEndTime);

            userRepository.save(user);
            driverRepository.save(driver);

            return ResponseEntity.ok("司机已成功封禁");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("封禁操作失败: " + e.getMessage());
        }
    }

    @PutMapping("/api/admin/drivers/status/{driverId}")
    public ResponseEntity<?> updateStatus(
            @PathVariable int driverId,
            @RequestBody Map<String, Object> request) {
        try {
            Integer status = (Integer) request.get("status");
            Boolean clearBan = (Boolean) request.getOrDefault("clearBan", false);

            if (status == null) {
                return ResponseEntity.badRequest().body("状态不能为空");
            }

            Optional<Driver> driverOptional = driverRepository.findById(driverId);
            if (!driverOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("司机不存在");
            }

            Driver driver = driverOptional.get();
            Optional<User> userOptional = userRepository.findById(driver.getUserId());
            if (!userOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("用户不存在");
            }

            User user = userOptional.get();
            user.setStatus(status);
            userRepository.save(user);

            if (status == 1 && clearBan) {
                driver.setBanEndTime(null);
                driverRepository.save(driver);
            }

            return ResponseEntity.ok("状态更新成功");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("操作失败: " + e.getMessage());
        }
    }

    @PutMapping("/api/admin/drivers/update/{driverId}")
    public ResponseEntity<?> updateDriver(
            @PathVariable int driverId,
            @RequestBody DriverDTO dto) {
        try {
            Optional<Driver> driverOptional = driverRepository.findById(driverId);
            if (!driverOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("司机不存在");
            }
            Optional<User> userOptional = userRepository.findById(dto.getUserId());
            if (!userOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("用户不存在");
            }

            User existingUserWithPhone = userRepository.findByPhone(dto.getPhone());
            if (existingUserWithPhone != null && existingUserWithPhone.getUserId()!=dto.getUserId()) {
                return ResponseEntity.badRequest().body("手机号已被其他用户使用");
            }

            User user = userOptional.get();
            user.setName(dto.getName().trim());
            user.setPhone(dto.getPhone().trim());
            user.setCardId(dto.getCardId() != null && !dto.getCardId().trim().isEmpty()
                    ? dto.getCardId().trim()
                    : null);
            user.setStatus(dto.getStatus());
            if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
                user.setPassword(bCryptPasswordEncoder.encode(dto.getPassword().trim()));
            }
            userRepository.save(user);

            Driver driver = driverOptional.get();
            driver.setDriverLicenseId(dto.getDriverLicenseId().trim());
            driver.setBankId(dto.getBankId() != null ? dto.getBankId().trim() : "");
            driverRepository.save(driver);

            return ResponseEntity.ok("更新成功");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/api/admin/drivers/delete/{driverId}")
    public ResponseEntity<?> deleteDriver(@PathVariable int driverId) {
        try {
            Optional<Driver> driverOptional = driverRepository.findById(driverId);
            if (!driverOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("司机不存在");
            }

            Driver driver = driverOptional.get();
            Integer userId = driver.getUserId();

            driverRepository.deleteById(driverId);

            if (userId != null) {
                userRepository.deleteById(userId);
            }

            return ResponseEntity.ok("删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("删除失败: " + e.getMessage());
        }
    }



}
