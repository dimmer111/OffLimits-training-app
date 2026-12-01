package hu.offlimits.controller;

import hu.offlimits.dto.request.SetActiveRequest;
import hu.offlimits.dto.request.SetReadRequest;
import hu.offlimits.dto.response.ContactMessageResponse;
import hu.offlimits.dto.response.OkResponse;
import hu.offlimits.dto.response.UserResponse;
import hu.offlimits.security.SecurityUtils;
import hu.offlimits.service.ContactService;
import hu.offlimits.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Admin panel: felhasználók kezelése + beérkező üzenetek. */
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UserService users;
    private final ContactService contact;

    public AdminController(UserService users, ContactService contact) {
        this.users = users;
        this.contact = contact;
    }

    @GetMapping("/users")
    public List<UserResponse> users(HttpServletRequest req) {
        SecurityUtils.requireAdmin(req);
        return users.listAll();
    }

    @PutMapping("/users/{id}/active")
    public OkResponse setActive(HttpServletRequest req, @PathVariable long id, @RequestBody SetActiveRequest r) {
        SecurityUtils.requireAdmin(req);
        users.setActive(id, r.active());
        return OkResponse.yes();
    }

    @DeleteMapping("/users/{id}")
    public OkResponse deleteUser(HttpServletRequest req, @PathVariable long id) {
        SecurityUtils.requireAdmin(req);
        users.delete(id);
        return OkResponse.yes();
    }

    @GetMapping("/messages")
    public List<ContactMessageResponse> messages(HttpServletRequest req) {
        SecurityUtils.requireAdmin(req);
        return contact.list();
    }

    @PutMapping("/messages/{id}/read")
    public OkResponse setRead(HttpServletRequest req, @PathVariable long id, @RequestBody SetReadRequest r) {
        SecurityUtils.requireAdmin(req);
        contact.setRead(id, r.read());
        return OkResponse.yes();
    }

    @DeleteMapping("/messages/{id}")
    public OkResponse deleteMessage(HttpServletRequest req, @PathVariable long id) {
        SecurityUtils.requireAdmin(req);
        contact.delete(id);
        return OkResponse.yes();
    }
}
