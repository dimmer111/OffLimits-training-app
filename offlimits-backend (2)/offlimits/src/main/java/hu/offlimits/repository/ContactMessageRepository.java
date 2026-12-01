package hu.offlimits.repository;

import hu.offlimits.model.ContactMessage;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ContactMessageRepository extends JdbcSupport {

    public ContactMessageRepository(JdbcTemplate jdbc) {
        super(jdbc);
    }

    /** userId = null, ha admin küldte. */
    public void create(Long userId, String name, String email, String subject, String text) {
        jdbc.update("INSERT INTO contact_messages (user_id, name, email, subject, message) VALUES (?, ?, ?, ?, ?)",
                userId, name, email, subject, text);
    }

    public List<ContactMessage> findAll() {
        return jdbc.query("SELECT id, name, email, subject, message, is_read, created_at FROM contact_messages "
                + "ORDER BY created_at DESC, id DESC",
                (rs, i) -> new ContactMessage(rs.getLong("id"), rs.getString("name"), rs.getString("email"),
                        rs.getString("subject"), rs.getString("message"), rs.getInt("is_read") == 1,
                        instant(rs.getTimestamp("created_at"))));
    }

    public void setRead(long id, boolean read) {
        jdbc.update("UPDATE contact_messages SET is_read = ? WHERE id = ?", read ? 1 : 0, id);
    }

    public void delete(long id) {
        jdbc.update("DELETE FROM contact_messages WHERE id = ?", id);
    }
}
