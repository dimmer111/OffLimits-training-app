package hu.offlimits.security;

import hu.offlimits.exception.ForbiddenException;
import hu.offlimits.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;

/** Segédek a bejelentkezett felhasználó lekéréséhez a kontrollerekben. */
public final class SecurityUtils {
    public static final String ATTR = "currentUser";

    private SecurityUtils() {}

    /** Bárki, aki be van jelentkezve (tag vagy admin). */
    public static CurrentUser require(HttpServletRequest r) {
        Object o = r.getAttribute(ATTR);
        if (o == null) throw new UnauthorizedException("Please log in.");
        return (CurrentUser) o;
    }

    /** Csak rendes tag; az admin fiók nem rendelkezik edzésadatokkal. */
    public static CurrentUser requireMember(HttpServletRequest r) {
        CurrentUser u = require(r);
        if (u.admin()) throw new ForbiddenException("Admin accounts can't use this feature.");
        return u;
    }

    public static CurrentUser requireAdmin(HttpServletRequest r) {
        CurrentUser u = require(r);
        if (!u.admin()) throw new ForbiddenException("Admin access required.");
        return u;
    }
}
