package hu.offlimits.controller;

import hu.offlimits.dto.request.AddPlanExerciseRequest;
import hu.offlimits.dto.request.FinishWorkoutRequest;
import hu.offlimits.dto.request.UpdatePlanExerciseRequest;
import hu.offlimits.dto.response.WorkoutDataResponse;
import hu.offlimits.security.CurrentUser;
import hu.offlimits.security.SecurityUtils;
import hu.offlimits.service.WorkoutService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;

@RestController
@RequestMapping("/api")
public class WorkoutController {
    private final WorkoutService service;

    public WorkoutController(WorkoutService service) {
        this.service = service;
    }

    /** A teljes állapot: heti terv + napló + rekordok. Adminnak üres. */
    @GetMapping("/data")
    public WorkoutDataResponse data(HttpServletRequest req) {
        CurrentUser u = SecurityUtils.require(req);
        if (u.admin()) return new WorkoutDataResponse(new LinkedHashMap<>(), List.of(), new LinkedHashMap<>());
        return service.snapshot(u.id());
    }

    @PostMapping("/plan/exercises")
    public WorkoutDataResponse add(HttpServletRequest req, @RequestBody AddPlanExerciseRequest r) {
        return service.addExercise(SecurityUtils.requireMember(req).id(), r);
    }

    @PutMapping("/plan/exercises/{id}")
    public WorkoutDataResponse update(HttpServletRequest req, @PathVariable long id, @RequestBody UpdatePlanExerciseRequest r) {
        return service.updateExercise(SecurityUtils.requireMember(req).id(), id, r);
    }

    @DeleteMapping("/plan/exercises/{id}")
    public WorkoutDataResponse delete(HttpServletRequest req, @PathVariable long id) {
        return service.deleteExercise(SecurityUtils.requireMember(req).id(), id);
    }

    @PostMapping("/workouts/finish")
    public WorkoutDataResponse finish(HttpServletRequest req, @RequestBody FinishWorkoutRequest r) {
        return service.finish(SecurityUtils.requireMember(req).id(), r);
    }

    @DeleteMapping("/workouts/{id}")
    public WorkoutDataResponse deleteLog(HttpServletRequest req, @PathVariable long id) {
        return service.deleteLog(SecurityUtils.requireMember(req).id(), id);
    }

    @PostMapping("/workouts/demo")
    public WorkoutDataResponse demo(HttpServletRequest req) {
        return service.demo(SecurityUtils.requireMember(req).id());
    }
}
