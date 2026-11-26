package com.inptic.labomedical.service;

import com.inptic.labomedical.entity.JournalAction;
import com.inptic.labomedical.repository.JournalActionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JournalActionService {

    private final JournalActionRepository journalActionRepository;

    public JournalActionService(JournalActionRepository journalActionRepository) {
        this.journalActionRepository = journalActionRepository;
    }

    @Transactional
    public void enregistrer(String utilisateur, String action, String entite, Long entiteId, String details) {
        String auteur = (utilisateur == null || utilisateur.isBlank()) ? "systeme" : utilisateur;
        JournalAction log = new JournalAction(auteur, action, entite, entiteId, details);
        journalActionRepository.save(log);
    }

    @Transactional(readOnly = true)
    public Page<JournalAction> rechercher(String q, Pageable pageable) {
        return journalActionRepository.search(q, pageable);
    }
}
