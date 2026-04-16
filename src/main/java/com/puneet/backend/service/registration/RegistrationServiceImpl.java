package com.puneet.backend.service.registration;


import com.puneet.backend.dto.request.RegistrationRequest;
import com.puneet.backend.dto.response.RegistrationResponse;
import com.puneet.backend.entity.Lottery;
import com.puneet.backend.entity.User;
import com.puneet.backend.enums.UserStatus;
import com.puneet.backend.exception.CustomException;
import com.puneet.backend.repository.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class RegistrationServiceImpl implements RegistrationService {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private LotteryRepository lotteryRepo;

    @Autowired
    private WinnerHistoryRepository winnerHistoryRepo;

    @Override
    public RegistrationResponse register(RegistrationRequest request) {

        Lottery lottery = lotteryRepo.findActiveLottery();

        if (lottery == null ||
                LocalDateTime.now().isBefore(lottery.getStartTime()) ||
                LocalDateTime.now().isAfter(lottery.getEndTime())) {
            throw new CustomException("Registration closed");
        }

        String aadhar = request.getAadhar();
        Optional<User> existing =
                userRepo.findByAadharAndLotteryId(aadhar, lottery.getLotteryId());

        if (existing.isPresent()) {
            return new RegistrationResponse("SUCCESS", "Already registered");
        }

        List<Long> last5LotteryIds = lotteryRepo.findLast5LotteryIds();

        boolean isRecentWinner =
                winnerHistoryRepo.existsInLast5Lotteries(aadhar, last5LotteryIds);

        if (isRecentWinner) {
            return new RegistrationResponse("REJECTED",
                    "User won in last 5 lotteries");
        }

        try {
            User user = new User();
            user.setAadhar(aadhar);
            user.setName(request.getName());
            user.setMobile(request.getMobile());
            user.setEmail(request.getEmail());
            user.setLotteryId(lottery.getLotteryId());
            user.setStatus(UserStatus.REGISTERED);

            userRepo.save(user);

        } catch (DataIntegrityViolationException e) {
            return new RegistrationResponse("SUCCESS", "Already registered");
        }

        return new RegistrationResponse("SUCCESS", "Registered successfully");
    }
}