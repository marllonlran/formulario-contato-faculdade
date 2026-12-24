package br.com.horizonte.contact.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class SecurityConfig {

    private static final String LOGIN_PAGE = "/admin/login";
    private static final int MIN_PASSWORD_LENGTH = 12;

    // Loads only files from this site and Google Fonts; blocks injected scripts
    private static final String CONTENT_POLICY = "default-src 'self'; "
            + "style-src 'self' https://fonts.googleapis.com; font-src https://fonts.gstatic.com; "
            + "object-src 'none'; base-uri 'none'; form-action 'self'; frame-ancestors 'none'";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, LoginRateLimiter rateLimiter) throws Exception {
        http
                .authorizeHttpRequests(rules -> rules
                        .requestMatchers(HttpMethod.POST, "/api/contacts").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/ping").permitAll()
                        .requestMatchers(HttpMethod.GET, LOGIN_PAGE, "/admin/login.html", "/admin/login.js",
                                "/admin/common.js", "/admin/admin.css").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/admin", "/admin/**", "/api/admin/**").hasRole("ADMIN")
                        .anyRequest().denyAll())
                .formLogin(login -> login
                        .loginPage(LOGIN_PAGE)
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler((request, response, authentication) -> {
                            rateLimiter.clear(request);
                            response.setStatus(HttpStatus.NO_CONTENT.value());
                        })
                        .failureHandler((request, response, exception) -> {
                            rateLimiter.registerFailure(request);
                            response.setStatus(HttpStatus.UNAUTHORIZED.value());
                        }))
                .logout(logout -> logout
                        .logoutUrl("/admin/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, exception) -> {
                            String path = request.getRequestURI();
                            if (path.equals("/admin") || path.startsWith("/admin/")) {
                                response.sendRedirect(LOGIN_PAGE);
                            } else {
                                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                            }
                        }))
                // The public form does not use a session, so it does not need the CSRF token
                .csrf(csrf -> csrf.spa().ignoringRequestMatchers("/api/contacts"))
                .cors(Customizer.withDefaults())
                .headers(headers -> headers
                        .contentSecurityPolicy(policy -> policy.policyDirectives(CONTENT_POLICY)))
                .addFilterBefore(new LockoutFilter(rateLimiter), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService adminUser(@Value("${app.admin.username}") String username,
            @Value("${app.admin.password}") String password, PasswordEncoder encoder) {
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalStateException(
                    "ADMIN_PASSWORD must have at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        return new InMemoryUserDetailsManager(
                User.withUsername(username).password(encoder.encode(password)).roles("ADMIN").build());
    }

    private static class LockoutFilter extends OncePerRequestFilter {

        private static final RequestMatcher LOGIN_SUBMISSION = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.POST, LOGIN_PAGE);

        private final LoginRateLimiter rateLimiter;

        LockoutFilter(LoginRateLimiter rateLimiter) {
            this.rateLimiter = rateLimiter;
        }

        @Override
        protected boolean shouldNotFilter(HttpServletRequest request) {
            // Same matcher as Spring Security, so encoded addresses cannot bypass the limit
            return !LOGIN_SUBMISSION.matches(request);
        }

        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                FilterChain chain) throws ServletException, IOException {
            if (rateLimiter.isBlocked(request)) {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                return;
            }
            chain.doFilter(request, response);
        }
    }
}
