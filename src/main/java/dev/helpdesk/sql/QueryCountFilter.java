package dev.helpdesk.sql;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/** Counts the queries of every request and warns when one request runs too many. */
@Component
public class QueryCountFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(QueryCountFilter.class);
    private static final int TOO_MANY = 10;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        QueryLog.start();
        try {
            chain.doFilter(request, response);
        } finally {
            int queries = QueryLog.statements().size();
            if (queries > TOO_MANY) {
                log.warn("Possible N+1: {} {} ran {} queries", request.getMethod(), request.getRequestURI(), queries);
            }
            QueryLog.stop();
        }
    }
}
