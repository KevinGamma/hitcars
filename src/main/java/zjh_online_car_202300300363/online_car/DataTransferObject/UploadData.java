package zjh_online_car_202300300363.online_car.DataTransferObject;

import lombok.Data;

@Data
public class UploadData {
    private boolean success;
    private String message;
    private String avatarUrl;

    public UploadData(boolean success,String message){
        this.success=success;
        this.message=message;
    }

    public UploadData(boolean success,String message,String avatarUrl){
        this.success=success;
        this.message=message;
        this.avatarUrl=avatarUrl;
    }
}
