package zjh_online_car_202300300363.online_car.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import zjh_online_car_202300300363.online_car.DataTransferObject.StatisticDTO;
import zjh_online_car_202300300363.online_car.entity.Customer;
import zjh_online_car_202300300363.online_car.repository.CustomerRepository;
import zjh_online_car_202300300363.online_car.repository.DriverRepository;
import zjh_online_car_202300300363.online_car.repository.OrderRepository;
import zjh_online_car_202300300363.online_car.repository.VehicleRepository;

@Service
public class DashboardService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private OrderRepository orderRepository;

    public StatisticDTO getTotalStatistics() {
        long passengerCount = customerRepository.count();
        long driverCount = driverRepository.count();
        long vehicleCount = vehicleRepository.count();
        long orderCount = orderRepository.count();

        return new StatisticDTO(passengerCount, driverCount, vehicleCount, orderCount);
    }
}