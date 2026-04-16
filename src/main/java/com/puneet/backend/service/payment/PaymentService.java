package com.puneet.backend.service.payment;


import com.puneet.backend.entity.Attempt;
import com.puneet.backend.entity.User;

public interface PaymentService {
    void sendPaymentLink(User user, Attempt attempt);
}

