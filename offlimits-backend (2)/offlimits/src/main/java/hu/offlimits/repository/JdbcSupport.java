package hu.offlimits.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;

/** Közös segédek a JdbcTemplate-es repository-khoz. */
public abstract class JdbcSupport {
    protected final JdbcTemplate jdbc;

    protected JdbcSupport(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** INSERT, visszaadja az új AUTO_INCREMENT id-t. */
    protected long insert(String sql, Object... args) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
            return ps;
        }, kh);
        Number k = kh.getKey();
        return k == null ? 0 : k.longValue();
    }

    protected static Instant instant(Timestamp t) {
        return t == null ? null : t.toInstant();
    }

    protected static Timestamp ts(Instant i) {
        return Timestamp.from(i);
    }
}
