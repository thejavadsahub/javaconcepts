package demos.security;

//Author @dsa.java.hub
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Our own filter. SecurityConfig puts it right before AuthorizationFilter, so by the time a request reaches
 * it, the filters before it have already worked out who is calling (a user, or the anonymous user).
 */
public class AuditFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest http = (HttpServletRequest) request;
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String caller = authentication == null ? "nobody yet" : authentication.getName();
        System.out.println("   [AuditFilter] " + http.getMethod() + " " + http.getRequestURI() + " - caller so far: " + caller);
        chain.doFilter(request, response);
    }
}
