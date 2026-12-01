package hu.offlimits.controller;

import hu.offlimits.dto.response.ExerciseResponse;
import hu.offlimits.security.SecurityUtils;
import hu.offlimits.service.ExerciseService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/exercises")
public class ExerciseController {
    private final ExerciseService service;

    public ExerciseController(ExerciseService service) {
        this.service = service;
    }

    @GetMapping
    public List<ExerciseResponse> list(HttpServletRequest req) {
        return service.list(SecurityUtils.require(req));
    }
}
