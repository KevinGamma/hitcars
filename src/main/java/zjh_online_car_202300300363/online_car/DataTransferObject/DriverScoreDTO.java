package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;
import zjh_online_car_202300300363.online_car.entity.Driver;

@Data
public class DriverScoreDTO {
    private Driver driver;
    private double distance;
    private double score;
    private double compositeScore;

    public DriverScoreDTO(Driver driver, double distance, double score, double compositeScore) {
        this.driver = driver;
        this.distance = distance;
        this.score = score;
        this.compositeScore = compositeScore;
    }
}
