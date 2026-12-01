package hu.offlimits.config;

import hu.offlimits.model.Goal;
import hu.offlimits.model.Level;
import hu.offlimits.repository.AdminRepository;
import hu.offlimits.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Első indításkor létrehozza az admin fiókot (és egy demo felhasználót), ha a táblák üresek. */
@Component
public class DataSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final AdminRepository admins;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final boolean enabled;

    public DataSeeder(AdminRepository admins, UserRepository users, PasswordEncoder encoder,
                      @Value("${app.seed:true}") boolean enabled) {
        this.admins = admins;
        this.users = users;
        this.encoder = encoder;
        this.enabled = enabled;
    }

    @Override
    public void run(String... args) {
        if (!enabled) return;

        if (admins.count() == 0) {
            admins.create("admin", "admin@offlimits.hu", encoder.encode("Admin123!"), "Admin");
            log.info("Admin created: admin@offlimits.hu / Admin123!  (change the password!)");
        }
        if (users.count() == 0) {
            long id = users.create("csanad", "csanad@example.com", encoder.encode("Csanad123!"), "Csanád Tóth");
            users.createFitness(id, Goal.STRENGTH, Level.ADVANCED);
            log.info("Demo user created: csanad@example.com / Csanad123!");
        }
    }
}
