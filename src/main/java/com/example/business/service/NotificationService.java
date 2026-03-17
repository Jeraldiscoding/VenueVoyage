package com.example.business.service;

import com.example.business.model.*;
import com.example.business.entity.*;
import com.example.data.DAO.*;

import java.time.LocalDateTime;
import java.util.List;

public class NotificationService {
     private final NotificationDAO notificationDAO;
     private final NotificationPreferenceDAO notificationPreferenceDAO;

    /**
     * Constructor initializes DAO dependencies.
     */
    public NotificationService() {
        this.notificationDAO = new NotificationDAO();
        this.notificationPreferenceDAO = new NotificationPreferenceDAO();
    }

    /**
     * Send a notification to a user.
     * @param user
     * @param notification
     */
    public void sendNotification(User user, Notification notification) {
        notification.setUserId(user.getUserId());
        notification.setSentDateTime(LocalDateTime.now());

        // Check enabled preferences
        List<NotificationPreference> enabledPrefs = notificationPreferenceDAO.findEnabledByUserId(user.getUserId());

        if (enabledPrefs != null && !enabledPrefs.isEmpty()) {
            for (NotificationPreference pref : enabledPrefs) {
                System.out.println("Sending " + pref.getNotificationType() + " alert to " +
                        user.getUsername() + ": " + notification.getTitle() +
                        " - " + notification.getMessage());
            }
        } else {
            System.out.println("User " + user.getUsername() + " has no enabled notification preferences.");
        }

        // Save the notification in DAO
        if (notification.getNotificationId() == null) {
            notification.setNotificationId("notif-" + System.currentTimeMillis());
        }
        notificationDAO.save(notification);
    }

    /**
     * Send event-related notifications to all users subscribed to that event.
     * @param event
     * @param subscribers
     */
    public void sendEventNotifications(Event event, List<User> subscribers) {
        if (event == null || subscribers == null || subscribers.isEmpty()) {
        return;
    }

        for (User user : subscribers) {
            //create notif entity
            Notification notification = new Notification();
            notification.setNotificationId("notif-" + System.currentTimeMillis()); //for unique ID (simple)
            notification.setUserId(user.getUserId());
            notification.setEventId(event.getEventId());
            notification.setTitle("Update for " + event.getName());
            notification.setMessage("Event '" + event.getName() + "' has been updated or changed.");
            notification.setNotificationType("EVENT_UPDATE");
            notification.setSentDateTime(LocalDateTime.now());

            //send notif
            sendNotification(user, notification);
        }
    }
}