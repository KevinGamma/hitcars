package zjh_online_car_202300300363.online_car.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import zjh_online_car_202300300363.online_car.DataTransferObject.StatisticDTO;
import zjh_online_car_202300300363.online_car.service.DashboardService;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/statistics")
    public ResponseEntity<StatisticDTO> getStatistics() {
        StatisticDTO stats = dashboardService.getTotalStatistics();
        return ResponseEntity.ok(stats);
    }
}