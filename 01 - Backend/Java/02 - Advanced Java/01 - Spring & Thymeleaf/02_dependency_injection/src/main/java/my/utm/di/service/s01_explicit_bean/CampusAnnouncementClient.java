package my.utm.di.service.s01_explicit_bean;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/* ============================================================ */
/* 4.3 - Consuming An Explicit @Bean Dependency                 */
/* ============================================================ */

// Demonstrate injecting an external library object (RestTemplate) registered via @Bean in AppConfig.
@Service
public class CampusAnnouncementClient {

    // Avoid instantiating external library classes directly inside a service or controller:
    // private final RestTemplate restTemplate = new RestTemplate();
    // Doing so reverts to the traditional approach and increases tight coupling.
    private final RestTemplate restTemplate;

    // Spring injects the @Bean-managed RestTemplate instance through the constructor.
    public CampusAnnouncementClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String getWelcomeMessage() {
        return "SCSE 3203 — Welcome to Campus Booking System (Client: " + restTemplate.getClass().getSimpleName() + ")";
    }
}
