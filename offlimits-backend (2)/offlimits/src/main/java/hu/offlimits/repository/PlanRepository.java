package hu.offlimits.repository;

import hu.offlimits.model.PlanExercise;
import hu.offlimits.model.WeekDay;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/** A felhasználó heti terve: egy "Weekly plan" (workout_plans) + gyakorlatai napokra bontva (workout_plan_exercises). */
@Repository
public class PlanRepository extends JdbcSupport {
    private static final String SELECT = "SELECT wpe.id, wpe.exercise_id, wpe.day_of_week, wpe.sets, wpe.reps, wpe.weight, "
            + "e.name, e.muscle_group FROM workout_plan_exercises wpe "
            + "JOIN workout_plans p ON p.id = wpe.workout_plan_id "
            + "JOIN exercises e ON e.id = wpe.exercise_id "
            + "WHERE p.user_id = ? AND p.is_deleted = 0 ";

    private static final RowMapper<PlanExercise> MAPPER = (rs, i) -> new PlanExercise(
            rs.getLong("id"), rs.getLong("exercise_id"), rs.getString("name"), rs.getString("muscle_group"),
            WeekDay.fromValue(rs.getInt("day_of_week")), rs.getInt("sets"), rs.getInt("reps"), rs.getDouble("weight"));

    public PlanRepository(JdbcTemplate jdbc) {
        super(jdbc);
    }

    /** A felhasználó egyetlen terve; ha még nincs, létrehozza. */
    public long findOrCreatePlanId(long userId) {
        List<Long> l = jdbc.query("SELECT id FROM workout_plans WHERE user_id = ? AND is_deleted = 0 ORDER BY id LIMIT 1",
                (rs, i) -> rs.getLong(1), userId);
        if (!l.isEmpty()) return l.get(0);
        return insert("INSERT INTO workout_plans (user_id, name) VALUES (?, 'Weekly plan')", userId);
    }

    public List<PlanExercise> findExercises(long userId) {
        return jdbc.query(SELECT + "ORDER BY wpe.day_of_week, wpe.id", MAPPER, userId);
    }

    public List<PlanExercise> findExercises(long userId, WeekDay day) {
        return jdbc.query(SELECT + "AND wpe.day_of_week = ? ORDER BY wpe.id", MAPPER, userId, day.value());
    }

    public void addExercise(long planId, long exerciseId, WeekDay day) {
        jdbc.update("INSERT INTO workout_plan_exercises (workout_plan_id, exercise_id, sets, reps, day_of_week, weight) "
                + "VALUES (?, ?, 3, 10, ?, 0)", planId, exerciseId, day.value());
    }

    /** A null értékű mezők változatlanok maradnak. Csak a saját terv sorát módosítja. */
    public void updateExercise(long userId, long id, Integer sets, Integer reps, Double weight) {
        jdbc.update("UPDATE workout_plan_exercises wpe JOIN workout_plans p ON p.id = wpe.workout_plan_id "
                        + "SET wpe.sets = COALESCE(?, wpe.sets), wpe.reps = COALESCE(?, wpe.reps), "
                        + "wpe.weight = COALESCE(?, wpe.weight) WHERE wpe.id = ? AND p.user_id = ?",
                sets, reps, weight, id, userId);
    }

    public void deleteExercise(long userId, long id) {
        jdbc.update("DELETE wpe FROM workout_plan_exercises wpe JOIN workout_plans p ON p.id = wpe.workout_plan_id "
                + "WHERE wpe.id = ? AND p.user_id = ?", id, userId);
    }
}
