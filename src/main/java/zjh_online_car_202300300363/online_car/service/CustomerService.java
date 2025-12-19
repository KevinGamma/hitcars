package zjh_online_car_202300300363.online_car.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import zjh_online_car_202300300363.online_car.entity.Customer;
import zjh_online_car_202300300363.online_car.repository.CustomerRepository;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    public Page<Customer> findAllCustomers(Pageable pageable) {
        return customerRepository.findAll(pageable);
    }

    public Page<Customer> searchCustomers(String keyword, Pageable pageable) {
        return customerRepository.findByKeyword(keyword, pageable);
    }
}
