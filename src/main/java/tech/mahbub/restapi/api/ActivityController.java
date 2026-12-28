package tech.mahbub.restapi.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.mahbub.restapi.dao.PersonRepository.DailyActivity;
import tech.mahbub.restapi.service.PersonService;
import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
public class ActivityController {
    private final PersonService service;
    public ActivityController(PersonService service) { this.service = service; }
    @GetMapping("/person-activity")
    public ResponseEntity<List<DailyActivity>> activity(@RequestParam(defaultValue = "30") int days) {
        if (days < 1 || days > 365) return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(service.activity(days));
    }
}
