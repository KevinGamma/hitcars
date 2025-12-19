package zjh_online_car_202300300363.online_car.service;

import org.springframework.stereotype.Service;
import zjh_online_car_202300300363.online_car.entity.Wallet;
import zjh_online_car_202300300363.online_car.repository.WalletRepository;

@Service
public class WalletService {
    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

}
