package com.inptic.labomedical.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .securityMatcher("/api/**")
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .anyRequest().hasAnyRole("ADMIN", "ACCUEIL", "TECHNICIEN", "BIOLOGISTE", "PATIENT")
            )
            .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain webSecurityFilterChain(HttpSecurity http) throws Exception {
        XorCsrfTokenRequestAttributeHandler csrfRequestHandler = new XorCsrfTokenRequestAttributeHandler();
        csrfRequestHandler.setCsrfRequestAttributeName(null);

        http
            .securityContext(sc -> sc
                .securityContextRepository(securityContextRepository())
            )
            .csrf(csrf -> csrf
                .csrfTokenRepository(csrfTokenRepository())
                .csrfTokenRequestHandler(csrfRequestHandler)
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/images/**", "/login", "/login/demo", "/erreur/**", "/error").permitAll()
                .requestMatchers("/espace-patient/**").hasRole("PATIENT")
                .requestMatchers("/utilisateurs/**").hasRole("ADMIN")
                .requestMatchers("/journal/**").hasAnyRole("BIOLOGISTE", "ADMIN")
                .requestMatchers("/resultats/technicien/**").hasAnyRole("TECHNICIEN", "ADMIN")
                .requestMatchers("/resultats/biologiste/**").hasAnyRole("BIOLOGISTE", "ADMIN")
                .requestMatchers("/analyses/nouveau", "/analyses/*/modifier", "/analyses/*/supprimer", "/analyses/*/valeurs/**").hasAnyRole("BIOLOGISTE", "ADMIN")
                .requestMatchers("/analyses/**").hasAnyRole("ACCUEIL", "TECHNICIEN", "BIOLOGISTE", "ADMIN")
                .requestMatchers("/patients/nouveau", "/patients/*/modifier", "/patients/*/supprimer").hasAnyRole("ACCUEIL", "BIOLOGISTE", "ADMIN")
                .requestMatchers("/patients/**").hasAnyRole("ACCUEIL", "TECHNICIEN", "BIOLOGISTE", "ADMIN")
                .requestMatchers("/demandes/nouveau", "/demandes/*/supprimer", "/demandes/*/remettre").hasAnyRole("ACCUEIL", "BIOLOGISTE", "ADMIN")
                .requestMatchers("/demandes/**").hasAnyRole("ACCUEIL", "TECHNICIEN", "BIOLOGISTE", "ADMIN")
                .requestMatchers("/factures/**").hasAnyRole("ACCUEIL", "BIOLOGISTE", "ADMIN")
                .requestMatchers("/dashboard").hasAnyRole("ACCUEIL", "TECHNICIEN", "BIOLOGISTE", "ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler(roleBasedSuccessHandler())
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                .accessDeniedHandler(customAccessDeniedHandler())
            );
        return http.build();
    }

    @Bean
    public CookieCsrfTokenRepository csrfTokenRepository() {
        CookieCsrfTokenRepository repository = new CookieCsrfTokenRepository();
        repository.setCookiePath("/");
        repository.setCookieCustomizer(builder -> builder.httpOnly(true).sameSite("Lax"));
        return repository;
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public AccessDeniedHandler customAccessDeniedHandler() {
        AccessDeniedHandlerImpl defaultHandler = new AccessDeniedHandlerImpl();
        defaultHandler.setErrorPage("/erreur/403");

        return (request, response, accessDeniedException) -> {
            if (accessDeniedException instanceof CsrfException) {
                String uri = request.getRequestURI();
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                boolean anonymous = auth == null || auth instanceof AnonymousAuthenticationToken || !auth.isAuthenticated();
                if (uri.endsWith("/login") || uri.endsWith("/login/demo") || uri.endsWith("/logout") || anonymous) {
                    response.sendRedirect(request.getContextPath() + "/login?expired=true");
                    return;
                }
            }
            defaultHandler.handle(request, response, accessDeniedException);
        };
    }

    @Bean
    public AuthenticationSuccessHandler roleBasedSuccessHandler() {
        return (request, response, authentication) -> {
            boolean isPatient = authentication.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_PATIENT".equals(a.getAuthority()));
            if (isPatient) {
                response.sendRedirect(request.getContextPath() + "/espace-patient");
            } else {
                response.sendRedirect(request.getContextPath() + "/dashboard");
            }
        };
    }
}
