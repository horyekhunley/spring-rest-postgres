package tech.mahbub.restapi.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import tech.mahbub.restapi.model.Person;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PersonRepository {
    private final JdbcTemplate jdbc;
    public PersonRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public void insert(Person person) {
        jdbc.update("INSERT INTO person (id, name) VALUES (?, ?)", person.id(), person.name());
    }
    public List<Person> all() {
        return jdbc.query("SELECT id, name FROM person ORDER BY id", (rs, n) ->
            new Person(rs.getObject("id", UUID.class), rs.getString("name")));
    }
    public Optional<Person> find(UUID id) {
        return jdbc.query("SELECT id, name FROM person WHERE id = ?", (rs, n) ->
            new Person(rs.getObject("id", UUID.class), rs.getString("name")), id).stream().findFirst();
    }
    public int update(UUID id, String name) {
        return jdbc.update("UPDATE person SET name = ? WHERE id = ?", name, id);
    }
    public int delete(UUID id) {
        return jdbc.update("DELETE FROM person WHERE id = ?", id);
    }
    public void record(String operation, Instant at) {
        jdbc.update("INSERT INTO person_activity (operation, occurred_at) VALUES (?, ?)", operation, Timestamp.from(at));
    }
    public record DailyActivity(LocalDate date, long created, long updated, long deleted) {}
    public List<DailyActivity> activity(Instant start, Instant end) {
        return jdbc.query("""
            SELECT (occurred_at AT TIME ZONE 'UTC')::date AS day,
                   count(*) FILTER (WHERE operation = 'CREATED') AS created,
                   count(*) FILTER (WHERE operation = 'UPDATED') AS updated,
                   count(*) FILTER (WHERE operation = 'DELETED') AS deleted
            FROM person_activity WHERE occurred_at >= ? AND occurred_at <= ?
            GROUP BY day ORDER BY day
            """, (rs, n) -> new DailyActivity(rs.getObject("day", LocalDate.class),
                rs.getLong("created"), rs.getLong("updated"), rs.getLong("deleted")),
            Timestamp.from(start), Timestamp.from(end));
    }
}
