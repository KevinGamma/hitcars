package zjh_online_car_202300300363.online_car.controller;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import zjh_online_car_202300300363.online_car.DataTransferObject.VehicleDTO;
import zjh_online_car_202300300363.online_car.DataTransferObject.VehicleRegisterData;
import zjh_online_car_202300300363.online_car.entity.Driver;
import zjh_online_car_202300300363.online_car.entity.User;
import zjh_online_car_202300300363.online_car.entity.Vehicle;
import zjh_online_car_202300300363.online_car.repository.DriverRepository;
import zjh_online_car_202300300363.online_car.repository.UserRepository;
import zjh_online_car_202300300363.online_car.repository.VehicleRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@CrossOrigin
public class VehicleController {

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/api/vehicle/driver/{driverId}")
    public List<Vehicle> getVehiclesByDriverId(@PathVariable Integer driverId) {
        return vehicleRepository.findAllByDriverId(driverId);
    }

    @PostMapping("/api/vehicle/register")
    public String registerVehicle(@RequestBody VehicleRegisterData dto) {
        if (!driverRepository.existsById(dto.getDriverId())) {
            return "司机不存在";
        }

        if (vehicleRepository.existsByVehicleId(dto.getVehicleId())) {
            return "该车牌号已被注册";
        }
        Vehicle vehicle = new Vehicle();
        vehicle.setVehicleId(dto.getVehicleId());
        vehicle.setDriverId(dto.getDriverId());
        vehicle.setStatus(0);
        vehicle.setType(dto.getType());
        vehicle.setColor(dto.getColor());

        try {
            vehicleRepository.save(vehicle);
            return "车辆注册成功";
        } catch (Exception e) {
            return "注册失败：" + e.getMessage();
        }
    }

    @PostMapping("/api/vehicle/updateStatus")
    public String updateVehicleStatus(@RequestBody VehicleStatusData data) {
        try {
            Vehicle vehicle = vehicleRepository.findByVehicleIdAndDriverId(data.getVehicleId(), data.getDriverId()).orElse(null);
            if (vehicle == null) {
                return "车辆不存在";
            }

            vehicle.setStatus(data.getStatus());
            vehicleRepository.save(vehicle);
            return "状态更新成功";
        } catch (Exception e) {
            return "更新失败：" + e.getMessage();
        }
    }

    @PostMapping("/api/vehicle/update")
    public String updateVehicle(@RequestBody VehicleUpdateData data) {
        try {
            Vehicle vehicle = vehicleRepository.findByVehicleIdAndDriverId(data.getVehicleId(), data.getDriverId()).orElse(null);
            if (vehicle == null) {
                return "车辆不存在";
            }

            vehicle.setType(data.getType());
            vehicle.setColor(data.getColor());
            vehicleRepository.save(vehicle);
            return "车辆信息更新成功";
        } catch (Exception e) {
            return "更新失败：" + e.getMessage();
        }
    }
    @GetMapping("/api/admin/vehicles")
    public Map<String, Object> getVehicles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Vehicle> vehiclePage;

        if (keyword == null || keyword.trim().isEmpty()) {
            vehiclePage = vehicleRepository.findAll(pageable);
        } else {
            vehiclePage = vehicleRepository.findByKeyword(keyword, pageable);
        }

        List<VehicleDTO> dtos = vehiclePage.getContent().stream()
                .map(vehicle -> {
                    VehicleDTO dto = new VehicleDTO();
                    BeanUtils.copyProperties(vehicle, dto);

                    Driver driver = driverRepository.findById(vehicle.getDriverId()).orElse(null);
                    if (driver != null) {
                        User driverUser = userRepository.findById(driver.getUserId()).orElse(null);
                        dto.setDriverName(driverUser != null ? driverUser.getName() : "未知司机");
                    } else {
                        dto.setDriverName("未知司机");
                    }
                    switch (vehicle.getType()) {
                        case 1: dto.setTypeName("经济型"); break;
                        case 2: dto.setTypeName("舒适型"); break;
                        case 3: dto.setTypeName("豪华型"); break;
                        default: dto.setTypeName("未知");
                    }
                    return dto;
                })
                .collect(Collectors.toList());

        return Map.of(
                "content", dtos,
                "totalElements", vehiclePage.getTotalElements()
        );
    }

    @PostMapping("/api/admin/vehicles/add")
    public ResponseEntity<?> addVehicle(@RequestBody Vehicle vehicle) {
        try {
            if (vehicle.getVehicleId() == null || vehicle.getVehicleId().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("车牌号不能为空");
            }
            Integer driverId = vehicle.getDriverId();
            if (driverId == null || driverId <= 0) {
                return ResponseEntity.badRequest().body("司机ID无效");
            }
            if (!driverRepository.existsById(driverId)) {
                return ResponseEntity.badRequest().body("司机不存在");
            }
            if (vehicleRepository.existsByVehicleId(vehicle.getVehicleId())) {
                return ResponseEntity.badRequest().body("该车牌号已存在");
            }

            vehicleRepository.save(vehicle);
            return ResponseEntity.ok("车辆添加成功");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("添加失败: " + e.getMessage());
        }
    }
    @PutMapping("/api/admin/vehicles/update/{vehicleId}")
    public ResponseEntity<?> updateVehicle(
            @PathVariable String vehicleId,
            @RequestBody Vehicle vehicle) {
        try {
            if (!vehicleRepository.existsByVehicleId(vehicleId)) {
                return ResponseEntity.status(404).body("车辆不存在");
            }

            Integer driverId = vehicle.getDriverId();
            if (driverId != null && driverId > 0 && !driverRepository.existsById(driverId)) {
                return ResponseEntity.badRequest().body("司机不存在");
            }

            vehicle.setVehicleId(vehicleId);
            vehicleRepository.save(vehicle);
            return ResponseEntity.ok("车辆更新成功");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/api/admin/vehicles/delete/{vehicleId}")
    public ResponseEntity<?> deleteVehicle(@PathVariable String vehicleId) {
        try {
            if (!vehicleRepository.existsByVehicleId(vehicleId)) {
                return ResponseEntity.status(404).body("车辆不存在");
            }

            vehicleRepository.deleteById(vehicleId);
            return ResponseEntity.ok("车辆删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("删除失败: " + e.getMessage());
        }
    }

    @PutMapping("/api/admin/vehicles/status/{vehicleId}")
    public ResponseEntity<?> updateStatus(
            @PathVariable String vehicleId,
            @RequestBody Map<String, Integer> request) {
        try {
            Integer status = request.get("status");
            if (status == null) {
                return ResponseEntity.badRequest().body("状态不能为空");
            }

            Vehicle vehicle = vehicleRepository.findByVehicleId(vehicleId);

            vehicle.setStatus(status);
            vehicleRepository.save(vehicle);

            return ResponseEntity.ok("状态更新成功");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("操作失败: " + e.getMessage());
        }
    }

    public static class VehicleStatusData {
        private Integer driverId;
        private String vehicleId;
        private Integer status;

        public Integer getDriverId() { return driverId; }
        public void setDriverId(Integer driverId) { this.driverId = driverId; }
        public String getVehicleId() { return vehicleId; }
        public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }
        public Integer getStatus() { return status; }
        public void setStatus(Integer status) { this.status = status; }
    }
    public static class VehicleUpdateData {
        private Integer driverId;
        private String vehicleId;
        private Integer type;
        private String color;

        public Integer getDriverId() { return driverId; }
        public void setDriverId(Integer driverId) { this.driverId = driverId; }
        public String getVehicleId() { return vehicleId; }
        public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }
        public Integer getType() { return type; }
        public void setType(Integer type) { this.type = type; }
        public String getColor() { return color; }
        public void setColor(String color) { this.color = color; }
    }
}
