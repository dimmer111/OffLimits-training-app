package hu.offlimits.dto.response;

import java.util.List;
import java.util.Map;

/** A teljes edzésállapot: heti terv (napnév -> gyakorlatok), napló és személyi rekordok (gyakorlat -> kg). */
public record WorkoutDataResponse(Map<String, List<PlanExerciseResponse>> plan, List<WorkoutLogResponse> log,
                                  Map<String, Double> pr) {}
