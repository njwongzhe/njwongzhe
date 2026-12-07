package my.utm.springthymeleaf.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import my.utm.springthymeleaf.service.DemoItemService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/* ============================================================ */
/* Thymeleaf Expression Utility Objects Controller              */
/* ============================================================ */

@Controller
@RequestMapping("/utilities")
public class C04_UtilityObjectDemoController {

    private final DemoItemService itemService;

    public C04_UtilityObjectDemoController(DemoItemService itemService) {
        this.itemService = itemService;
    }

    // Supply strings, nullable values, and booleans for #strings, #objects, and #bools.
    @GetMapping("/strings-objects")
    public String stringsAndObjects(Model model) {
        model.addAttribute("rawText", "  Spring Boot & Thymeleaf  ");
        model.addAttribute("nullableValue", null);
        model.addAttribute("isReady", Boolean.TRUE);
        model.addAttribute("flags", new boolean[] { true, true, false });
        return "02_thymeleaf_template/03_expression_utility_objects/01_strings_and_objects";
    }

    // Supply numeric values and lists for #numbers formatting and #aggregates calculations.
    @GetMapping("/numbers-aggregates")
    public String numbersAndAggregates(Model model) {
        model.addAttribute("price", 1234.567);
        model.addAttribute("ratio", 0.856);
        model.addAttribute("scores", List.of(80, 90, 100));
        return "02_thymeleaf_template/03_expression_utility_objects/02_numbers_and_aggregates";
    }

    // Supply List, Set, Map, and Array data for #lists, #sets, #maps, and #arrays.
    @GetMapping("/collections-arrays")
    public String collectionsAndArrays(Model model) {
        model.addAttribute("items", itemService.getAllItems());
        model.addAttribute("tags", List.of("Spring", "Thymeleaf", "Java"));
        model.addAttribute("uniqueRoles", Set.of("ADMIN", "STUDENT"));
        model.addAttribute("roleLabels", Map.of("ADMIN", "Administrator", "STUDENT", "Student User"));
        model.addAttribute("codes", new String[] { "CS101", "CS202", "CS303" });
        return "02_thymeleaf_template/03_expression_utility_objects/03_collections_and_arrays";
    }

    // Supply java.time and java.util.Date instances for #temporals and #dates formatting.
    @GetMapping("/dates-temporals")
    public String datesAndTemporals(Model model) {
        model.addAttribute("today", LocalDate.of(2026, 12, 7));
        model.addAttribute("nowDateTime", LocalDateTime.of(2026, 12, 7, 11, 30, 0));
        model.addAttribute("legacyDate", new Date());
        return "02_thymeleaf_template/03_expression_utility_objects/04_dates_and_temporals";
    }
}
