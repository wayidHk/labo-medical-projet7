# Conception complète : MCD, MLD et Diagrammes UML — Projet 7

**Projet :** Gestion d'un laboratoire d'analyses médicales — **LAME Libreville**  
**Références :** Cahier des charges Thème 7 (F1–F8, R1–R3, E1–E2), Socle commun (S1–S8), Annexe B  

---

## 1. Modèle Conceptuel de Données (MCD — Merise)

### 1.1 Schéma MCD Merise (Entités, Associations et Cardinalités)

```mermaid
flowchart TD
    E_USER["UTILISATEUR (id, username, mot_de_passe, nom_complet, email, role, actif)"]
    E_PAT["PATIENT (id, code_patient, nom, prenom, date_naissance, sexe, telephone, email, adresse)"]
    E_DEM["DEMANDE_ANALYSE (id, reference, date_demande, medecin_prescripteur, statut, cree_par, date_validation, date_remise)"]
    E_RES["RESULTAT (id, valeur_numerique, valeur_texte, unite, borne_min_snapshot, borne_max_snapshot, anormal, niveau_alerte, valide)"]
    E_ANA["ANALYSE (id, code, libelle, categorie, tarif, delai_heures, actif)"]
    E_VREF["VALEUR_REFERENCE (id, parametre, unite, sexe_applicable, age_min, age_max, borne_min, borne_max)"]
    E_FAC["FACTURE (id, numero, date_emission, montant_total, montant_paye, statut_paiement, mode_paiement)"]
    E_JRN["JOURNAL_ACTION (id, utilisateur, action, entite, entite_id, details, date_action)"]

    A_COMPTE{{"POSSEDER_COMPTE"}}
    A_EFF{{"EFFECTUER"}}
    A_COMP{{"COMPORTER"}}
    A_CONC{{"CONCERNER"}}
    A_DEF{{"DEFINIR"}}
    A_REF{{"REFERENCER"}}
    A_FACT{{"FACTURER"}}
    A_TRAC{{"TRACER"}}

    E_USER ---|"0,1"| A_COMPTE
    A_COMPTE ---|"0,1"| E_PAT

    E_PAT ---|"0,N"| A_EFF
    A_EFF ---|"1,1"| E_DEM

    E_DEM ---|"1,N"| A_COMP
    A_COMP ---|"1,1"| E_RES

    E_ANA ---|"0,N"| A_CONC
    A_CONC ---|"1,1"| E_RES

    E_ANA ---|"0,N"| A_DEF
    A_DEF ---|"1,1"| E_VREF

    E_VREF ---|"0,N"| A_REF
    A_REF ---|"0,1"| E_RES

    E_DEM ---|"1,1"| A_FACT
    A_FACT ---|"1,1"| E_FAC

    E_USER ---|"0,N"| A_TRAC
    A_TRAC ---|"1,1"| E_JRN
```

### 1.2 Justification des cardinalités Merise

| Association | Entité A (Cardinalité) | Entité B (Cardinalité) | Règle métier |
| :--- | :--- | :--- | :--- |
| `POSSEDER_COMPTE` | `UTILISATEUR` (`0,1`) | `PATIENT` (`0,1`) | Un patient peut disposer d'un compte portail optionnel (E1/E2) ; un utilisateur de rôle personnel n'est lié à aucun dossier patient. |
| `EFFECTUER` | `PATIENT` (`0,N`) | `DEMANDE_ANALYSE` (`1,1`) | Un patient effectue 0 à plusieurs demandes d'analyses ; une demande appartient exactement à un patient. |
| `COMPORTER` | `DEMANDE_ANALYSE` (`1,N`) | `RESULTAT` (`1,1`) | Une demande comporte au moins 1 analyse (donc 1 à N résultats) ; chaque résultat appartient à une seule demande. |
| `CONCERNER` | `ANALYSE` (`0,N`) | `RESULTAT` (`1,1`) | Une analyse du catalogue peut apparaître dans 0 à N résultats ; chaque résultat correspond à une analyse précise. |
| `DEFINIR` | `ANALYSE` (`0,N`) | `VALEUR_REFERENCE` (`1,1`) | Une analyse définit 0 à N plages de référence (selon sexe `M`/`F`/`TOUS` et tranche d'âge) ; chaque plage dépend d'une seule analyse. |
| `REFERENCER` | `VALEUR_REFERENCE` (`0,N`) | `RESULTAT` (`0,1`) | Un résultat s'appuie sur au plus une valeur de référence (avec snapshot des bornes pour figer l'historique médical). |
| `FACTURER` | `DEMANDE_ANALYSE` (`1,1`) | `FACTURE` (`1,1`) | Chaque demande d'analyses génère exactement une facture unique (F8). |
| `TRACER` | `UTILISATEUR` (`0,N`) | `JOURNAL_ACTION` (`1,1`) | Les actions sensibles des utilisateurs sont journalisées avec auteur, action et horodatage (S8). |

### 1.3 Schéma Entité-Association détaillé (tous attributs)

```mermaid
erDiagram
    UTILISATEUR {
        bigint id PK
        varchar username UK
        varchar mot_de_passe "Hash BCrypt"
        varchar nom_complet
        varchar email UK
        varchar role "ADMIN|ACCUEIL|TECHNICIEN|BIOLOGISTE|PATIENT"
        boolean actif
        datetime date_creation
    }

    PATIENT {
        bigint id PK
        varchar code_patient UK "PAT-YYYY-NNNN"
        varchar nom
        varchar prenom
        date date_naissance
        varchar sexe "M|F"
        varchar telephone
        varchar email
        varchar adresse
        bigint utilisateur_id FK "Unique nullable"
        datetime date_creation
    }

    ANALYSE {
        bigint id PK
        varchar code UK
        varchar libelle
        varchar categorie
        decimal tarif "FCFA"
        int delai_heures
        varchar description
        boolean actif
    }

    VALEUR_REFERENCE {
        bigint id PK
        bigint analyse_id FK
        varchar parametre
        varchar unite
        varchar sexe_applicable "TOUS|M|F"
        int age_min
        int age_max
        decimal borne_min
        decimal borne_max
        varchar commentaire
    }

    DEMANDE_ANALYSE {
        bigint id PK
        varchar reference UK "DEM-YYYY-NNNN"
        bigint patient_id FK
        datetime date_demande
        varchar medecin_prescripteur
        varchar observations
        varchar statut "RECU|EN_COURS|VALIDE|REMIS"
        varchar cree_par
        datetime date_validation
        datetime date_remise
    }

    RESULTAT {
        bigint id PK
        bigint demande_analyse_id FK
        bigint analyse_id FK
        bigint valeur_reference_id FK "Nullable"
        decimal valeur_numerique
        varchar valeur_texte
        varchar unite
        decimal borne_min_snapshot
        decimal borne_max_snapshot
        boolean anormal "Regle R2"
        varchar niveau_alerte "NORMAL|BAS|ELEVE"
        boolean valide "Regle R1"
        varchar commentaire_technique
        varchar interpretation_biologiste
        varchar saisi_par
        datetime date_saisie
        varchar valide_par
        datetime date_validation
    }

    FACTURE {
        bigint id PK
        varchar numero UK "FAC-YYYY-NNNN"
        bigint demande_analyse_id FK "Unique"
        datetime date_emission
        decimal montant_total
        decimal montant_paye
        varchar statut_paiement "EN_ATTENTE|PARTIELLE|PAYEE"
        varchar mode_paiement "ESPECES|AIRTEL_MONEY|MOOV_MONEY|CARTE|ASSURANCE_CNAMGS"
        datetime date_paiement
        varchar observations
    }

    JOURNAL_ACTION {
        bigint id PK
        varchar utilisateur
        varchar action
        varchar entite
        bigint entite_id
        varchar details
        datetime date_action
    }

    UTILISATEUR ||--o| PATIENT : "associe"
    PATIENT ||--o{ DEMANDE_ANALYSE : "effectue"
    ANALYSE ||--o{ VALEUR_REFERENCE : "definit"
    DEMANDE_ANALYSE ||--|{ RESULTAT : "contient"
    ANALYSE ||--o{ RESULTAT : "concerne"
    VALEUR_REFERENCE ||--o{ RESULTAT : "reference"
    DEMANDE_ANALYSE ||--|| FACTURE : "genere"
    UTILISATEUR ||--o{ JOURNAL_ACTION : "journalise"
```

---

## 2. Modèle Logique / Relationnel de Données (MLD)

Convention de nommage respectée (Annexe D) : tables et colonnes en `snake_case`, clés primaires soulignées (`PK`), clés étrangères préfixées `#` (`FK`).

- **`utilisateurs`**(**id**, `username` [UNIQUE], `mot_de_passe`, `nom_complet`, `email` [UNIQUE], `role`, `actif`, `date_creation`)
- **`patients`**(**id**, `code_patient` [UNIQUE], `nom`, `prenom`, `date_naissance`, `sexe`, `telephone`, `email`, `adresse`, `#utilisateur_id` [UNIQUE, NULL, FK → `utilisateurs.id` ON DELETE SET NULL], `date_creation`)
- **`analyses`**(**id**, `code` [UNIQUE], `libelle`, `categorie`, `tarif`, `delai_heures`, `description`, `actif`)
- **`valeurs_reference`**(**id**, `#analyse_id` [FK → `analyses.id` ON DELETE CASCADE], `parametre`, `unite`, `sexe_applicable`, `age_min`, `age_max`, `borne_min`, `borne_max`, `commentaire`)
- **`demandes_analyse`**(**id**, `reference` [UNIQUE], `#patient_id` [FK → `patients.id`], `date_demande`, `medecin_prescripteur`, `observations`, `statut`, `cree_par`, `date_validation`, `date_remise`)
- **`resultats`**(**id**, `#demande_analyse_id` [FK → `demandes_analyse.id` ON DELETE CASCADE], `#analyse_id` [FK → `analyses.id`], `#valeur_reference_id` [NULL, FK → `valeurs_reference.id` ON DELETE SET NULL], `valeur_numerique`, `valeur_texte`, `unite`, `borne_min_snapshot`, `borne_max_snapshot`, `anormal`, `niveau_alerte`, `valide`, `commentaire_technique`, `interpretation_biologiste`, `saisi_par`, `date_saisie`, `valide_par`, `date_validation`)
- **`factures`**(**id**, `numero` [UNIQUE], `#demande_analyse_id` [UNIQUE, FK → `demandes_analyse.id` ON DELETE CASCADE], `date_emission`, `montant_total`, `montant_paye`, `statut_paiement`, `mode_paiement`, `date_paiement`, `observations`)
- **`journal_actions`**(**id**, `utilisateur`, `action`, `entite`, `entite_id`, `details`, `date_action`)

---

## 3. Diagramme de cas d'utilisation (UML)

```mermaid
flowchart LR
    ACC["Agent d'accueil"]
    TECH["Technicien"]
    BIO["Biologiste"]
    PAT["Patient"]
    ADM["Administrateur"]

    subgraph SYS["Systeme LAME Libreville (Spring Boot 3)"]
        UC_AUTH(["S1 : S'authentifier"])
        UC_DASH(["S7 : Consulter tableau de bord KPI"])
        UC_PAT(["F1 : Gerer les patients"])
        UC_DEM(["F1/F7 : Enregistrer et suivre demandes"])
        UC_FAC(["F8 : Facturer et encaisser paiements"])
        UC_CAT(["F2 : Gerer catalogue et valeurs de reference"])
        UC_SAISIE(["F3 : Saisir les resultats techniques"])
        UC_ANORM(["F5/R2 : Signaler valeur anormale"])
        UC_VAL(["F4/R1 : Valider et verrouiller resultats"])
        UC_REM(["F6/R3 : Editer et remettre compte rendu"])
        UC_PDF(["Exporter compte rendu / facture PDF"])
        UC_PORTAIL(["E1 : Consulter mes resultats valides"])
        UC_API(["E2 : Consulter resultats via API REST"])
        UC_JRN(["S8 : Consulter journal d'audit"])
        UC_USERS(["Gerer comptes et roles"])
    end

    ACC --> UC_DASH
    ACC --> UC_PAT
    ACC --> UC_DEM
    ACC --> UC_FAC
    ACC --> UC_REM

    TECH --> UC_DASH
    TECH --> UC_SAISIE

    BIO --> UC_DASH
    BIO --> UC_CAT
    BIO --> UC_VAL
    BIO --> UC_REM
    BIO --> UC_JRN

    PAT --> UC_PORTAIL
    PAT --> UC_API

    ADM --> UC_USERS
    ADM --> UC_JRN
    ADM --> UC_DASH

    UC_DEM -.->|"<<include>>"| UC_FAC
    UC_SAISIE -.->|"<<include>>"| UC_ANORM
    UC_PDF -.->|"<<extend>>"| UC_REM
    UC_PORTAIL -.->|"<<include>>"| UC_AUTH
    UC_SAISIE -.->|"<<include>>"| UC_AUTH
    UC_VAL -.->|"<<include>>"| UC_AUTH
    UC_DEM -.->|"<<include>>"| UC_AUTH
```

---

## 4. Diagramme de classes UML complet

```mermaid
classDiagram
    class Role {
        <<enumeration>>
        ADMIN
        ACCUEIL
        TECHNICIEN
        BIOLOGISTE
        PATIENT
    }

    class Sexe {
        <<enumeration>>
        M
        F
    }

    class StatutDemande {
        <<enumeration>>
        RECU
        EN_COURS
        VALIDE
        REMIS
    }

    class StatutPaiement {
        <<enumeration>>
        EN_ATTENTE
        PARTIELLE
        PAYEE
    }

    class ModePaiement {
        <<enumeration>>
        ESPECES
        AIRTEL_MONEY
        MOOV_MONEY
        CARTE
        ASSURANCE_CNAMGS
    }

    class NiveauAlerte {
        <<enumeration>>
        NORMAL
        BAS
        ELEVE
    }

    class Utilisateur {
        -Long id
        -String username
        -String motDePasse
        -String nomComplet
        -String email
        -Role role
        -boolean actif
        -LocalDateTime dateCreation
    }

    class Patient {
        -Long id
        -String codePatient
        -String nom
        -String prenom
        -LocalDate dateNaissance
        -Sexe sexe
        -String telephone
        -String email
        -String adresse
        -LocalDateTime dateCreation
        +getAge() int
        +getNomComplet() String
    }

    class Analyse {
        -Long id
        -String code
        -String libelle
        -String categorie
        -BigDecimal tarif
        -Integer delaiHeures
        -String description
        -boolean actif
    }

    class ValeurReference {
        -Long id
        -String parametre
        -String unite
        -String sexeApplicable
        -Integer ageMin
        -Integer ageMax
        -BigDecimal borneMin
        -BigDecimal borneMax
        -String commentaire
    }

    class DemandeAnalyse {
        -Long id
        -String reference
        -LocalDateTime dateDemande
        -String medecinPrescripteur
        -String observations
        -StatutDemande statut
        -String creePar
        -LocalDateTime dateValidation
        -LocalDateTime dateRemise
        +isTousResultatsValides() boolean
        +getNombreResultatsValides() long
        +getNombreResultatsAnormaux() long
    }

    class Resultat {
        -Long id
        -BigDecimal valeurNumerique
        -String valeurTexte
        -String unite
        -BigDecimal borneMinSnapshot
        -BigDecimal borneMaxSnapshot
        -boolean anormal
        -NiveauAlerte niveauAlerte
        -boolean valide
        -String commentaireTechnique
        -String interpretationBiologiste
        -String saisiPar
        -LocalDateTime dateSaisie
        -String validePar
        -LocalDateTime dateValidation
        +isSaisi() boolean
    }

    class Facture {
        -Long id
        -String numero
        -LocalDateTime dateEmission
        -BigDecimal montantTotal
        -BigDecimal montantPaye
        -StatutPaiement statutPaiement
        -ModePaiement modePaiement
        -LocalDateTime datePaiement
        -String observations
        +getResteAPayer() BigDecimal
    }

    class JournalAction {
        -Long id
        -String utilisateur
        -String action
        -String entite
        -Long entiteId
        -String details
        -LocalDateTime dateAction
    }

    Utilisateur "0..1" -- "0..1" Patient : associe
    Patient "1" -- "0..*" DemandeAnalyse : effectue
    Analyse "1" *-- "0..*" ValeurReference : definit
    DemandeAnalyse "1" *-- "1..*" Resultat : contient
    Analyse "1" -- "0..*" Resultat : concerne
    ValeurReference "0..1" -- "0..*" Resultat : reference
    DemandeAnalyse "1" *-- "1" Facture : genere

    Utilisateur ..> Role
    Patient ..> Sexe
    DemandeAnalyse ..> StatutDemande
    Resultat ..> NiveauAlerte
    Facture ..> StatutPaiement
    Facture ..> ModePaiement
```

---

## 5. Diagramme de séquence UML — Cycle complet et règles R1, R2, R3

```mermaid
sequenceDiagram
    actor Accueil as Agent d'accueil
    actor Tech as Technicien
    actor Bio as Biologiste
    actor Pat as Patient
    participant DemSvc as DemandeAnalyseService
    participant ResSvc as ResultatService
    participant PdfSvc as CompteRenduPdfService
    participant DB as Base MySQL / JPA

    Accueil->>DemSvc: creerDemande(patient, analyses[])
    DemSvc->>DB: Creer Demande (RECU) + Resultats + Facture (F1, F8)
    DB-->>Accueil: Demande DEM-2026-XXXX + Facture FAC-2026-XXXX

    Tech->>ResSvc: saisirResultat(resultatId, valeur)
    alt Resultat deja valide (Regle R1)
        ResSvc-->>Tech: BusinessRuleException (Modification interdite)
    else Resultat modifiable
        ResSvc->>ResSvc: evaluerConformite() contre bornes (Regle R2)
        ResSvc->>DB: Enregistrer valeur + anormal/niveauAlerte + Demande EN_COURS
        DB-->>Tech: Resultat enregistre (badge Normal ou ANORMAL)
    end

    Bio->>ResSvc: validerResultat(resultatId, interpretation)
    ResSvc->>DB: valide = true, validePar, dateValidation
    alt Tous les resultats de la demande sont valides
        ResSvc->>DB: Statut Demande -> VALIDE
    end
    DB-->>Bio: Validation confirmee

    Accueil->>DemSvc: marquerCommeRemis(demandeId)
    alt Au moins un resultat non valide (Regle R3)
        DemSvc-->>Accueil: BusinessRuleException (Remise bloquee)
    else Tous les resultats valides
        DemSvc->>DB: Statut Demande -> REMIS + dateRemise
        DB-->>Accueil: Compte rendu remis
        Accueil->>PdfSvc: genererCompteRenduPdf(demande)
        PdfSvc-->>Accueil: Fichier PDF officiel (F6)
    end

    Pat->>DB: Consulter /espace-patient ou /api/v1/resultats/mes-resultats (E1/E2)
    DB-->>Pat: Uniquement ses propres resultats valides
```

---

## 6. Diagramme d'états-transitions UML (F7)

### 6.1 Cycle de vie d'une `DemandeAnalyse`

```mermaid
stateDiagram-v2
    [*] --> RECU : Creation de la demande (F1) + Facture (F8)
    RECU --> EN_COURS : Saisie du premier resultat par le technicien (F3)
    EN_COURS --> EN_COURS : Saisies / validations partielles (R1, R2)
    EN_COURS --> VALIDE : Validation du dernier resultat par le biologiste (F4)
    VALIDE --> REMIS : Remise officielle du compte rendu (R3 verifiee)
    REMIS --> [*]
```

### 6.2 Cycle de vie d'un `Resultat`

```mermaid
stateDiagram-v2
    [*] --> EN_ATTENTE : Initialisation lors de la demande (snapshot des bornes)
    EN_ATTENTE --> SAISI : Saisie technicien + controle R2 (NORMAL / BAS / ELEVE)
    SAISI --> SAISI : Correction autorisee avant validation
    SAISI --> VALIDE : Validation biologique + interpretation (F4)
    VALIDE --> [*] : Verrouille definitivement (Regle R1)
```
