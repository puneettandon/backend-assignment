package com.puneet.backend.service.lottery;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LotteryScheduler {

    @Autowired
    private LotteryService lotteryService;

    @Scheduled(cron = "0 0 13 * * ?")
    public void runLottery() {
        lotteryService.startLottery();
    }
}