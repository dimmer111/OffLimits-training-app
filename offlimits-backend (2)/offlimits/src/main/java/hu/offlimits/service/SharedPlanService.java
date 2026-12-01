package hu.offlimits.service;

import hu.offlimits.dto.request.PublishPlanRequest;
import hu.offlimits.dto.response.CommentResponse;
import hu.offlimits.dto.response.SharedExerciseResponse;
import hu.offlimits.dto.response.SharedPlanResponse;
import hu.offlimits.exception.BadRequestException;
import hu.offlimits.exception.ResourceNotFoundException;
import hu.offlimits.model.*;
import hu.offlimits.repository.PlanRepository;
import hu.offlimits.repository.SharedPlanRepository;
import hu.offlimits.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/** Közösség oldal: megosztott tervek, 1-10 értékelés, kommentek. Minden módosítás a teljes listát adja vissza. */
@Service
public class SharedPlanService {
    private final SharedPlanRepository shared;
    private final PlanRepository plans;

    public SharedPlanService(SharedPlanRepository shared, PlanRepository plans) {
        this.shared = shared;
        this.plans = plans;
    }

    public List<SharedPlanResponse> list() {
        Map<Long, List<SharedExerciseResponse>> exs = new HashMap<>();
        for (SharedExercise e : shared.findAllExercises()) {
            exs.computeIfAbsent(e.planId(), k -> new ArrayList<>())
                    .add(new SharedExerciseResponse(e.name(), e.muscle(), e.sets(), e.reps(), e.weight()));
        }
        Map<Long, Map<String, Integer>> ratings = new HashMap<>();
        for (SharedRating r : shared.findAllRatings()) {
            ratings.computeIfAbsent(r.planId(), k -> new LinkedHashMap<>()).put(String.valueOf(r.userId()), r.rating());
        }
        Map<Long, List<CommentResponse>> comments = new HashMap<>();
        for (SharedComment c : shared.findAllComments()) {
            comments.computeIfAbsent(c.planId(), k -> new ArrayList<>()).add(new CommentResponse(
                    String.valueOf(c.id()), String.valueOf(c.userId()), c.userName(), c.text(),
                    c.createdAt() == null ? null : c.createdAt().toString()));
        }

        List<SharedPlanResponse> out = new ArrayList<>();
        for (SharedPlan p : shared.findAll()) {
            List<SharedExerciseResponse> ex = exs.getOrDefault(p.id(), List.of());
            Set<String> muscles = new LinkedHashSet<>();
            for (SharedExerciseResponse e : ex) muscles.add(e.cat());
            out.add(new SharedPlanResponse(String.valueOf(p.id()), String.valueOf(p.authorId()), p.authorName(),
                    p.title(), p.description(), p.createdAt() == null ? null : p.createdAt().toString(),
                    new ArrayList<>(muscles), ex, ratings.getOrDefault(p.id(), Map.of()),
                    comments.getOrDefault(p.id(), List.of())));
        }
        return out;
    }

    @Transactional
    public List<SharedPlanResponse> publish(CurrentUser cu, PublishPlanRequest r) {
        WeekDay day = WeekDay.fromLabel(r.day());
        if (day == null) throw new BadRequestException("Unknown day.");
        String title = Text.clean(r.title(), 60);
        if (title.isEmpty()) throw new BadRequestException("Please give your plan a title.");
        String desc = Text.clean(r.desc(), 200);

        List<PlanExercise> ex = plans.findExercises(cu.id(), day);
        if (ex.isEmpty()) throw new BadRequestException("This day has no exercises yet.");

        long id = shared.create(cu.id(), title, desc);
        for (PlanExercise e : ex) {
            shared.addExercise(id, e.name(), Category.fromGroup(e.muscleGroup()).label(), e.sets(), e.reps(), e.weight());
        }
        return list();
    }

    public List<SharedPlanResponse> rate(CurrentUser cu, long planId, Integer rating) {
        long owner = shared.findOwnerId(planId).orElseThrow(() -> new ResourceNotFoundException("Plan not found."));
        if (owner == cu.id()) throw new BadRequestException("You can't rate your own plan.");
        if (rating == null || rating < 1 || rating > 10) throw new BadRequestException("Rating must be between 1 and 10.");
        shared.saveRating(planId, cu.id(), rating);
        return list();
    }

    public List<SharedPlanResponse> comment(CurrentUser cu, long planId, String rawText) {
        String text = Text.clean(rawText, 300);
        if (text.isEmpty()) return list();
        if (shared.findOwnerId(planId).isEmpty()) throw new ResourceNotFoundException("Plan not found.");
        shared.addComment(planId, cu.id(), text);
        return list();
    }

    /** Admin bármely kommentet törölheti, a tag csak a sajátját. */
    public List<SharedPlanResponse> deleteComment(CurrentUser cu, long planId, long commentId) {
        shared.deleteComment(planId, commentId, cu.admin() ? null : cu.id());
        return list();
    }

    /** Admin bármely tervet törölheti, a tag csak a sajátját. */
    public List<SharedPlanResponse> delete(CurrentUser cu, long planId) {
        shared.delete(planId, cu.admin() ? null : cu.id());
        return list();
    }
}
