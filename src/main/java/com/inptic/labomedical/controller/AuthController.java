package com.inptic.labomedical.controller;

import com.inptic.labomedical.exception.AccessDeniedBusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

@Controller
public class AuthController {

    public record DemoProfile(
            String username,
            String roleLabel,
            String subtitle,
            String icon,
            String badgeClass
    ) {
    }

    private static final List<DemoProfile> DEMO_PROFILES = List.of(
            new DemoProfile("admin", "Administrateur", "admin · Accès complet", "bi-shield-lock-fill", "demo-accent-admin"),
            new DemoProfile("accueil", "Accueil", "accueil · Patients & Factures", "bi-person-badge-fill", "demo-accent-accueil"),
            new DemoProfile("technicien", "Technicien", "technicien · Saisie résultats", "bi-eyedropper", "demo-accent-technicien"),
            new DemoProfile("biologiste", "Biologiste", "biologiste · Validation bio", "bi-check2-circle", "demo-accent-biologiste"),
            new DemoProfile("patient1", "Patient 1", "patient1 · OBAME Jean-Luc", "bi-person-heart", "demo-accent-patient"),
            new DemoProfile("patient2", "Patient 2", "patient2 · NDONG Sylvie", "bi-person-heart", "demo-accent-patient")
    );

    private static final Set<String> DEMO_USERNAMES = DEMO_PROFILES.stream()
            .map(DemoProfile::username)
            .collect(Collectors.toUnmodifiableSet());

    private final UserDetailsService userDetailsService;
    private final SecurityContextRepository securityContextRepository;
    private final boolean demoQuickLogin;

    public AuthController(UserDetailsService userDetailsService,
                          SecurityContextRepository securityContextRepository,
                          @Value("${app.demo.quick-login:false}") boolean demoQuickLogin) {
        this.userDetailsService = userDetailsService;
        this.securityContextRepository = securityContextRepository;
        this.demoQuickLogin = demoQuickLogin;
    }

    @GetMapping("/")
    public String accueil(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        boolean isPatient = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_PATIENT".equals(a.getAuthority()));
        return isPatient ? "redirect:/espace-patient" : "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("demoQuickLogin", demoQuickLogin);
        if (demoQuickLogin) {
            model.addAttribute("demoProfiles", DEMO_PROFILES);
        }
        return "auth/login";
    }

    @PostMapping("/login/demo")
    public String loginDemo(@RequestParam("username") String username,
                            HttpServletRequest request,
                            HttpServletResponse response) {
        if (!demoQuickLogin) {
            throw new AccessDeniedBusinessException("La connexion rapide de démonstration est désactivée.");
        }
        if (username == null || !DEMO_USERNAMES.contains(username)) {
            return "redirect:/login?error=true";
        }

        UserDetails userDetails;
        try {
            userDetails = userDetailsService.loadUserByUsername(username);
        } catch (UsernameNotFoundException ex) {
            return "redirect:/login?error=true";
        }
        if (!userDetails.isEnabled()) {
            return "redirect:/login?error=true";
        }

        HttpSession existingSession = request.getSession(false);
        if (existingSession != null) {
            request.changeSessionId();
        } else {
            request.getSession(true);
        }

        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
                userDetails, null, userDetails.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        boolean isPatient = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_PATIENT".equals(a.getAuthority()));
        return isPatient ? "redirect:/espace-patient" : "redirect:/dashboard";
    }

    @RequestMapping("/erreur/403")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String erreur403() {
        return "error/403";
    }
}
