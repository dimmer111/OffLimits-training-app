package hu.offlimits.security;

import hu.offlimits.model.Role;
import hu.offlimits.repository.AdminRepository;
import hu.offlimits.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** Ha van érvényes Bearer token, beállítja a request-re a CurrentUser-t. A védelmet a SecurityUtils.require* végzi. */
@Component
public class AuthInterceptor implements HandlerInterceptor {
    private final TokenService tokens;
    private final UserRepository users;
    private final AdminRepository admins;

    public AuthInterceptor(TokenService tokens, UserRepository users, AdminRepository admins) {
        this.tokens = tokens;
        this.users = users;
        this.admins = admins;
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
        String h = req.getHeader("Authorization");
        if (h == null || !h.startsWith("Bearer ")) return true;
        TokenService.Claims c = tokens.parse(h.substring(7).trim());
        if (c == null) return true;

        if (c.role() == Role.ADMIN) {
            admins.findById(c.id()).ifPresent(a ->
                    req.setAttribute(SecurityUtils.ATTR, new CurrentUser(Role.ADMIN, a.id(), a.email(), a.displayName())));
        } else {
            // letiltott / törölt fiók azonnal kiesik, még érvényes tokennel is
            users.findById(c.id()).filter(u -> u.active()).ifPresent(u ->
                    req.setAttribute(SecurityUtils.ATTR, new CurrentUser(Role.USER, u.id(), u.email(), u.displayName())));
        }
        return true;
    }
}
