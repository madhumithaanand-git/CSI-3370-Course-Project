package com.campus.equipment.service;

import com.campus.equipment.model.User;
import org.springframework.stereotype.Service;

@Service
public class ConsoleNotificationService implements INotificationService {

    @Override
    public void sendNotification(User user, String message) {
        String recipient = (user != null && user.getEmail() != null) ? user.getEmail() : "unknown";
        System.out.println("[Notification] To " + recipient + ": " + message);
    }
}
