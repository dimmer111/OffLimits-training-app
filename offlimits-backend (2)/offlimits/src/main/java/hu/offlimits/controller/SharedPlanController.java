package hu.offlimits.controller;

import hu.offlimits.dto.request.CommentRequest;
import hu.offlimits.dto.request.PublishPlanRequest;
import hu.offlimits.dto.request.RatingRequest;
import hu.offlimits.dto.response.SharedPlanResponse;
import hu.offlimits.security.SecurityUtils;
import hu.offlimits.service.SharedPlanService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shared")
public class SharedPlanController {
    private final SharedPlanService service;

    public SharedPlanController(SharedPlanService service) {
        this.service = service;
    }

    @GetMapping
    public List<SharedPlanResponse> list(HttpServletRequest req) {
        SecurityUtils.require(req);
        return service.list();
    }

    @PostMapping
    public List<SharedPlanResponse> publish(HttpServletRequest req, @RequestBody PublishPlanRequest r) {
        return service.publish(SecurityUtils.requireMember(req), r);
    }

    @PutMapping("/{id}/rating")
    public List<SharedPlanResponse> rate(HttpServletRequest req, @PathVariable long id, @RequestBody RatingRequest r) {
        return service.rate(SecurityUtils.requireMember(req), id, r.rating());
    }

    @PostMapping("/{id}/comments")
    public List<SharedPlanResponse> comment(HttpServletRequest req, @PathVariable long id, @RequestBody CommentRequest r) {
        return service.comment(SecurityUtils.requireMember(req), id, r.text());
    }

    @DeleteMapping("/{id}/comments/{commentId}")
    public List<SharedPlanResponse> deleteComment(HttpServletRequest req, @PathVariable long id, @PathVariable long commentId) {
        return service.deleteComment(SecurityUtils.require(req), id, commentId);
    }

    @DeleteMapping("/{id}")
    public List<SharedPlanResponse> delete(HttpServletRequest req, @PathVariable long id) {
        return service.delete(SecurityUtils.require(req), id);
    }
}
