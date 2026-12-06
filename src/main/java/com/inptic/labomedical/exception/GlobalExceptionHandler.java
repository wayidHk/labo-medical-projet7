package com.inptic.labomedical.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public String handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex, HttpServletRequest request, Model model) {
        model.addAttribute("titre", "Méthode non autorisée (405)");
        model.addAttribute("message", "La méthode HTTP " + ex.getMethod() + " n'est pas autorisée pour cette adresse.");
        model.addAttribute("chemin", request.getRequestURI());
        model.addAttribute("code", 405);
        return "error/error";
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(ResourceNotFoundException ex, HttpServletRequest request, Model model) {
        model.addAttribute("titre", "Ressource introuvable");
        model.addAttribute("message", ex.getMessage());
        model.addAttribute("chemin", request.getRequestURI());
        model.addAttribute("code", 404);
        return "error/404";
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNoResource(NoResourceFoundException ex, HttpServletRequest request, Model model) {
        model.addAttribute("titre", "Page introuvable");
        model.addAttribute("message", "La page demandée n'existe pas ou a été déplacée.");
        model.addAttribute("chemin", request.getRequestURI());
        model.addAttribute("code", 404);
        return "error/404";
    }

    @ExceptionHandler({AccessDeniedBusinessException.class, AccessDeniedException.class})
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(Exception ex, HttpServletRequest request, Model model) {
        model.addAttribute("titre", "Accès refusé");
        model.addAttribute("message", ex.getMessage() != null ? ex.getMessage() : "Vous n'avez pas les droits nécessaires pour accéder à cette ressource.");
        model.addAttribute("chemin", request.getRequestURI());
        model.addAttribute("code", 403);
        return "error/403";
    }

    @ExceptionHandler(BusinessRuleException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleBusinessRule(BusinessRuleException ex, HttpServletRequest request, Model model) {
        model.addAttribute("titre", "Règle métier non respectée");
        model.addAttribute("message", ex.getMessage());
        model.addAttribute("chemin", request.getRequestURI());
        model.addAttribute("code", 400);
        return "error/error";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGeneric(Exception ex, HttpServletRequest request, Model model) {
        model.addAttribute("titre", "Erreur interne");
        model.addAttribute("message", "Une erreur inattendue est survenue : " + ex.getMessage());
        model.addAttribute("chemin", request.getRequestURI());
        model.addAttribute("code", 500);
        return "error/500";
    }
}
