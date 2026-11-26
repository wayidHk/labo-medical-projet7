# Rapport de Projet — Thème 7 : Gestion d'un laboratoire d'analyses médicales

**Établissement :** INPTIC – Licence 2 Génie Informatique  
**Module :** Framework Java – Spring Framework / Spring Boot  
**Enseignant :** M. ROGUET DE NDONG Clive Lybeyrt  
**Année académique :** 2025 – 2026  

---

## 1. Introduction : contexte, problématique, objectifs

### 1.1 Contexte
Dans de nombreux laboratoires d'analyses médicales de proximité à Libreville (Gabon), le suivi des dossiers patients, la transcription des résultats sur des registres papier et la remise des comptes rendus manuscrits restent encore manuels. Le **Laboratoire d'Analyses Médicales de l'Estuaire (LAME)**, structure fictive servant de cadre à ce projet, est confronté à ces limites au quotidien.

### 1.2 Problématique
La gestion manuscrite entraîne des risques majeurs :
- Erreurs de transcription lors du recopiage des résultats mesurés sur automate vers les fiches papier ;
- Oubli ou détection tardive des valeurs biologiques hors normes (hyperglycémie, anémie, syndrome inflammatoire) ;
- Absence de traçabilité sur qui a saisi, modifié ou validé un résultat ;
- Retards dans la remise des comptes rendus et difficultés de suivi des paiements partiels ou assurés (CNAMGS, Mobile Money).

### 1.3 Objectifs
L'application web réalisée sous **Spring Boot 3** vise à informatiser l'ensemble du cycle de vie d'une demande d'analyse, depuis l'enregistrement du patient à l'accueil jusqu'à la remise officielle du compte rendu validé (HTML imprimable, PDF, portail patient web et API REST).

---

## 2. Analyse des besoins : acteurs, fonctionnalités, règles de gestion

### 2.1 Acteurs et rôles
| Rôle Spring Security | Acteur métier | Responsabilités principales |
| :--- | :--- | :--- |
| `ROLE_ADMIN` | Administrateur | Gestion des comptes utilisateurs, accès complet, supervision et journal d'audit |
| `ROLE_ACCUEIL` | Agent d'accueil | Enregistrement des patients, création des demandes d'analyses, facturation, remise des comptes rendus |
| `ROLE_TECHNICIEN` | Technicien de laboratoire | Consultation des demandes en attente (`RECU`, `EN_COURS`), saisie des résultats techniques |
| `ROLE_BIOLOGISTE` | Biologiste | Gestion du catalogue et des valeurs de référence, validation biologique, interprétation, consultation du journal |
| `ROLE_PATIENT` | Patient | Consultation en lecture seule de ses résultats validés (portail web **E1** et API REST **E2**) |

### 2.2 Fonctionnalités obligatoires, socle commun et extensions
- **F1 à F8** : Enregistrement patients/demandes, catalogue d'analyses et valeurs de référence, saisie technicien, validation biologiste, signalement automatique des valeurs anormales, édition compte rendu (HTML & PDF), suivi d'état (`RECU` → `EN_COURS` → `VALIDE` → `REMIS`), facturation et encaissements partiels/totaux.
- **Socle commun (S1 à S8)** : Sécurité par rôles et BCrypt (`S1`), CRUD complet avec confirmation modale avant suppression (`S2`), recherche, tri et pagination sur les listes principales (`S3`), validation Bean Validation avec messages en français (`S4`), gestion centralisée `@ControllerAdvice` / `@RestControllerAdvice` et pages d'erreur personnalisées (`S5`), transactions `@Transactional` sur les opérations sensibles (`S6`), tableau de bord KPI (`S7`), journalisation complète qui/quoi/quand (`S8`).
- **Extensions facultatives réalisées** :
  - **E1** : Espace patient en lecture seule (`/espace-patient`).
  - **E2** : API REST sécurisée (`/api/v1/resultats/mes-resultats`, `/api/v1/demandes/{reference}/resultats`, `/api/v1/patients/{codePatient}/resultats`).

### 2.3 Règles de gestion
- **R1** : Un résultat validé par le biologiste est verrouillé et n'est plus modifiable.
- **R2** : Toute valeur numérique située en dehors de la plage `[borneMinSnapshot, borneMaxSnapshot]` est automatiquement marquée `anormal = true` avec un niveau d'alerte (`BAS` ou `ELEVE`).
- **R3** : Le compte rendu officiel (édition HTML/PDF et passage au statut `REMIS`) est bloqué tant que tous les résultats de la demande ne sont pas validés.

---

## 3. Conception : MCD, modèle relationnel, diagrammes UML

> Le dossier complet de conception (MCD Merise avec justification des cardinalités, MLD, cas d'utilisation, diagramme de classes complet, diagramme de séquence et états-transitions) est également disponible séparément dans [CONCEPTION_MCD_DIAGRAMMES.md](CONCEPTION_MCD_DIAGRAMMES.md) et en version visualisable/imprimable dans [diagrammes.html](diagrammes.html).

### 3.1 Modèle Conceptuel de Données (MCD — Merise)

```mermaid
flowchart TD
    E_USER["UTILISATEUR (id, username, nom_complet, email, role, actif)"]
    E_PAT["PATIENT (id, code_patient, nom, prenom, date_naissance, sexe, telephone)"]
    E_DEM["DEMANDE_ANALYSE (id, reference, date_demande, prescripteur, statut)"]
    E_RES["RESULTAT (id, valeur_numerique, unite, anormal, niveau_alerte, valide)"]
    E_ANA["ANALYSE (id, code, libelle, categorie, tarif, delai_heures)"]
    E_VREF["VALEUR_REFERENCE (id, parametre, unite, sexe_applicable, borne_min, borne_max)"]
    E_FAC["FACTURE (id, numero, montant_total, montant_paye, statut_paiement)"]
    E_JRN["JOURNAL_ACTION (id, utilisateur, action, entite, date_action)"]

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

### 3.2 Modèle Entité-Association détaillé et Modèle Relationnel (MLD)

```mermaid
erDiagram
    UTILISATEUR {
        bigint id PK
        varchar username UK
        varchar mot_de_passe
        varchar nom_complet
        varchar email UK
        varchar role
        boolean actif
    }
    PATIENT {
        bigint id PK
        varchar code_patient UK
        varchar nom
        varchar prenom
        date date_naissance
        varchar sexe
        varchar telephone
        bigint utilisateur_id FK
    }
    ANALYSE {
        bigint id PK
        varchar code UK
        varchar libelle
        varchar categorie
        decimal tarif
        int delai_heures
        boolean actif
    }
    VALEUR_REFERENCE {
        bigint id PK
        bigint analyse_id FK
        varchar parametre
        varchar unite
        varchar sexe_applicable
        int age_min
        int age_max
        decimal borne_min
        decimal borne_max
    }
    DEMANDE_ANALYSE {
        bigint id PK
        varchar reference UK
        bigint patient_id FK
        datetime date_demande
        varchar statut
        varchar cree_par
    }
    RESULTAT {
        bigint id PK
        bigint demande_analyse_id FK
        bigint analyse_id FK
        bigint valeur_reference_id FK
        decimal valeur_numerique
        decimal borne_min_snapshot
        decimal borne_max_snapshot
        boolean anormal
        varchar niveau_alerte
        boolean valide
    }
    FACTURE {
        bigint id PK
        varchar numero UK
        bigint demande_analyse_id FK
        decimal montant_total
        decimal montant_paye
        varchar statut_paiement
        varchar mode_paiement
    }
    JOURNAL_ACTION {
        bigint id PK
        varchar utilisateur
        varchar action
        varchar entite
        bigint entite_id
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

Les tables sont nommées en `snake_case` conformément à l'Annexe D :
- `utilisateurs(id, username, mot_de_passe, nom_complet, email, role, actif, date_creation)`
- `patients(id, code_patient, nom, prenom, date_naissance, sexe, telephone, email, adresse, #utilisateur_id, date_creation)`
- `analyses(id, code, libelle, categorie, tarif, delai_heures, description, actif)`
- `valeurs_reference(id, #analyse_id, parametre, unite, sexe_applicable, age_min, age_max, borne_min, borne_max, commentaire)`
- `demandes_analyse(id, reference, #patient_id, date_demande, medecin_prescripteur, observations, statut, cree_par, date_validation, date_remise)`
- `resultats(id, #demande_analyse_id, #analyse_id, #valeur_reference_id, valeur_numerique, valeur_texte, unite, borne_min_snapshot, borne_max_snapshot, anormal, niveau_alerte, valide, commentaire_technique, interpretation_biologiste, saisi_par, date_saisie, valide_par, date_validation)`
- `factures(id, numero, #demande_analyse_id, date_emission, montant_total, montant_paye, statut_paiement, mode_paiement, date_paiement, observations)`
- `journal_actions(id, utilisateur, action, entite, entite_id, details, date_action)`

### 3.3 Diagramme de cas d'utilisation

```mermaid
flowchart LR
    ACC["Agent d'accueil"]
    TECH["Technicien"]
    BIO["Biologiste"]
    PAT["Patient"]
    ADM["Administrateur"]

    subgraph SYS["Systeme LAME Libreville"]
        UC_AUTH(["S1 : S'authentifier"])
        UC_DASH(["S7 : Tableau de bord KPI"])
        UC_PAT(["F1 : Gerer les patients"])
        UC_DEM(["F1/F7 : Enregistrer et suivre demandes"])
        UC_FAC(["F8 : Facturer et encaisser"])
        UC_CAT(["F2 : Gerer catalogue et references"])
        UC_SAISIE(["F3 : Saisir resultats"])
        UC_ANORM(["F5/R2 : Signaler valeur anormale"])
        UC_VAL(["F4/R1 : Valider resultats"])
        UC_REM(["F6/R3 : Editer et remettre compte rendu"])
        UC_PDF(["Exporter PDF"])
        UC_PORTAIL(["E1 : Consulter resultats valides"])
        UC_API(["E2 : API REST resultats"])
        UC_JRN(["S8 : Consulter journal"])
        UC_USERS(["Gerer comptes utilisateurs"])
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

### 3.4 Diagramme de classes UML complet

```mermaid
classDiagram
    class Utilisateur {
        -Long id
        -String username
        -String motDePasse
        -String nomComplet
        -String email
        -Role role
        -boolean actif
    }
    class Patient {
        -Long id
        -String codePatient
        -String nom
        -String prenom
        -LocalDate dateNaissance
        -Sexe sexe
        -String telephone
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
    }
    class DemandeAnalyse {
        -Long id
        -String reference
        -LocalDateTime dateDemande
        -StatutDemande statut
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
        +isSaisi() boolean
    }
    class Facture {
        -Long id
        -String numero
        -BigDecimal montantTotal
        -BigDecimal montantPaye
        -StatutPaiement statutPaiement
        -ModePaiement modePaiement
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
```

### 3.5 Diagramme d'états-transitions de la demande (F7)

```mermaid
stateDiagram-v2
    [*] --> RECU : Creation de la demande (F1) + Facture (F8)
    RECU --> EN_COURS : Saisie du premier resultat par le technicien (F3)
    EN_COURS --> EN_COURS : Saisies / validations partielles (R1, R2)
    EN_COURS --> VALIDE : Validation du dernier resultat par le biologiste (F4)
    VALIDE --> REMIS : Remise officielle du compte rendu (R3 verifiee)
    REMIS --> [*]
```

---

## 4. Réalisation : architecture, technologies et extraits de code

### 4.1 Architecture en couches et technologies
- **Langage & Framework** : Java 17+, Spring Boot 3.3.0 (Web, Data JPA, Security 6, Validation, Thymeleaf).
- **Base de données** : MySQL 8 (`sql/labo_medical.sql`) et profil autonome `demo` sous H2 en mode MySQL.
- **Interface & PDF** : Thymeleaf + Bootstrap 5, OpenPDF (`1.3.39`) pour les comptes rendus et reçus PDF.
- **Organisation des packages (`com.inptic.labomedical`)** : `config`, `entity` (+ `enums`), `repository`, `dto` (+ `api`), `exception`, `service`, `controller` (+ `api`). Aucune logique métier n'est présente dans les contrôleurs.

### 4.2 Extraits de code commentés

**Application des règles R1 et R2 dans `ResultatService` :**
```java
if (resultat.isValide()) {
    throw new BusinessRuleException("Règle R1 : le résultat de l'analyse '"
            + resultat.getAnalyse().getLibelle() + "' est déjà validé et n'est plus modifiable.");
}
// ...
evaluerConformite(resultat); // R2 : compare valeurNumerique à borneMinSnapshot / borneMaxSnapshot
```

**Application de la règle R3 dans `DemandeAnalyseService` :**
```java
if (!demande.isTousResultatsValides()) {
    throw new BusinessRuleException(
        "Règle R3 : le compte rendu ne peut être remis que si tous les résultats sont validés par un biologiste.");
}
demande.setStatut(StatutDemande.REMIS);
demande.setDateRemise(LocalDateTime.now());
```

---

## 5. Tests : scénarios testés et résultats

Les tests automatisés combinent des tests unitaires isolés (JUnit 5 + Mockito) sur la couche service et des tests d'intégration Spring Boot (`MockMvc` + Spring Security) :
**Résultat global (`mvn clean test`) :** 20 tests exécutés, 0 échec, 0 erreur, 0 ignoré (`BUILD SUCCESS`).

- `ResultatServiceTest` (6 cas) : verrouillage R1 après validation, détection `BAS` / `ELEVE` / `NORMAL` (R2), refus de validation sans saisie, passage automatique de la demande à `VALIDE` lorsque le dernier résultat est validé.
- `DemandeAnalyseServiceTest` (3 cas) : création atomique demande + résultats + facture, refus de remise si un résultat n'est pas validé (R3), remise effective quand tous les résultats sont validés.
- `FactureServiceTest` (3 cas) : paiement partiel (`PARTIELLE`), paiement intégral (`PAYEE`), refus de dépassement du reste à payer.
- `PatientServiceTest` (3 cas) : génération du code `PAT-YYYY-NNNN` et journalisation, erreur `ResourceNotFoundException`, blocage de suppression si demandes existantes.
- `LaboMedicalIntegrationTest` (5 cas) : accès public `/login`, redirection anonyme vers `/login`, contrôle d'accès `403` par rôle (`PATIENT`, `TECHNICIEN`, `BIOLOGISTE`), API REST `401` sans authentification, `200` avec filtrage des résultats validés pour le patient connecté et `403` sur la demande d'un autre patient.

---

## 6. Difficultés rencontrées et solutions apportées

1. **Coexistence de deux modes d'authentification (Web formulaire + API REST Basic Auth)** : résolue en définissant deux `SecurityFilterChain` ordonnées dans `SecurityConfig` (`@Order(1)` pour `/api/**` en HTTP Basic sans redirection vers `/login`, et `@Order(2)` pour les pages Thymeleaf avec `formLogin`).
2. **Séparation des erreurs HTML vs JSON** : résolue par deux gestionnaires d'exceptions dédiés : `ApiExceptionHandler` (`@RestControllerAdvice` ciblant le package `controller.api` avec priorité maximale) et `GlobalExceptionHandler` (`@ControllerAdvice` pour les vues d'erreur HTML).
3. **Évolution des valeurs de référence** : pour préserver l'historique médical d'un ancien compte rendu si le catalogue change, les bornes min/max et l'unité applicables au moment de la demande sont copiées (`borneMinSnapshot`, `borneMaxSnapshot`) sur l'entité `Resultat`.

---

## 7. Conclusion et perspectives

Le projet répond intégralement au cahier des charges du **Thème 7** ainsi qu'au socle commun et aux deux extensions facultatives (**E1** et **E2**). La séparation stricte en couches, la couverture par tests unitaires et d'intégration et l'utilisation rigoureuse de Git garantissent la maintenabilité de l'application.

**Perspectives d'évolution :**
- Intégration d'un protocole HL7/ASTM pour l'import direct des mesures depuis les automates de laboratoire ;
- Envoi automatique de notifications SMS/e-mail au patient dès que le statut passe à `VALIDE`.

---

## 8. Annexes

- **Script SQL MySQL 8** : [sql/labo_medical.sql](../sql/labo_medical.sql)
- **Collection Postman (E2)** : [postman/LaboMedical_API_Collection.json](../postman/LaboMedical_API_Collection.json)
- **Comptes de démonstration** : détaillés dans [README.md](../README.md) (`admin`, `accueil`, `technicien`, `biologiste`, `patient1`, `patient2`).
- **Répartition des tâches** : projet réalisé individuellement (100 % des modules : conception, backend, sécurité, vues Thymeleaf, API REST, tests et documentation).
