package com.example.business.model;

import java.time.LocalDateTime;

public class NotificationModel {
    private String notificationId;
    private String userId;
    private String eventId;
    private String title;
    private String message;
    private LocalDateTime sentDateTime;
    private EventModel relatedEvent;

    //get and set
    public String getNotificationId() { return notificationId; }
    public void setNotificationId(String notificationId) { this.notificationId = notificationId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getSentDateTime() { return sentDateTime; }
    public void setSentDateTime(LocalDateTime sentDateTime) { this.sentDateTime = sentDateTime; }

    public EventModel getRelatedEvent() { return relatedEvent; }
    public void setRelatedEvent(EventModel relatedEvent) { this.relatedEvent = relatedEvent; }
}
