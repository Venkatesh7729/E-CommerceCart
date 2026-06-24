package com.ecommerce.util;

import com.ecommerce.enums.PaymentStatus;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class PaymentSimulator {

    private final Random random = new Random();

    public PaymentStatus processPayment() {

        int value = random.nextInt(100);

        return value < 80
                ? PaymentStatus.SUCCESS
                : PaymentStatus.FAILED;
    }
}