package com.inptic.labomedical.controller;

import com.inptic.labomedical.service.JournalActionService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/journal")
public class JournalActionController {

    private final JournalActionService journalActionService;

    public JournalActionController(JournalActionService journalActionService) {
        this.journalActionService = journalActionService;
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String q,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "12") int size,
                         Model model) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size, Sort.by(Sort.Direction.DESC, "dateAction"));
        model.addAttribute("journalPage", journalActionService.rechercher(q, pageable));
        model.addAttribute("q", q);
        model.addAttribute("activePage", "journal");
        return "journal/list";
    }
}
