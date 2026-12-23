package dev.helpdesk.sql;

import org.hibernate.resource.jdbc.spi.StatementInspector;

import java.util.ArrayList;
import java.util.List;

/**
 * Records the SQL that the current thread runs between start() and stop().
 * A ThreadLocal keeps requests apart: each request runs on its own thread.
 */
public class QueryLog implements StatementInspector {

    private static final ThreadLocal<List<String>> CURRENT = new ThreadLocal<>();

    @Override
    public String inspect(String sql) {
        List<String> log = CURRENT.get();
        if (log != null) {
            log.add(sql);
        }
        return sql;
    }

    public static void start() {
        CURRENT.set(new ArrayList<>());
    }

    /** Must be called when a request ends, because server threads are reused. */
    public static void stop() {
        CURRENT.remove();
    }

    public static List<String> statements() {
        List<String> log = CURRENT.get();
        return log == null ? List.of() : List.copyOf(log);
    }
}
