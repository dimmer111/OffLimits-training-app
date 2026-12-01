package hu.offlimits.service;

import hu.offlimits.dto.request.AddPlanExerciseRequest;
import hu.offlimits.dto.request.FinishWorkoutRequest;
import hu.offlimits.dto.request.UpdatePlanExerciseRequest;
import hu.offlimits.dto.response.*;
import hu.offlimits.exception.BadRequestException;
import hu.offlimits.exception.ResourceNotFoundException;
import hu.offlimits.model.*;
import hu.offlimits.repository.ExerciseRepository;
import hu.offlimits.repository.PlanRepository;
import hu.offlimits.repository.WorkoutLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

/**
 * Heti terv + edzésnapló + személyi rekordok. Minden módosítás a teljes állapotot (snapshot) adja vissza,
 * így a frontend egyszerűen cserélheti a cache-ét.
 */
@Service
public class WorkoutService {
    private final PlanRepository plans;
    private final WorkoutLogRepository logs;
    private final ExerciseRepository exercises;

    public WorkoutService(PlanRepository plans, WorkoutLogRepository logs, ExerciseRepository exercises) {
        this.plans = plans;
        this.logs = logs;
        this.exercises = exercises;
    }

    // ------------------------------------------------------------------ olvasás

    public WorkoutDataResponse snapshot(long userId) {
        Map<String, List<PlanExerciseResponse>> plan = new LinkedHashMap<>();
        for (PlanExercise p : plans.findExercises(userId)) {
            plan.computeIfAbsent(p.day().label(), k -> new ArrayList<>()).add(new PlanExerciseResponse(
                    String.valueOf(p.id()), p.name(), Category.fromGroup(p.muscleGroup()).label(),
                    p.sets(), p.reps(), p.weight()));
        }
        return new WorkoutDataResponse(plan, buildLog(userId), logs.findRecords(userId));
    }

    private List<WorkoutLogResponse> buildLog(long userId) {
        Map<Long, List<LoggedExercise>> byLog = new HashMap<>();
        for (LoggedExercise e : logs.findLoggedExercises(userId)) {
            byLog.computeIfAbsent(e.logId(), k -> new ArrayList<>()).add(e);
        }

        List<WorkoutLogResponse> out = new ArrayList<>();
        for (WorkoutLog l : logs.findLogs(userId)) {
            List<LoggedExercise> ex = byLog.getOrDefault(l.id(), List.of());
            WeekDay day = l.day() != null ? l.day() : (l.when() != null ? WeekDay.of(l.when()) : WeekDay.MONDAY);

            Set<String> cats = new LinkedHashSet<>();
            List<LoggedExerciseResponse> exList = new ArrayList<>();
            double volume = 0;
            for (LoggedExercise e : ex) {
                cats.add(Category.fromGroup(e.muscleGroup()).label());
                volume += (double) e.sets() * e.reps() * e.weight();
                exList.add(new LoggedExerciseResponse(e.name(), e.sets(), e.reps(), e.weight()));
            }
            String name = day.label() + " – " + (cats.isEmpty() ? "Workout" : String.join(" + ", cats));
            int minutes = l.durationSeconds() == null ? 0 : (int) Math.round(l.durationSeconds() / 60.0);
            out.add(new WorkoutLogResponse(String.valueOf(l.id()), l.when() == null ? null : l.when().toString(),
                    day.label(), name, ex.size(), volume, minutes, exList));
        }
        return out;
    }

    // ------------------------------------------------------------------ heti terv

    @Transactional
    public WorkoutDataResponse addExercise(long userId, AddPlanExerciseRequest r) {
        WeekDay day = requireDay(r.day());

        long exerciseId;
        if (r.id() != null) {
            if (!exercises.existsVisible(r.id(), userId)) throw new ResourceNotFoundException("Exercise not found.");
            exerciseId = r.id();
        } else {
            String name = Text.clean(r.name(), 100);
            if (name.isEmpty()) throw new BadRequestException("Please enter an exercise name.");
            exerciseId = exercises.findIdByName(name)
                    .orElseGet(() -> exercises.createCustom(name, Category.fromLabel(r.cat()), userId));
        }
        plans.addExercise(plans.findOrCreatePlanId(userId), exerciseId, day);
        return snapshot(userId);
    }

    public WorkoutDataResponse updateExercise(long userId, long id, UpdatePlanExerciseRequest r) {
        plans.updateExercise(userId, id, clampInt(r.sets(), 999), clampInt(r.reps(), 999), clampWeight(r.kg()));
        return snapshot(userId);
    }

    public WorkoutDataResponse deleteExercise(long userId, long id) {
        plans.deleteExercise(userId, id);
        return snapshot(userId);
    }

    private static Integer clampInt(Double v, int max) {
        if (v == null || v.isNaN()) return null;
        return (int) Math.max(0, Math.min(max, Math.round(v)));
    }

    private static Double clampWeight(Double v) {
        if (v == null || v.isNaN()) return null;
        return Math.round(Math.max(0, Math.min(9999, v)) * 100) / 100.0;
    }

    // ------------------------------------------------------------------ napló

    @Transactional
    public WorkoutDataResponse finish(long userId, FinishWorkoutRequest r) {
        WeekDay day = requireDay(r.day());
        Double minutes = r.minutes();
        if (minutes == null || minutes < 1 || minutes > 1440)
            throw new BadRequestException("Enter the workout duration in minutes.");
        int min = (int) Math.round(minutes);

        List<PlanExercise> planned = plans.findExercises(userId, day);
        if (planned.isEmpty()) throw new BadRequestException("This day has no exercises yet.");

        Instant now = Instant.now();
        long logId = logs.createLog(userId, plans.findOrCreatePlanId(userId), day,
                now.minusSeconds(min * 60L), now, min * 60);
        for (PlanExercise p : planned) {
            logs.addExercise(logId, p.exerciseId(), p.sets(), p.reps(), p.weight());
        }
        return snapshot(userId);
    }

    public WorkoutDataResponse deleteLog(long userId, long id) {
        logs.delete(userId, id);
        return snapshot(userId);
    }

    /** "Load sample data" gomb: 4 minta edzés a könyvtár gyakorlataival. */
    @Transactional
    public WorkoutDataResponse demo(long userId) {
        if (logs.countByUser(userId) > 0)
            throw new BadRequestException("Sample data can only be loaded into an empty log.");

        // {ennyi napja, perc, [gyakorlat, sorozat, ismétlés, kg]...}
        Object[][] demo = {
                {0, 55, new Object[]{"Fekve nyomás rúddal", 4, 8, 80.0}, new Object[]{"Tricepsz letolás csigán", 3, 12, 35.0}},
                {1, 61, new Object[]{"Guggolás rúddal", 4, 8, 100.0}, new Object[]{"Lábtoló gép", 3, 12, 180.0}},
                {2, 48, new Object[]{"Felhúzás", 3, 5, 140.0}, new Object[]{"Rúdevezés előrehajolva", 3, 10, 60.0}},
                {4, 40, new Object[]{"Vállnyomás kézisúlyzóval", 3, 10, 24.0}, new Object[]{"Plank", 3, 1, 0.0}},
        };
        long planId = plans.findOrCreatePlanId(userId);
        for (Object[] d : demo) {
            int ago = (Integer) d[0], min = (Integer) d[1];
            Instant finished = Instant.now().minusSeconds(ago * 86400L);
            long logId = logs.createLog(userId, planId, WeekDay.of(finished),
                    finished.minusSeconds(min * 60L), finished, min * 60);
            for (int i = 2; i < d.length; i++) {
                Object[] e = (Object[]) d[i];
                Optional<Long> id = exercises.findIdByName((String) e[0]);
                if (id.isEmpty()) continue;
                logs.addExercise(logId, id.get(), (Integer) e[1], (Integer) e[2], (Double) e[3]);
            }
        }
        return snapshot(userId);
    }

    private static WeekDay requireDay(String label) {
        WeekDay d = WeekDay.fromLabel(label);
        if (d == null) throw new BadRequestException("Unknown day.");
        return d;
    }
}
