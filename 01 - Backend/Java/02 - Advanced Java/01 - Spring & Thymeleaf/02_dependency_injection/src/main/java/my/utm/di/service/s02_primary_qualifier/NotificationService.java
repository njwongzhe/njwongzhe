package my.utm.di.service.s02_primary_qualifier;

/* ============================================================ */
/* 5.2 - Ambiguity Resolution (@Primary & @Qualifier)           */
/* ============================================================ */

// Shared interface decoupling consumers from concrete notification implementations.
public interface NotificationService {

    // Describe the active notification channel for demonstration purposes.
    String getChannelInfo();
}
