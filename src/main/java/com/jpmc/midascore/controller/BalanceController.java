package com.jpmc.midascore.controller;

import com.jpmc.midascore.foundation.Balance;
import com.jpmc.midascore.repository.UserRepository;
import com.jpmc.midascore.entity.UserRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BalanceController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/balance")
    public Balance getBalance(@RequestParam String userId) {
        try {
            // Try to parse userId as long for ID lookup
            long userIdLong = Long.parseLong(userId);
            UserRecord user = userRepository.findById(userIdLong);
            if (user != null) {
                return new Balance(user.getBalance());
            }
        } catch (NumberFormatException e) {
            // If userId is not a number, try to find by name
            UserRecord user = userRepository.findByName(userId);
            if (user != null) {
                return new Balance(user.getBalance());
            }
        }

        // If user not found, return balance of 0
        return new Balance(0.0f);
    }
}
