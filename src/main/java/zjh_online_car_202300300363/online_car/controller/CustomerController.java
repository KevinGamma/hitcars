package zjh_online_car_202300300363.online_car.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import zjh_online_car_202300300363.online_car.DataTransferObject.CustomerAdminDTO;
import zjh_online_car_202300300363.online_car.entity.Customer;
import zjh_online_car_202300300363.online_car.entity.User;
import zjh_online_car_202300300363.online_car.repository.CustomerRepository;
import zjh_online_car_202300300363.online_car.repository.UserRepository;
import zjh_online_car_202300300363.online_car.service.CustomerService;

import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@CrossOrigin
public class CustomerController {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private UserRepository userRepository;

    private final BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();

    @GetMapping("/api/admin/customers")
    public Map<String, Object> getCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {

        Pageable pageable = PageRequest.of(page, size);

        List<User> passengerUsers = keyword == null ?
                userRepository.findByRole(0) :
                userRepository.findByNameContainingOrPhoneContainingOrCardIdContaining(keyword, keyword, keyword);

        List<Integer> passengerUserIds = passengerUsers.stream()
                .map(User::getUserId)
                .collect(Collectors.toList());

        Page<Customer> customerPage = customerRepository.findByUserIdIn(passengerUserIds, pageable);

        Map<Integer, User> userMap = passengerUsers.stream()
                .collect(Collectors.toMap(User::getUserId, user -> user));

        List<CustomerAdminDTO> customerAdminDTOs = customerPage.getContent().stream()
                .map(customer -> {
                    CustomerAdminDTO dto = new CustomerAdminDTO();
                    dto.setCustomerId(customer.getCustomerId());
                    dto.setUserId(customer.getUserId());
                    dto.setHomeAddress(customer.getHomeAddress());
                    dto.setCompanySchoolAddress(customer.getCompanySchoolAddress());
                    dto.setBankId(customer.getBankId());

                    User user = userMap.get(customer.getUserId());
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
                "content", customerAdminDTOs,
                "totalElements", customerPage.getTotalElements()
        );
    }

    @PutMapping("/api/admin/customers/{userId}")
    public ResponseEntity<?> updateCustomer(@PathVariable int userId, @RequestBody CustomerAdminDTO dto) {
        try {
            Optional<User> userOptional = userRepository.findById(userId);
            if (!userOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("用户不存在");
            }

            Optional<Customer> customerOptional = customerRepository.findByUserId(userId);
            if (!customerOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("客户信息不存在");
            }

            User user = userOptional.get();
            Customer customer = customerOptional.get();

            user.setName(dto.getName());
            user.setPhone(dto.getPhone());
            user.setCardId(dto.getCardId());
            user.setStatus(dto.getStatus());
            if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
                user.setPassword(bCryptPasswordEncoder.encode(dto.getPassword()));
            }
            userRepository.save(user);

            customer.setHomeAddress(dto.getHomeAddress());
            customer.setCompanySchoolAddress(dto.getCompanySchoolAddress());
            customer.setBankId(dto.getBankId());
            customerRepository.save(customer);

            return ResponseEntity.ok("更新成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/api/admin/customers/delete")
    public ResponseEntity<?> deleteCustomer(@RequestBody Map<String, Integer> request) {
        try {
            Integer customerId = request.get("customerId");
            if (customerId == null) {
                return ResponseEntity.badRequest().body("客户ID不能为空");
            }

            Optional<Customer> customerOptional = customerRepository.findById(customerId);
            if (!customerOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("客户信息不存在");
            }

            Customer customer = customerOptional.get();
            Integer userId = customer.getUserId();

            customerRepository.deleteById(customerId);

            if (userId != null) {
                userRepository.deleteById(userId);
            }

            return ResponseEntity.ok("删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("删除失败: " + e.getMessage());
        }
    }
}
