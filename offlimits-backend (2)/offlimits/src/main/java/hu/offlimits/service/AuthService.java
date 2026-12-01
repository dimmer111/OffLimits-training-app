package hu.offlimits.service;

import hu.offlimits.dto.request.ChangePasswordRequest;
import hu.offlimits.dto.request.LoginRequest;
import hu.offlimits.dto.request.RegisterRequest;
import hu.offlimits.dto.request.UpdateProfileRequest;
import hu.offlimits.dto.response.AuthResponse;
import hu.offlimits.dto.response.UserResponse;
import hu.offlimits.exception.*;
import hu.offlimits.model.*;
import hu.offlimits.repository.AdminRepository;
import hu.offlimits.repository.UserRepository;
import hu.offlimits.security.CurrentUser;
import hu.offlimits.security.TokenService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class AuthService {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final String BAD_LOGIN = "Incorrect email address or password.";

    private final UserRepository users;
    private final AdminRepository admins;
    private final TokenService tokens;
    private final PasswordEncoder encoder;

    public AuthService(UserRepository users, AdminRepository admins, TokenService tokens, PasswordEncoder encoder) {
        this.users = users;
        this.admins = admins;
        this.tokens = tokens;
        this.encoder = encoder;
    }

    @Transactional
    public AuthResponse register(RegisterRequest r) {
        String name = Text.clean(r.name(), 100);
        String email = normalize(r.email());
        String pw = r.password();
        if (name.isEmpty()) throw new BadRequestException("Please enter your name.");
        if (email.length() > 255 || !EMAIL.matcher(email).matches())
            throw new BadRequestException("Please enter a valid email address.");
        if (pw == null || pw.length() < 8) throw new BadRequestException("Password must be at least 8 characters.");
        if (pw.length() > 72) throw new BadRequestException("Password must be at most 72 characters.");
        if (users.emailExists(email) || admins.emailExists(email)) throw new EmailAlreadyExistsException();

        long id;
        try {
            id = users.create(freeUsername(email), email, encoder.encode(pw), name);
        } catch (DuplicateKeyException e) {
            throw new EmailAlreadyExistsException();
        }
        users.createFitness(id, Goal.STRENGTH, Level.BEGINNER);
        return session(Role.USER, id);
    }

    public AuthResponse login(LoginRequest r) {
        String email = normalize(r.email());
        String pw = r.password() == null ? "" : r.password();

        Optional<User> user = users.findByEmail(email);
        if (user.isPresent()) {
            User u = user.get();
            if (!encoder.matches(pw, u.passwordHash())) throw new UnauthorizedException(BAD_LOGIN);
            if (!u.active()) throw new ForbiddenException("This account has been disabled. Email us at info@offlimits.hu");
            users.updateLastLogin(u.id(), Instant.now());
            return session(Role.USER, u.id());
        }

        Optional<Admin> admin = admins.findByEmail(email);
        if (admin.isPresent() && encoder.matches(pw, admin.get().passwordHash())) {
            return session(Role.ADMIN, admin.get().id());
        }
        throw new UnauthorizedException(BAD_LOGIN);
    }

    public UserResponse me(CurrentUser cu) {
        return view(cu.role(), cu.id());
    }

    public UserResponse updateProfile(CurrentUser cu, UpdateProfileRequest r) {
        String name = Text.clean(r.name(), 100);
        if (cu.admin()) {
            if (!name.isEmpty()) admins.updateName(cu.id(), name);
        } else {
            if (!name.isEmpty()) users.updateName(cu.id(), name);
            users.saveFitness(cu.id(), Goal.fromLabel(r.goal()), Level.fromLabel(r.level()));
        }
        return view(cu.role(), cu.id());
    }

    public void changePassword(CurrentUser cu, ChangePasswordRequest r) {
        String currentHash = cu.admin()
                ? admins.findById(cu.id()).map(Admin::passwordHash).orElse(null)
                : users.findById(cu.id()).map(User::passwordHash).orElse(null);
        if (currentHash == null || r.oldPassword() == null || !encoder.matches(r.oldPassword(), currentHash))
            throw new BadRequestException("The current password is incorrect.");
        String n = r.newPassword();
        if (n == null || n.length() < 8) throw new BadRequestException("The new password must be at least 8 characters.");
        if (n.length() > 72) throw new BadRequestException("Password must be at most 72 characters.");
        if (cu.admin()) admins.updatePassword(cu.id(), encoder.encode(n));
        else users.updatePassword(cu.id(), encoder.encode(n));
    }

    // ------------------------------------------------------------------

    private AuthResponse session(Role role, long id) {
        return new AuthResponse(tokens.create(role, id), view(role, id));
    }

    private UserResponse view(Role role, long id) {
        if (role == Role.ADMIN) {
            return admins.findById(id).map(a -> UserResponse.of(a, null))
                    .orElseThrow(() -> new UnauthorizedException("Please log in."));
        }
        return users.findById(id).map(u -> UserResponse.of(u, null))
                .orElseThrow(() -> new UnauthorizedException("Please log in."));
    }

    private static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    /** A users.username kötelező és egyedi; a frontend nem kér ilyet, ezért az e-mailből képezzük. */
    private String freeUsername(String email) {
        String base = email.substring(0, email.indexOf('@')).replaceAll("[^a-z0-9._-]", "");
        if (base.isEmpty()) base = "user";
        if (base.length() > 40) base = base.substring(0, 40);
        String candidate = base;
        int i = 1;
        while (users.usernameExists(candidate)) candidate = base + (i++);
        return candidate;
    }
}
