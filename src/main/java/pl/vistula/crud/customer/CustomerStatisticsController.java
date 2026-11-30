package pl.vistula.crud.customer;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers/statistics")
public class CustomerStatisticsController {

    private static final String CONTRIBUTOR_STUDENT_ID = "72564";

    private final CustomerService customerService;

    public CustomerStatisticsController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getStatistics() {
        return ResponseEntity.ok(Map.of(
                "totalCustomers", customerService.count(),
                "contributorStudentId", CONTRIBUTOR_STUDENT_ID
        ));
    }
}
