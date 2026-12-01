package hu.offlimits.repository;

import hu.offlimits.model.LoggedExercise;
import hu.offlimits.model.WeekDay;
import hu.offlimits.model.WorkoutLog;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class WorkoutLogRepository extends JdbcSupport {

    public WorkoutLogRepository(JdbcTemplate jdbc) {
        super(jdbc);
    }

    public List<WorkoutLog> findLogs(long userId) {
        return jdbc.query("SELECT id, day_of_week, started_at, finished_at, duration FROM workout_logs "
                + "WHERE user_id = ? ORDER BY COALESCE(finished_at, started_at) DESC, id DESC", (rs, i) -> {
            Instant when = instant(rs.getTimestamp("finished_at"));
            if (when == null) when = instant(rs.getTimestamp("started_at"));
            Integer dur = rs.getObject("duration") == null ? null : rs.getInt("duration");
            return new WorkoutLog(rs.getLong("id"), WeekDay.fromValue(rs.getInt("day_of_week")), when, dur);
        }, userId);
    }

    public List<LoggedExercise> findLoggedExercises(long userId) {
        return jdbc.query("SELECT el.workout_log_id, el.sets, el.reps, el.weight, e.name, e.muscle_group "
                + "FROM exercise_logs el JOIN workout_logs w ON w.id = el.workout_log_id "
                + "JOIN exercises e ON e.id = el.exercise_id WHERE w.user_id = ? ORDER BY el.id",
                (rs, i) -> new LoggedExercise(rs.getLong("workout_log_id"), rs.getString("name"),
                        rs.getString("muscle_group"), rs.getInt("sets"), rs.getInt("reps"), rs.getDouble("weight")), userId);
    }

    /** gyakorlat neve -> legnehezebb súly (kg), csökkenő sorrendben */
    public Map<String, Double> findRecords(long userId) {
        Map<String, Double> pr = new LinkedHashMap<>();
        jdbc.query("SELECT e.name, MAX(el.weight) AS mx FROM exercise_logs el "
                + "JOIN workout_logs w ON w.id = el.workout_log_id JOIN exercises e ON e.id = el.exercise_id "
                + "WHERE w.user_id = ? AND el.weight > 0 GROUP BY e.id, e.name ORDER BY mx DESC", rs -> {
            pr.put(rs.getString("name"), rs.getDouble("mx"));
        }, userId);
        return pr;
    }

    public int countByUser(long userId) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM workout_logs WHERE user_id = ?", Integer.class, userId);
        return n == null ? 0 : n;
    }

    public long createLog(long userId, long planId, WeekDay day, Instant started, Instant finished, int durationSeconds) {
        return insert("INSERT INTO workout_logs (user_id, workout_plan_id, day_of_week, started_at, finished_at, duration) "
                + "VALUES (?, ?, ?, ?, ?, ?)", userId, planId, day.value(), ts(started), ts(finished), durationSeconds);
    }

    public void addExercise(long logId, long exerciseId, int sets, int reps, double weight) {
        jdbc.update("INSERT INTO exercise_logs (workout_log_id, exercise_id, sets, reps, weight) VALUES (?, ?, ?, ?, ?)",
                logId, exerciseId, sets, reps, weight);
    }

    /** Az exercise_logs sorok CASCADE-del törlődnek. */
    public void delete(long userId, long id) {
        jdbc.update("DELETE FROM workout_logs WHERE id = ? AND user_id = ?", id, userId);
    }
}
