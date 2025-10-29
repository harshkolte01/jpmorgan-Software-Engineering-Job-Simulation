package com.jpmc.midascore.service;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.repository.TransactionRecordRepository;
import com.jpmc.midascore.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {

    private static final Logger logger = LoggerFactory.getLogger(TransactionService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRecordRepository transactionRecordRepository;

    @Autowired
    private IncentiveService incentiveService;

    @Transactional
    public boolean processTransaction(Transaction transaction) {
        try {
            // Validate sender exists
            UserRecord sender = userRepository.findById(transaction.getSenderId());
            if (sender == null) {
                logger.warn("Invalid sender ID: {}", transaction.getSenderId());
                return false;
            }

            // Validate recipient exists
            UserRecord recipient = userRepository.findById(transaction.getRecipientId());
            if (recipient == null) {
                logger.warn("Invalid recipient ID: {}", transaction.getRecipientId());
                return false;
            }

            // Validate sender has sufficient balance
            if (sender.getBalance() < transaction.getAmount()) {
                logger.warn("Insufficient balance for sender {}: {} < {}",
                    sender.getName(), sender.getBalance(), transaction.getAmount());
                return false;
            }

            // Get incentive from API
            float incentiveAmount = incentiveService.getIncentive(transaction);

            // Process the transaction
            sender.setBalance(sender.getBalance() - transaction.getAmount());
            recipient.setBalance(recipient.getBalance() + transaction.getAmount() + incentiveAmount);

            // Save updated balances
            userRepository.save(sender);
            userRepository.save(recipient);

            // Record the transaction with incentive
            TransactionRecord record = new TransactionRecord(sender, recipient, transaction.getAmount(), incentiveAmount);
            transactionRecordRepository.save(record);

            logger.info("Transaction processed successfully: {} -> {}, amount: {}, incentive: {}",
                sender.getName(), recipient.getName(), transaction.getAmount(), incentiveAmount);

            // Log wilbur's balance if involved (for TaskFourTests)
            if (sender.getName().equals("wilbur") || recipient.getName().equals("wilbur")) {
                UserRecord wilbur = userRepository.findByName("wilbur");
                logger.info("WILBUR BALANCE: {}", wilbur.getBalance());
            }

            // Log waldorf's balance if involved (for TaskThreeTests)
            if (sender.getName().equals("waldorf") || recipient.getName().equals("waldorf")) {
                UserRecord waldorf = userRepository.findByName("waldorf");
                logger.info("WALDORF BALANCE: {}", waldorf.getBalance());
            }

            return true;

        } catch (Exception e) {
            logger.error("Error processing transaction: sender={}, recipient={}, amount={}",
                transaction.getSenderId(), transaction.getRecipientId(), transaction.getAmount(), e);
            return false;
        }
    }
}
