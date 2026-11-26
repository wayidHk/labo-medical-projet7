package com.inptic.labomedical.service;

import com.inptic.labomedical.entity.DemandeAnalyse;
import com.inptic.labomedical.entity.Facture;
import com.inptic.labomedical.entity.Patient;
import com.inptic.labomedical.entity.Resultat;
import com.inptic.labomedical.exception.BusinessRuleException;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;

@Service
public class CompteRenduPdfService {

    private static final DateTimeFormatter FMT_DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FMT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public byte[] genererCompteRenduPdf(DemandeAnalyse demande) {
        if (!demande.isTousResultatsValides()) {
            throw new BusinessRuleException("Règle R3 : le compte rendu PDF ne peut être généré que lorsque tous les résultats sont validés.");
        }
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, baos);
            doc.open();

            Font titreFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15, new Color(13, 71, 161));
            Font sousTitreFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, new Color(13, 71, 161));
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.BLACK);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);
            Font anormalFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, new Color(183, 28, 28));
            Font headerTableFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);

            Paragraph entete = new Paragraph("LABORATOIRE D'ANALYSES MÉDICALES DE L'ESTUAIRE (LAME)", titreFont);
            entete.setAlignment(Element.ALIGN_CENTER);
            doc.add(entete);

            Paragraph adresse = new Paragraph("Boulevard Triomphal, Libreville – Gabon | Tél. : +241 01 74 00 00", sousTitreFont);
            adresse.setAlignment(Element.ALIGN_CENTER);
            adresse.setSpacingAfter(12);
            doc.add(adresse);

            Paragraph docTitre = new Paragraph("COMPTE RENDU D'ANALYSES MÉDICALES — " + demande.getReference(), sectionFont);
            docTitre.setAlignment(Element.ALIGN_CENTER);
            docTitre.setSpacingAfter(12);
            doc.add(docTitre);

            Patient p = demande.getPatient();
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setSpacingAfter(14);
            addInfoCell(infoTable, "Patient : " + p.getNomComplet() + " (" + p.getCodePatient() + ")", boldFont);
            addInfoCell(infoTable, "Date de demande : " + demande.getDateDemande().format(FMT_DATE_HEURE), normalFont);
            addInfoCell(infoTable, "Sexe / Âge : " + p.getSexe().getLibelle() + " — " + p.getAge() + " ans (né(e) le " + p.getDateNaissance().format(FMT_DATE) + ")", normalFont);
            addInfoCell(infoTable, "Médecin prescripteur : " + (demande.getMedecinPrescripteur() != null ? demande.getMedecinPrescripteur() : "Non précisé"), normalFont);
            addInfoCell(infoTable, "Téléphone : " + p.getTelephone(), normalFont);
            addInfoCell(infoTable, "Statut : " + demande.getStatut().getLibelle(), boldFont);
            doc.add(infoTable);

            PdfPTable table = new PdfPTable(new float[]{3.2f, 1.8f, 1.2f, 2.2f, 1.6f});
            table.setWidthPercentage(100);
            table.setSpacingAfter(14);

            String[] headers = {"Analyse", "Résultat", "Unité", "Valeurs de référence", "Observation"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerTableFont));
                cell.setBackgroundColor(new Color(13, 71, 161));
                cell.setPadding(6);
                table.addCell(cell);
            }

            for (Resultat r : demande.getResultats()) {
                table.addCell(cell(r.getAnalyse().getLibelle() + " (" + r.getAnalyse().getCode() + ")", normalFont, r.isAnormal()));
                String valStr = r.getValeurNumerique() != null ? r.getValeurNumerique().stripTrailingZeros().toPlainString()
                        : (r.getValeurTexte() != null ? r.getValeurTexte() : "-");
                table.addCell(cell(valStr, r.isAnormal() ? anormalFont : boldFont, r.isAnormal()));
                table.addCell(cell(r.getUnite() != null ? r.getUnite() : "-", normalFont, r.isAnormal()));
                String plage = (r.getBorneMinSnapshot() != null && r.getBorneMaxSnapshot() != null)
                        ? r.getBorneMinSnapshot().stripTrailingZeros().toPlainString() + " à " + r.getBorneMaxSnapshot().stripTrailingZeros().toPlainString()
                        : "Selon interprétation";
                table.addCell(cell(plage, normalFont, r.isAnormal()));
                String obs = r.isAnormal() ? "ANORMAL (" + r.getNiveauAlerte().getLibelle() + ")" : "Normal";
                table.addCell(cell(obs, r.isAnormal() ? anormalFont : normalFont, r.isAnormal()));
            }
            doc.add(table);

            boolean hasInterps = demande.getResultats().stream()
                    .anyMatch(r -> r.getInterpretationBiologiste() != null && !r.getInterpretationBiologiste().isBlank());
            if (hasInterps) {
                doc.add(new Paragraph("Interprétations biologiques :", sectionFont));
                for (Resultat r : demande.getResultats()) {
                    if (r.getInterpretationBiologiste() != null && !r.getInterpretationBiologiste().isBlank()) {
                        Paragraph pInt = new Paragraph("• " + r.getAnalyse().getLibelle() + " : " + r.getInterpretationBiologiste(), normalFont);
                        pInt.setSpacingBefore(3);
                        doc.add(pInt);
                    }
                }
            }

            String validateur = demande.getResultats().stream()
                    .map(Resultat::getValidePar)
                    .filter(v -> v != null && !v.isBlank())
                    .findFirst().orElse("Biologiste responsable");
            Paragraph signature = new Paragraph("\nValidé biologiquement par : " + validateur
                    + (demande.getDateValidation() != null ? " le " + demande.getDateValidation().format(FMT_DATE_HEURE) : ""), boldFont);
            signature.setAlignment(Element.ALIGN_RIGHT);
            signature.setSpacingBefore(16);
            doc.add(signature);

            doc.close();
            return baos.toByteArray();
        } catch (DocumentException ex) {
            throw new IllegalStateException("Erreur lors de la génération du compte rendu PDF.", ex);
        } catch (Exception ex) {
            throw new IllegalStateException("Erreur technique PDF : " + ex.getMessage(), ex);
        }
    }

    public byte[] genererFacturePdf(Facture facture) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, baos);
            doc.open();

            Font titreFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15, new Color(13, 71, 161));
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);

            Paragraph entete = new Paragraph("LAME — REÇU DE FACTURATION N° " + facture.getNumero(), titreFont);
            entete.setAlignment(Element.ALIGN_CENTER);
            entete.setSpacingAfter(14);
            doc.add(entete);

            DemandeAnalyse demande = facture.getDemandeAnalyse();
            Patient p = demande.getPatient();
            doc.add(new Paragraph("Patient : " + p.getNomComplet() + " (" + p.getCodePatient() + ")", boldFont));
            doc.add(new Paragraph("Demande associée : " + demande.getReference(), normalFont));
            doc.add(new Paragraph("Date d'émission : " + facture.getDateEmission().format(FMT_DATE_HEURE), normalFont));
            doc.add(new Paragraph("Statut de paiement : " + facture.getStatutPaiement().getLibelle(), boldFont));
            if (facture.getModePaiement() != null) {
                doc.add(new Paragraph("Mode de paiement : " + facture.getModePaiement().getLibelle(), normalFont));
            }
            doc.add(new Paragraph(" ", normalFont));

            PdfPTable table = new PdfPTable(new float[]{1.5f, 4.5f, 2f});
            table.setWidthPercentage(100);
            for (String h : new String[]{"Code", "Analyse", "Tarif (FCFA)"}) {
                PdfPCell c = new PdfPCell(new Phrase(h, headerFont));
                c.setBackgroundColor(new Color(13, 71, 161));
                c.setPadding(6);
                table.addCell(c);
            }
            for (Resultat r : demande.getResultats()) {
                table.addCell(cell(r.getAnalyse().getCode(), normalFont, false));
                table.addCell(cell(r.getAnalyse().getLibelle(), normalFont, false));
                table.addCell(cell(r.getAnalyse().getTarif().toPlainString() + " FCFA", normalFont, false));
            }
            doc.add(table);

            doc.add(new Paragraph("\nMontant total : " + facture.getMontantTotal().toPlainString() + " FCFA", boldFont));
            doc.add(new Paragraph("Montant payé : " + facture.getMontantPaye().toPlainString() + " FCFA", normalFont));
            doc.add(new Paragraph("Reste à payer : " + facture.getResteAPayer().toPlainString() + " FCFA", boldFont));

            doc.close();
            return baos.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("Erreur lors de la génération de la facture PDF : " + ex.getMessage(), ex);
        }
    }

    private void addInfoCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorderWidth(0.5f);
        cell.setBorderColor(Color.LIGHT_GRAY);
        cell.setPadding(6);
        table.addCell(cell);
    }

    private PdfPCell cell(String text, Font font, boolean highlight) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        if (highlight) {
            cell.setBackgroundColor(new Color(255, 235, 238));
        }
        return cell;
    }
}
