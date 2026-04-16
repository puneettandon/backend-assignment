package com.puneet.backend.service.lottery;

public interface LotteryService {

    void startLottery();

    void processLottery(Long lotteryId);

    void handleSuccess(Long attemptId);

    void handleFailure(Long attemptId);
}