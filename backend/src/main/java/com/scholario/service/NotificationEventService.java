package com.scholario.service;

import com.scholario.entity.*;
import java.util.List;

public interface NotificationEventService {
    List<SchoolEvent> listEvents();
    SchoolEvent createEvent(SchoolEvent e);
    List<Notification> listNotifications();
    Notification sendNotification(Notification n);
    void markNotificationRead(Long id);
    NotificationPreference getNotificationPreference();
    NotificationPreference updateNotificationPreference(NotificationPreference pref);
    List<SupportTicket> listCommunications();
    SupportTicket createCommunication(SupportTicket t);
    SupportTicket replyCommunication(Long id, String replyText, String status);
    List<Certificate> listCertificates();
    Certificate issueCertificate(Long studentId, String type, String purpose);
    byte[] certificatePdf(Long id);
}
