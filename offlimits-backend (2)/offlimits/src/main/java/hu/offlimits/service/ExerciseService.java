package hu.offlimits.service;

import hu.offlimits.dto.response.ExerciseResponse;
import hu.offlimits.model.Category;
import hu.offlimits.repository.ExerciseRepository;
import hu.offlimits.security.CurrentUser;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExerciseService {
    private final ExerciseRepository exercises;

    public ExerciseService(ExerciseRepository exercises) {
        this.exercises = exercises;
    }

    public List<ExerciseResponse> list(CurrentUser cu) {
        long userId = cu.admin() ? -1 : cu.id();
        return exercises.findVisibleTo(userId).stream()
                .map(e -> new ExerciseResponse(e.id(), e.name(), Category.fromGroup(e.muscleGroup()).label(),
                        e.muscleGroup(), e.description() == null ? "" : e.description(), e.difficulty().code()))
                .toList();
    }
}
