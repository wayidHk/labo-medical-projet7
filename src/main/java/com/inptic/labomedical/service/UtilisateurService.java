package com.inptic.labomedical.service;

import com.inptic.labomedical.dto.UtilisateurFormDto;
import com.inptic.labomedical.entity.Utilisateur;
import com.inptic.labomedical.entity.enums.Role;
import com.inptic.labomedical.exception.BusinessRuleException;
import com.inptic.labomedical.exception.ResourceNotFoundException;
import com.inptic.labomedical.repository.UtilisateurRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JournalActionService journalActionService;

    public UtilisateurService(UtilisateurRepository utilisateurRepository,
                              PasswordEncoder passwordEncoder,
                              JournalActionService journalActionService) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.journalActionService = journalActionService;
    }

    @Transactional(readOnly = true)
    public Page<Utilisateur> rechercher(String q, Pageable pageable) {
        return utilisateurRepository.search(q, pageable);
    }

    @Transactional(readOnly = true)
    public List<Utilisateur> listerComptesPatientsActifs() {
        return utilisateurRepository.findByRoleAndActifTrue(Role.PATIENT);
    }

    @Transactional(readOnly = true)
    public Utilisateur trouverParId(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec l'identifiant " + id));
    }

    @Transactional
    public Utilisateur creer(UtilisateurFormDto dto, String auteur) {
        if (dto.getMotDePasse() == null || dto.getMotDePasse().isBlank() || dto.getMotDePasse().length() < 6) {
            throw new BusinessRuleException("Le mot de passe est obligatoire et doit contenir au moins 6 caractères.");
        }
        if (utilisateurRepository.existsByUsername(dto.getUsername().trim())) {
            throw new BusinessRuleException("Ce nom d'utilisateur est déjà utilisé.");
        }
        if (utilisateurRepository.existsByEmail(dto.getEmail().trim())) {
            throw new BusinessRuleException("Cette adresse e-mail est déjà utilisée.");
        }

        Utilisateur user = new Utilisateur();
        user.setUsername(dto.getUsername().trim());
        user.setMotDePasse(passwordEncoder.encode(dto.getMotDePasse()));
        user.setNomComplet(dto.getNomComplet().trim());
        user.setEmail(dto.getEmail().trim());
        user.setRole(dto.getRole());
        user.setActif(dto.isActif());

        Utilisateur saved = utilisateurRepository.save(user);
        journalActionService.enregistrer(auteur, "CREATION_UTILISATEUR", "Utilisateur", saved.getId(),
                "Création du compte " + saved.getUsername() + " (" + saved.getRole().name() + ")");
        return saved;
    }

    @Transactional
    public Utilisateur modifier(Long id, UtilisateurFormDto dto, String auteur) {
        Utilisateur user = trouverParId(id);
        String newUsername = dto.getUsername().trim();
        String newEmail = dto.getEmail().trim();

        if (!user.getUsername().equals(newUsername) && utilisateurRepository.existsByUsername(newUsername)) {
            throw new BusinessRuleException("Ce nom d'utilisateur est déjà utilisé.");
        }
        if (!user.getEmail().equalsIgnoreCase(newEmail) && utilisateurRepository.existsByEmail(newEmail)) {
            throw new BusinessRuleException("Cette adresse e-mail est déjà utilisée.");
        }

        user.setUsername(newUsername);
        user.setNomComplet(dto.getNomComplet().trim());
        user.setEmail(newEmail);
        user.setRole(dto.getRole());
        user.setActif(dto.isActif());

        if (dto.getMotDePasse() != null && !dto.getMotDePasse().isBlank()) {
            if (dto.getMotDePasse().length() < 6) {
                throw new BusinessRuleException("Le nouveau mot de passe doit contenir au moins 6 caractères.");
            }
            user.setMotDePasse(passwordEncoder.encode(dto.getMotDePasse()));
        }

        Utilisateur saved = utilisateurRepository.save(user);
        journalActionService.enregistrer(auteur, "MODIFICATION_UTILISATEUR", "Utilisateur", saved.getId(),
                "Mise à jour du compte " + saved.getUsername());
        return saved;
    }

    @Transactional
    public void supprimer(Long id, String auteur) {
        Utilisateur user = trouverParId(id);
        if (user.getUsername().equals(auteur)) {
            throw new BusinessRuleException("Vous ne pouvez pas supprimer votre propre compte administrateur connecté.");
        }
        utilisateurRepository.delete(user);
        journalActionService.enregistrer(auteur, "SUPPRESSION_UTILISATEUR", "Utilisateur", id,
                "Suppression du compte " + user.getUsername());
    }
}
