package hu.offlimits.controller;

import hu.offlimits.dto.request.ContactRequest;
import hu.offlimits.dto.response.OkResponse;
import hu.offlimits.security.SecurityUtils;
import hu.offlimits.service.ContactService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Kapcsolat űrlap. */
@RestController
@RequestMapping("/api/messages")
public class ContactController {
    private final ContactService service;

    public ContactController(ContactService service) {
        this.service = service;
    }

    @PostMapping
    public OkResponse send(HttpServletRequest req, @RequestBody ContactRequest r) {
        service.send(SecurityUtils.require(req), r);
        return OkResponse.yes();
    }
}
