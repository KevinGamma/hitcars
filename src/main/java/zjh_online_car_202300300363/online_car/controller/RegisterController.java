package zjh_online_car_202300300363.online_car.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import zjh_online_car_202300300363.online_car.DataTransferObject.CustomerRegisterData;
import zjh_online_car_202300300363.online_car.DataTransferObject.DriverRegisterData;
import zjh_online_car_202300300363.online_car.entity.Customer;
import zjh_online_car_202300300363.online_car.entity.Driver;
import zjh_online_car_202300300363.online_car.entity.User;
import zjh_online_car_202300300363.online_car.repository.CustomerRepository;
import zjh_online_car_202300300363.online_car.repository.DriverRepository;
import zjh_online_car_202300300363.online_car.repository.UserRepository;

import java.math.BigDecimal;

@RestController
@CrossOrigin
public class RegisterController {
    @Autowired
    private UserRepository userRepository;

    private final BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private DriverRepository driverRepository;

    @PostMapping("/api/register/customer")
    public String registerCustomer(@RequestBody CustomerRegisterData customerRegisterData) {
        if(userRepository.existsByPhone(customerRegisterData.getPhone())) {
            return "手机号已被注册";
        }
        else {
            try{
                User user = new User();
                user.setPhone(customerRegisterData.getPhone());
                user.setPassword(bCryptPasswordEncoder.encode(customerRegisterData.getPassword()));
                user.setName(customerRegisterData.getName());
                user.setCardId(customerRegisterData.getCardId());
                user.setStatus(1);
                user.setRole(0);
                User userSaved = userRepository.save(user);

                Customer customer = new Customer();
                customer.setUserId(userSaved.getUserId());
                customer.setHomeAddress(customerRegisterData.getHomeAddress());
                customer.setCompanySchoolAddress(customerRegisterData.getCompanySchoolAddress());
                customerRepository.save(customer);

                return "乘客注册成功";
            }
            catch (Exception e) {
                return "注册失败："+e.getMessage();
            }
        }
    }

    @PostMapping("/api/register/driver")
    public String registerDriver(@RequestBody DriverRegisterData driverRegisterData){
        if(userRepository.existsByPhone(driverRegisterData.getPhone())) {
            return "手机账号已被注册";
        }
        else{
            try{
                User user = new User();
                user.setPhone(driverRegisterData.getPhone());
                user.setPassword(bCryptPasswordEncoder.encode(driverRegisterData.getPassword()));
                user.setName(driverRegisterData.getName());
                user.setCardId(driverRegisterData.getCardId());
                user.setStatus(1);
                user.setRole(1);
                User userSaved=userRepository.save(user);

                Driver driver = new Driver();
                driver.setUserId(userSaved.getUserId());
                driver.setDriverLicenseId(driverRegisterData.getDriverLicenseId());
                driver.setBankId(driverRegisterData.getBankId());
                driver.setScore(BigDecimal.valueOf(3.0));
                driver.setBanEndTime(null);
                driverRepository.save(driver);

                return "司机注册成功";
            }
            catch (Exception e){
                return "注册失败"+e.getMessage();
            }
        }
    }


}
