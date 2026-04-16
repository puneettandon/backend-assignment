package com.puneet.backend.service.payment;

import com.puneet.backend.entity.Attempt;
import com.puneet.backend.entity.User;
import com.puneet.backend.service.lottery.LotteryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class MockPaymentService implements PaymentService {


    @Override
    public void sendPaymentLink(User user, Attempt attempt) {

        System.out.println("Sending payment link to user: " + user.getUserId());

    }
}