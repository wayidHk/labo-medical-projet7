# Projet 7 — Gestion d'un laboratoire d'analyses médicales (LAME Libreville)

Application web Spring Boot 3 développée dans le cadre du module **Framework Java** (INPTIC – Licence 2 Génie Informatique).  
Elle informatise le cycle complet d'un laboratoire d'analyses médicales : accueil des patients, catalogue d'analyses avec valeurs de référence, saisie technique, signalement des valeurs anormales, validation biologique, édition du compte rendu (HTML & PDF), facturation et consultation patient (portail web + API REST).

---

## Prérequis

- **Java 17** ou supérieur (testé avec OpenJDK 21 LTS)
- **MySQL 8** (ou lancement immédiat en mode démonstration autonome avec H2)
- Maven Wrapper inclus (`mvnw` / `mvnw.cmd`)

---

## Installation et démarrage rapide

### Option A — Mode démonstration autonome (H2 en mémoire, une seule commande)

Aucune installation MySQL préalable requise ; les données de démonstration sont chargées automatiquement :

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Sur Linux/macOS :

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

Puis ouvrir `http://localhost:8080` dans un navigateur.

### Option B — Mode production / MySQL 8

1. Importer le script SQL complet (création de la base `labo_medical`, des tables et du jeu de données initial) :

```bash
mysql -u root -p < sql/labo_medical.sql
```

2. Définir les variables d'environnement de connexion (aucun mot de passe n'est stocké dans le dépôt) :

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/labo_medical?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Africa/Libreville"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="votre_mot_de_passe"
.\mvnw.cmd spring-boot:run
```

---

## Comptes de test (tous les rôles)

Tous les comptes de démonstration partagent le même mot de passe initial (stocké chiffré en **BCrypt** dans `sql/labo_medical.sql` et `DataInitializer.java`) : **`Labo2026!`**

| Rôle | Identifiant | Mot de passe | Périmètre principal |
| :--- | :--- | :--- | :--- |
| **Administrateur** | `admin` | `Labo2026!` | Accès global + gestion des comptes + journal |
| **Agent d'accueil** | `accueil` | `Labo2026!` | Patients, demandes d'analyses, facturation, remise des comptes rendus |
| **Technicien** | `technicien` | `Labo2026!` | Saisie des résultats techniques (`RECU` → `EN_COURS`) |
| **Biologiste** | `biologiste` | `Labo2026!` | Catalogue, valeurs de référence, validation biologique, journal |
| **Patient (E1)** | `patient1` | `Labo2026!` | Consultation en lecture seule des résultats validés (OBAME Jean-Luc) |
| **Patient (E1)** | `patient2` | `Labo2026!` | Consultation en lecture seule des résultats validés (NDONG Sylvie) |

---

## Fonctionnalités couvertes

### Fonctionnalités obligatoires (F1 à F8) & Règles métier (R1 à R3)
- **F1** : Enregistrement des patients (`PAT-YYYY-NNNN`) et des demandes d'analyses (`DEM-YYYY-NNNN`)
- **F2** : Catalogue des analyses avec plages de valeurs de référence selon sexe et tranche d'âge
- **F3** : Saisie des résultats par le technicien
- **F4** : Validation biologique individuelle ou groupée par le biologiste
- **F5 / R2** : Signalement automatique des valeurs hors plage (`ANORMAL` : `BAS` / `ELEVE`)
- **F6** : Édition du compte rendu imprimable (HTML + export PDF via OpenPDF)
- **F7** : Suivi d'état complet (`RECU` → `EN_COURS` → `VALIDE` → `REMIS`)
- **F8** : Facturation automatique (`FAC-YYYY-NNNN`), encaissement total ou partiel (Espèces, Airtel Money, Moov Money, Carte, CNAMGS) et reçu imprimable/PDF
- **R1** : Un résultat validé n'est plus modifiable
- **R3** : Le compte rendu ne peut être édité ni remis tant que tous les résultats ne sont pas validés

### Extensions facultatives (E1 & E2)
- **E1** : Espace patient web en lecture seule (`/espace-patient`)
- **E2** : API REST sécurisée (HTTP Basic) de consultation des résultats :
  - `GET /api/v1/resultats/mes-resultats`
  - `GET /api/v1/demandes/{reference}/resultats`
  - `GET /api/v1/patients/{codePatient}/resultats`
  - Collection Postman disponible dans [postman/LaboMedical_API_Collection.json](postman/LaboMedical_API_Collection.json)

---

## Tests automatisés

Exécuter la suite complète de tests unitaires (JUnit 5 + Mockito) et d'intégration (`@SpringBootTest` + `MockMvc`) :

```powershell
.\mvnw.cmd test
```
