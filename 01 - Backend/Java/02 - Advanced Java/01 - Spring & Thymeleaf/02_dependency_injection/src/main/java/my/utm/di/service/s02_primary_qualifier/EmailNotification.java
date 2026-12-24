package my.utm.di.service.s02_primary_qualifier;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

/* ============================================================ */
/* 5.2 - Primary Bean & Default Bean Naming                     */
/* ============================================================ */

// @Primary marks this bean as the default candidate when multiple NotificationService beans exist.
// Without an explicit name, Spring lowercases the first letter and registers this bean as "emailNotification".
// If the first two letters are uppercase (e.g., VIPBookingService), Spring keeps the original casing.
@Primary
@Service
public class EmailNotification implements NotificationService {

    @Override
    public String getChannelInfo() {
        return "Email Notification (Primary Bean)";
    }
}
