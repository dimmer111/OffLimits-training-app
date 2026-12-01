package hu.offlimits.repository;

import hu.offlimits.model.Goal;
import hu.offlimits.model.Level;
import hu.offlimits.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class UserRepository extends JdbcSupport {
    private static final String SELECT = "SELECT u.id, u.username, u.email, u.password_hash, u.full_name, u.is_active, "
            + "u.created_at, u.last_login_at, f.goal, f.fitness_level "
            + "FROM users u LEFT JOIN user_fitness f ON f.user_id = u.id ";

    private static final RowMapper<User> MAPPER = (rs, i) -> new User(
            rs.getLong("id"), rs.getString("username"), rs.getString("email"), rs.getString("password_hash"),
            rs.getString("full_name"), rs.getInt("is_active") == 1,
            instant(rs.getTimestamp("created_at")), instant(rs.getTimestamp("last_login_at")),
            Goal.fromCode(rs.getString("goal")), Level.fromCode(rs.getString("fitness_level")));

    public UserRepository(JdbcTemplate jdbc) {
        super(jdbc);
    }

    public Optional<User> findById(long id) {
        return jdbc.query(SELECT + "WHERE u.id = ? AND u.is_deleted = 0", MAPPER, id).stream().findFirst();
    }

    public Optional<User> findByEmail(String email) {
        return jdbc.query(SELECT + "WHERE u.email = ? AND u.is_deleted = 0", MAPPER, email).stream().findFirst();
    }

    public List<User> findAll() {
        return jdbc.query(SELECT + "WHERE u.is_deleted = 0 ORDER BY u.id", MAPPER);
    }

    /** A törölt fiókokat is számolja, mert az e-mail egyedi marad. */
    public boolean emailExists(String email) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE email = ?", Integer.class, email);
        return n != null && n > 0;
    }

    public boolean usernameExists(String username) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE username = ?", Integer.class, username);
        return n != null && n > 0;
    }

    public long count() {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM users", Long.class);
        return n == null ? 0 : n;
    }

    public long create(String username, String email, String passwordHash, String fullName) {
        return insert("INSERT INTO users (username, email, password_hash, full_name) VALUES (?, ?, ?, ?)",
                username, email, passwordHash, fullName);
    }

    public void createFitness(long userId, Goal goal, Level level) {
        jdbc.update("INSERT INTO user_fitness (user_id, goal, fitness_level) VALUES (?, ?, ?)",
                userId, goal.code(), level.code());
    }

    public void saveFitness(long userId, Goal goal, Level level) {
        jdbc.update("INSERT INTO user_fitness (user_id, goal, fitness_level) VALUES (?, ?, ?) "
                        + "ON DUPLICATE KEY UPDATE goal = VALUES(goal), fitness_level = VALUES(fitness_level)",
                userId, goal.code(), level.code());
    }

    public void updateName(long id, String fullName) {
        jdbc.update("UPDATE users SET full_name = ? WHERE id = ?", fullName, id);
    }

    public void updatePassword(long id, String passwordHash) {
        jdbc.update("UPDATE users SET password_hash = ? WHERE id = ?", passwordHash, id);
    }

    public void updateLastLogin(long id, Instant when) {
        jdbc.update("UPDATE users SET last_login_at = ? WHERE id = ?", ts(when), id);
    }

    /** @return érintett sorok száma (0 = nincs ilyen felhasználó) */
    public int setActive(long id, boolean active) {
        return jdbc.update("UPDATE users SET is_active = ? WHERE id = ? AND is_deleted = 0", active ? 1 : 0, id);
    }

    /** Végleges törlés; a terv, napló, megosztás CASCADE-del törlődik. */
    public int delete(long id) {
        return jdbc.update("DELETE FROM users WHERE id = ?", id);
    }

    /** user id -> elvégzett edzések száma (admin lista) */
    public Map<Long, Integer> workoutCounts() {
        Map<Long, Integer> m = new HashMap<>();
        jdbc.query("SELECT user_id, COUNT(*) AS c FROM workout_logs GROUP BY user_id",
                rs -> {
                    m.put(rs.getLong("user_id"), rs.getInt("c"));
                });
        return m;
    }
}
