package hu.offlimits.dto.request;

/** id = könyvtári gyakorlat azonosítója; ha nincs, a name+cat alapján egyéni gyakorlat jön létre. */
public record AddPlanExerciseRequest(String day, Long id, String name, String cat) {}
