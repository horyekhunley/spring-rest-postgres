package tech.mahbub.restapi.service;

import org.junit.jupiter.api.Test;
import tech.mahbub.restapi.dao.PersonRepository;
import tech.mahbub.restapi.dao.PersonRepository.DailyActivity;
import java.time.*;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PersonServiceTest {
    private final PersonRepository repository = mock(PersonRepository.class);
    private final Instant now = Instant.parse("2026-12-28T12:00:00Z");
    private final PersonService service = new PersonService(repository, Clock.fixed(now, ZoneOffset.UTC));

    @Test void createRecordsActivity() {
        var person = service.create("  Ada  ");
        assertEquals("Ada", person.name());
        verify(repository).insert(person);
        verify(repository).record("CREATED", now);
    }

    @Test void missingRecordsDoNotProduceEvents() {
        UUID id = UUID.randomUUID();
        assertTrue(service.update(id, "Ada").isEmpty());
        assertFalse(service.delete(id));
        verify(repository, never()).record(anyString(), any());
    }

    @Test void activityFillsMissingUtcDays() {
        var date = LocalDate.parse("2026-12-27");
        when(repository.activity(Instant.parse("2026-12-26T00:00:00Z"), now))
            .thenReturn(List.of(new DailyActivity(date, 2, 1, 0)));
        var rows = service.activity(3);
        assertEquals(3, rows.size());
        assertEquals(new DailyActivity(date, 2, 1, 0), rows.get(1));
        assertEquals(0, rows.get(2).created());
        assertThrows(IllegalArgumentException.class, () -> service.activity(366));
    }
}
