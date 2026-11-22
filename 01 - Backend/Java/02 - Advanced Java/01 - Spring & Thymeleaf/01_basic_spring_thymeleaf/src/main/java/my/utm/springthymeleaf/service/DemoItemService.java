package my.utm.springthymeleaf.service;

import my.utm.springthymeleaf.model.DemoItem;
import my.utm.springthymeleaf.repository.DemoItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/* ============================================================ */
/* Business Logic Layer                                         */
/* ============================================================ */

// @Service marks this singleton bean as the mediator between controllers and repositories.
@Service
public class DemoItemService {

    private final DemoItemRepository repository;

    public DemoItemService(DemoItemRepository repository) {
        this.repository = repository;
    }

    // @Transactional(readOnly = true) optimizes read-only queries by skipping dirty checking.
    @Transactional(readOnly = true)
    public List<DemoItem> getAllItems() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public DemoItem getSampleItem() {
        return repository.findAll().getFirst();
    }

    // @Transactional wraps write operations in an atomic transaction (commits on success, rolls back on RuntimeException).
    @Transactional
    public DemoItem addItem(DemoItem item) {
        return repository.save(item);
    }
}
