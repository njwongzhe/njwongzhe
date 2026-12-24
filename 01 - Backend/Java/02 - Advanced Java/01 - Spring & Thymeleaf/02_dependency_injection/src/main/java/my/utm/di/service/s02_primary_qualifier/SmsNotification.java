package my.utm.di.service.s02_primary_qualifier;

import org.springframework.stereotype.Service;

/* ============================================================ */
/* 5.2 - Explicit Bean Name For @Qualifier Selection            */
/* ============================================================ */

// Register a second bean with an explicit name so @Qualifier("smsNotification") can select it.
@Service("smsNotification")
public class SmsNotification implements NotificationService {

    @Override
    public String getChannelInfo() {
        return "SMS Notification (Selected via @Qualifier)";
    }
}
