package tech.mahbub.restapi.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.mahbub.restapi.dao.PersonRepository;
import tech.mahbub.restapi.dao.PersonRepository.DailyActivity;
import tech.mahbub.restapi.model.Person;
import java.time.*;
import java.util.*;

@Service
public class PersonService {
    private final PersonRepository repository;
    private final Clock clock;
    public PersonService(PersonRepository repository, Clock clock) {
        this.repository = repository; this.clock = clock;
    }
    @Transactional
    public Person create(String name) {
        Person person = new Person(UUID.randomUUID(), name.trim());
        repository.insert(person);
        repository.record("CREATED", clock.instant());
        return person;
    }
    public List<Person> all() { return repository.all(); }
    public Optional<Person> find(UUID id) { return repository.find(id); }
    @Transactional
    public Optional<Person> update(UUID id, String name) {
        String trimmed = name.trim();
        if (repository.update(id, trimmed) == 0) return Optional.empty();
        repository.record("UPDATED", clock.instant());
        return Optional.of(new Person(id, trimmed));
    }
    @Transactional
    public boolean delete(UUID id) {
        if (repository.delete(id) == 0) return false;
        repository.record("DELETED", clock.instant());
        return true;
    }
    public List<DailyActivity> activity(int days) {
        if (days < 1 || days > 365) throw new IllegalArgumentException("Invalid day count");
        Instant now = clock.instant();
        LocalDate today = now.atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate first = today.minusDays(days - 1);
        Map<LocalDate, DailyActivity> rows = new HashMap<>();
        for (DailyActivity row : repository.activity(first.atStartOfDay(ZoneOffset.UTC).toInstant(), now))
            rows.put(row.date(), row);
        List<DailyActivity> result = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate date = first.plusDays(i);
            result.add(rows.getOrDefault(date, new DailyActivity(date, 0, 0, 0)));
        }
        return result;
    }
}
