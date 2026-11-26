package com.inptic.labomedical.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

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
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/images/**", "/login", "/erreur/**", "/error").permitAll()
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
                .accessDeniedPage("/erreur/403")
            );
        return http.build();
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
