package hu.offlimits.repository;

import hu.offlimits.model.Category;
import hu.offlimits.model.Exercise;
import hu.offlimits.model.Level;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ExerciseRepository extends JdbcSupport {

    public ExerciseRepository(JdbcTemplate jdbc) {
        super(jdbc);
    }

    /** A 150 könyvtári gyakorlat + a felhasználó saját egyéni gyakorlatai (admin: userId = -1). */
    public List<Exercise> findVisibleTo(long userId) {
        return jdbc.query("SELECT id, name, muscle_group, description, difficulty FROM exercises "
                        + "WHERE created_by IS NULL OR created_by = ? ORDER BY id",
                (rs, i) -> new Exercise(rs.getLong("id"), rs.getString("name"), rs.getString("muscle_group"),
                        rs.getString("description"), Level.fromCode(rs.getString("difficulty"))), userId);
    }

    public boolean existsVisible(long exerciseId, long userId) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM exercises WHERE id = ? AND (created_by IS NULL OR created_by = ?)",
                Integer.class, exerciseId, userId);
        return n != null && n > 0;
    }

    public Optional<Long> findIdByName(String name) {
        return jdbc.query("SELECT id FROM exercises WHERE name = ? LIMIT 1", (rs, i) -> rs.getLong(1), name)
                .stream().findFirst();
    }

    public long createCustom(String name, Category category, long userId) {
        return insert("INSERT INTO exercises (name, muscle_group, description, difficulty, created_by) "
                + "VALUES (?, ?, NULL, 'beginner', ?)", name, category.group(), userId);
    }
}
