package tech.mahbub.restapi.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.mahbub.restapi.model.Person;
import tech.mahbub.restapi.service.PersonService;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/person")
public class PersonController {
    public record PersonRequest(@NotBlank @Size(max = 100) String name) {}
    private final PersonService service;
    public PersonController(PersonService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<Person> create(@Valid @RequestBody PersonRequest request) {
        Person person = service.create(request.name());
        return ResponseEntity.created(URI.create("/api/v1/person/" + person.id())).body(person);
    }
    @GetMapping
    public List<Person> all() { return service.all(); }
    @GetMapping("/{id}")
    public ResponseEntity<Person> find(@PathVariable UUID id) {
        return ResponseEntity.of(service.find(id));
    }
    @PutMapping("/{id}")
    public ResponseEntity<Person> update(@PathVariable UUID id, @Valid @RequestBody PersonRequest request) {
        return ResponseEntity.of(service.update(id, request.name()));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        return service.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
