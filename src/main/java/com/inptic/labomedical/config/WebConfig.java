package com.inptic.labomedical.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    // La route /erreur/403 est gérée par AuthController (@RequestMapping)
    // afin d'accepter toutes les méthodes HTTP (GET, POST, etc.) lors des forwards 403.
}
