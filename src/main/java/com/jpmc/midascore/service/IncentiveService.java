package com.jpmc.midascore.service;

import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.model.Incentive;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class IncentiveService {

    private static final Logger logger = LoggerFactory.getLogger(IncentiveService.class);
    private static final String INCENTIVE_API_URL = "http://localhost:8080/incentive";

    @Autowired
    private RestTemplate restTemplate;

    public float getIncentive(Transaction transaction) {
        try {
            Incentive incentive = restTemplate.postForObject(INCENTIVE_API_URL, transaction, Incentive.class);
            float incentiveAmount = (incentive != null) ? incentive.getAmount() : 0.0f;
            logger.info("Received incentive amount: {} for transaction: sender={}, recipient={}, amount={}",
                incentiveAmount, transaction.getSenderId(), transaction.getRecipientId(), transaction.getAmount());
            return incentiveAmount;
        } catch (Exception e) {
            logger.error("Error calling incentive API for transaction: sender={}, recipient={}, amount={}",
                transaction.getSenderId(), transaction.getRecipientId(), transaction.getAmount(), e);
            return 0.0f;
        }
    }
}
