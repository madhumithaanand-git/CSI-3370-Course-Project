package com.campus.equipment.service;

import com.campus.equipment.model.User;

public interface INotificationService {
    void sendNotification(User user, String message);
}
