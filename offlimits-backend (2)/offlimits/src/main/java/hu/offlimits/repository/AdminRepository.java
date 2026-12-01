package hu.offlimits.repository;

import hu.offlimits.model.Admin;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AdminRepository extends JdbcSupport {
    private static final String SELECT = "SELECT id, username, email, password_hash, full_name, created_at FROM admins ";

    private static final RowMapper<Admin> MAPPER = (rs, i) -> new Admin(
            rs.getLong("id"), rs.getString("username"), rs.getString("email"), rs.getString("password_hash"),
            rs.getString("full_name"), instant(rs.getTimestamp("created_at")));

    public AdminRepository(JdbcTemplate jdbc) {
        super(jdbc);
    }

    public Optional<Admin> findById(long id) {
        return jdbc.query(SELECT + "WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    public Optional<Admin> findByEmail(String email) {
        return jdbc.query(SELECT + "WHERE email = ?", MAPPER, email).stream().findFirst();
    }

    public List<Admin> findAll() {
        return jdbc.query(SELECT + "ORDER BY id", MAPPER);
    }

    public boolean emailExists(String email) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM admins WHERE email = ?", Integer.class, email);
        return n != null && n > 0;
    }

    public long count() {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM admins", Long.class);
        return n == null ? 0 : n;
    }

    public long create(String username, String email, String passwordHash, String fullName) {
        return insert("INSERT INTO admins (username, email, password_hash, full_name) VALUES (?, ?, ?, ?)",
                username, email, passwordHash, fullName);
    }

    public void updateName(long id, String fullName) {
        jdbc.update("UPDATE admins SET full_name = ? WHERE id = ?", fullName, id);
    }

    public void updatePassword(long id, String passwordHash) {
        jdbc.update("UPDATE admins SET password_hash = ? WHERE id = ?", passwordHash, id);
    }
}
