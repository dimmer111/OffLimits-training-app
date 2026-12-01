package hu.offlimits.repository;

import hu.offlimits.model.SharedComment;
import hu.offlimits.model.SharedExercise;
import hu.offlimits.model.SharedPlan;
import hu.offlimits.model.SharedRating;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class SharedPlanRepository extends JdbcSupport {

    public SharedPlanRepository(JdbcTemplate jdbc) {
        super(jdbc);
    }

    public List<SharedPlan> findAll() {
        return jdbc.query("SELECT sp.id, sp.user_id, sp.title, sp.description, sp.created_at, u.full_name, u.username "
                + "FROM shared_plans sp JOIN users u ON u.id = sp.user_id ORDER BY sp.created_at DESC, sp.id DESC",
                (rs, i) -> {
                    String name = rs.getString("full_name");
                    if (name == null || name.isBlank()) name = rs.getString("username");
                    return new SharedPlan(rs.getLong("id"), rs.getLong("user_id"), name, rs.getString("title"),
                            rs.getString("description"), instant(rs.getTimestamp("created_at")));
                });
    }

    public List<SharedExercise> findAllExercises() {
        return jdbc.query("SELECT shared_plan_id, name, muscle, sets, reps, weight FROM shared_plan_exercises ORDER BY id",
                (rs, i) -> new SharedExercise(rs.getLong("shared_plan_id"), rs.getString("name"), rs.getString("muscle"),
                        rs.getInt("sets"), rs.getInt("reps"), rs.getDouble("weight")));
    }

    public List<SharedRating> findAllRatings() {
        return jdbc.query("SELECT shared_plan_id, user_id, rating FROM shared_plan_ratings",
                (rs, i) -> new SharedRating(rs.getLong("shared_plan_id"), rs.getLong("user_id"), rs.getInt("rating")));
    }

    public List<SharedComment> findAllComments() {
        return jdbc.query("SELECT c.id, c.shared_plan_id, c.user_id, c.comment, c.created_at, u.full_name, u.username "
                + "FROM shared_plan_comments c JOIN users u ON u.id = c.user_id ORDER BY c.id", (rs, i) -> {
            String name = rs.getString("full_name");
            if (name == null || name.isBlank()) name = rs.getString("username");
            return new SharedComment(rs.getLong("id"), rs.getLong("shared_plan_id"), rs.getLong("user_id"), name,
                    rs.getString("comment"), instant(rs.getTimestamp("created_at")));
        });
    }

    public long create(long userId, String title, String description) {
        return insert("INSERT INTO shared_plans (user_id, title, description) VALUES (?, ?, ?)", userId, title, description);
    }

    public void addExercise(long planId, String name, String muscle, int sets, int reps, double weight) {
        jdbc.update("INSERT INTO shared_plan_exercises (shared_plan_id, name, muscle, sets, reps, weight) VALUES (?, ?, ?, ?, ?, ?)",
                planId, name, muscle, sets, reps, weight);
    }

    /** A terv készítőjének azonosítója, ha a terv létezik. */
    public Optional<Long> findOwnerId(long planId) {
        return jdbc.query("SELECT user_id FROM shared_plans WHERE id = ?", (rs, i) -> rs.getLong(1), planId)
                .stream().findFirst();
    }

    public void saveRating(long planId, long userId, int rating) {
        jdbc.update("INSERT INTO shared_plan_ratings (shared_plan_id, user_id, rating) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE rating = VALUES(rating)", planId, userId, rating);
    }

    public void addComment(long planId, long userId, String text) {
        jdbc.update("INSERT INTO shared_plan_comments (shared_plan_id, user_id, comment) VALUES (?, ?, ?)", planId, userId, text);
    }

    /** ownerOnly = null: bárkié törölhető (admin); különben csak az adott felhasználó kommentje. */
    public void deleteComment(long planId, long commentId, Long ownerOnly) {
        if (ownerOnly == null) {
            jdbc.update("DELETE FROM shared_plan_comments WHERE id = ? AND shared_plan_id = ?", commentId, planId);
        } else {
            jdbc.update("DELETE FROM shared_plan_comments WHERE id = ? AND shared_plan_id = ? AND user_id = ?",
                    commentId, planId, ownerOnly);
        }
    }

    /** ownerOnly = null: bármelyik terv törölhető (admin); különben csak az adott felhasználóé. */
    public void delete(long planId, Long ownerOnly) {
        if (ownerOnly == null) {
            jdbc.update("DELETE FROM shared_plans WHERE id = ?", planId);
        } else {
            jdbc.update("DELETE FROM shared_plans WHERE id = ? AND user_id = ?", planId, ownerOnly);
        }
    }
}
