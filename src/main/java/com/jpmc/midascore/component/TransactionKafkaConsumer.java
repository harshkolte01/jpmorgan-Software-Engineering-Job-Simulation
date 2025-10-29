package com.jpmc.midascore.component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.service.TransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionKafkaConsumer {

    private static final Logger logger = LoggerFactory.getLogger(TransactionKafkaConsumer.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private TransactionService transactionService;

    @KafkaListener(topics = "${general.kafka-topic}")
    public void handleTransaction(String transactionJson) {
        try {
            Transaction transaction = objectMapper.readValue(transactionJson, Transaction.class);
            logger.info("Received transaction: {}", transaction);

            boolean processed = transactionService.processTransaction(transaction);
            if (processed) {
                logger.info("Transaction processed successfully");
            } else {
                logger.warn("Transaction rejected");
            }

        } catch (Exception e) {
            logger.error("Error processing transaction: {}", transactionJson, e);
        }
    }
}
