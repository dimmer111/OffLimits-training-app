package hu.offlimits.dto.response;

import java.util.List;
import java.util.Map;

public record SharedPlanResponse(String id, String authorId, String author, String title, String desc, String created,
                                 List<String> muscles, List<SharedExerciseResponse> ex,
                                 Map<String, Integer> ratings, List<CommentResponse> comments) {}
