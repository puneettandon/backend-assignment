package com.puneet.backend.service.lottery;

import com.puneet.backend.entity.Attempt;
import com.puneet.backend.entity.Lottery;
import com.puneet.backend.entity.User;
import com.puneet.backend.entity.WinnerHistory;
import com.puneet.backend.enums.AttemptStatus;
import com.puneet.backend.enums.UserStatus;
import com.puneet.backend.repository.AttemptRepository;
import com.puneet.backend.repository.LotteryRepository;
import com.puneet.backend.repository.UserRepository;
import com.puneet.backend.repository.WinnerHistoryRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class LotteryServiceImpl implements  LotteryService{

    private static final int MAX_WINNERS = 3;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private AttemptRepository attemptRepo;

    @Autowired
    private LotteryRepository lotteryRepo;

    @Autowired
    private WinnerHistoryRepository winnerHistoryRepo;

    public void startLottery() {

        Lottery lottery = lotteryRepo.findActiveLottery();

        if (lottery == null) {
            throw new RuntimeException("No active lottery");
        }

        processLottery(lottery.getLotteryId());
    }

    public void processLottery(Long lotteryId) {
        long winnerCount =
                userRepo.countByLotteryIdAndStatus(lotteryId, UserStatus.WON);

        if (winnerCount >= MAX_WINNERS) {
            System.out.println("All winners selected");
            return;
        }

        List<User> users = fetchCandidatesV2(lotteryId);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        for (User user : users) {

            executor.submit(() -> processUser(user, lotteryId));

            if (executor.isShutdown()) break;
        }

        executor.shutdown();
    }

    @Transactional
    public boolean processUser(User user, Long lotteryId) {

        user.setStatus(UserStatus.SELECTED);
        userRepo.save(user);

        Attempt attempt = new Attempt();
        attempt.setUserId(user.getUserId());
        attempt.setLotteryId(lotteryId);
        attempt.setStatus(AttemptStatus.PENDING);
        attempt.setExpiryTime(LocalDateTime.now().plusMinutes(5));

        attemptRepo.save(attempt);

        simulatePayment(attempt);

        return false;
    }

   /* public List<User> fetchCandidatesV1(Long lotteryId) {
        return userRepo.findTop50ByLotteryIdAndStatus(
                lotteryId, UserStatus.REGISTERED);
    }*/


    public List<User> fetchCandidatesV2(Long lotteryId) {
        Object[] result = userRepo.findMinMaxUserId(lotteryId);
        if (result == null || result.length == 0) {
            return List.of();
        }

        Object[] minMaxValues = result;
        if (result.length == 1 && result[0] instanceof Object[] nestedValues) {
            minMaxValues = nestedValues;
        }

        if (minMaxValues.length < 2 || minMaxValues[0] == null || minMaxValues[1] == null) {
            return List.of();
        }

        long min = ((Number) minMaxValues[0]).longValue();
        long max = ((Number) minMaxValues[0]).longValue();
        long randomId = min;

        if (max > min) {
            randomId = min + new Random().nextLong((max - min) + 1);
        }

        List<User> users = userRepo.findRandomUsers(
                lotteryId,
                randomId,
                PageRequest.of(0, 4)
        );

        if (users.isEmpty() && randomId > min) {
            return userRepo.findRandomUsers(
                    lotteryId,
                    min,
                    PageRequest.of(0, 4)
            );
        }

        return users;

    }

    public void simulatePayment(Attempt attempt) {

        new Thread(() -> {
            try {
                Thread.sleep(10000);

                boolean success = new Random().nextBoolean();

                if (success) {
                    handleSuccess(attempt.getAttemptId());
                } else {
                    handleFailure(attempt.getAttemptId());
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @Transactional
    public void handleSuccess(Long attemptId) {

        Attempt attempt = attemptRepo.findById(attemptId).orElseThrow();

        if (attempt.getStatus() != AttemptStatus.PENDING) return;

        attempt.setStatus(AttemptStatus.SUCCESS);
        attemptRepo.save(attempt);

        User user = userRepo.findById(attempt.getUserId()).orElseThrow();
        user.setStatus(UserStatus.WON);
        userRepo.save(user);

        WinnerHistory winnerHistory = new WinnerHistory();
        winnerHistory.setAadhar(user.getAadhar());
        winnerHistory.setLotteryId(user.getLotteryId());

        winnerHistoryRepo.save(winnerHistory);

        System.out.println("WINNER: " + user.getUserId());
    }

    public void handleFailure(Long attemptId) {

        Attempt attempt = attemptRepo.findById(attemptId).orElseThrow();

        if (attempt.getStatus() != AttemptStatus.PENDING) return;

        attempt.setStatus(AttemptStatus.FAILED);
        attemptRepo.save(attempt);

        User user = userRepo.findById(attempt.getUserId()).orElseThrow();
        user.setStatus(UserStatus.FAILED);
        userRepo.save(user);

        processLottery(attempt.getLotteryId());
    }
}