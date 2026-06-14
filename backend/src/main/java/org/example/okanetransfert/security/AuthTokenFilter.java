package org.example.okanetransfert.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
public class AuthTokenFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        /*
         * Extract the access token from the Authorization header.
         * Expected format:
         * Authorization: Bearer <accessToken>
         */
        String jwt = parseJwt(request);

        /*
         * If there is no JWT, we simply continue the filter chain.
         * Public endpoints will work normally.
         * Protected endpoints will be rejected later by Spring Security.
         */
        if (jwt == null) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            /*
             * Validate the JWT:
             * - signature must be valid
             * - token must not be expired
             */
            if (jwtUtil.validateJwtToken(jwt)) {
                String email = jwtUtil.getEmailFromToken(jwt);

                /*
                 * Load user details from the database.
                 * This also allows Spring Security to check account status
                 * such as enabled/disabled if your UserDetails supports it.
                 */
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                /*
                 * Store authentication in the SecurityContext.
                 * After this, controllers can access the authenticated user.
                 */
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } else {
                /*
                 * If the token is invalid or expired, clear the context.
                 * Spring Security will return 401 for protected endpoints.
                 */
                SecurityContextHolder.clearContext();
            }

        } catch (Exception exception) {
            /*
             * Any JWT parsing/authentication issue should not crash the backend.
             * We clear the security context and let Spring Security handle the response.
             */
            SecurityContextHolder.clearContext();
            System.out.println("Cannot set user authentication: " + exception.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");

        if (headerAuth != null && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7);
        }

        return null;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String servletPath = request.getServletPath();
        String requestUri = request.getRequestURI();

        /*
         * Auth endpoints must not be filtered by the JWT filter.
         * Examples:
         * /api/auth/login
         * /api/auth/register
         * /api/auth/verify-email
         * /api/auth/refresh
         * /api/auth/logout
         *
         * The requestUri check is useful when the app is deployed as a WAR
         * with a context path such as /Okane_Transfert_war.
         */
        return servletPath.startsWith("/api/auth/")
                || requestUri.contains("/api/auth/")
                || servletPath.equals("/")
                || servletPath.equals("/favicon.ico")
                || servletPath.startsWith("/swagger")
                || servletPath.startsWith("/swagger-ui")
                || servletPath.startsWith("/v3/api-docs")
                || servletPath.startsWith("/webjars")
                || servletPath.startsWith("/swagger-resources")
                || servletPath.startsWith("/configuration")
                || servletPath.startsWith("/WEB-INF/jsp");
    }
}