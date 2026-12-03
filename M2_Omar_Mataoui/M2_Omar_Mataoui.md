# Fiche M2 — Omar Mataoui — Patients, dossier unique, recherche et archivage

**Source :** dossier V2.0, chapitre 4 (M2) + annexe A.  
**Branche :** `feature/M2-patient-dossier`.  
**Statut au 19/11/2026 :** entité `Patient` et repos mémoire présents dans le socle ; à relier au SQL et à la transaction.

## 1. Objectif vérifiable
Un utilisateur autorisé crée un patient **et** son dossier en une seule transaction, recherche un patient, et archive un patient sans suppression physique ; après redémarrage, les données sont retrouvées depuis MySQL.

## 2. Besoins couverts
BF-08, BF-09, BF-10, BF-11, BF-13 · RG-01 (dossier unique), RG-04 (archivage), RG-13 (données fictives).

## 3. Tâches assignées

| Tâche | Contenu | Sprint | Priorité | Co-responsable |
|---|---|---|---|---|
| T02 | Configurer MySQL, scripts et données fictives | S1 | M | Amjad (M1) |
| T05 | Coder `Patient` et `PatientDAO` | S1 | M | — |
| T06 | Créer patient + dossier dans une transaction | S1 | M | — |
| T07 | UI patient : ajout, édition, archivage | S1 | M | — |
| T25 | Filtres / pagination sur listes | S4 | M | Meryem (M6) |

## 4. Tickets S1

| Ticket | Tâche | Relecteur | Charge | Preuve |
|---|---|---|---|---|
| SB-03 | Créer script patient/dossier | Ali | 4 h | FK et contraintes UQ vérifiées |
| SB-04 | Service création patient atomique | Amjad | 6 h | rollback simulé et testé |
| SB-05 | Écran de saisie et recherche patient (avec Meryem) | Yassine | 6 h | Swing + rechargement après redémarrage |

## 5. Fichiers à créer / modifier
- `src/main/resources/db/schema.sql` : `patient`, `dossier_medical` (FK + unicité dossier). ⚠️ PV-04 : ne pas imposer `UNIQUE(medecin_id)` sans validation.
- `src/main/resources/db/seed.sql` : jeux d'essai **fictifs** uniquement.
- `domain/Patient.java`, `domain/DossierMedical.java` (statut ARCHIVE).
- `repository/api/PatientRepo.java`, `repository/jdbc/PatientRepoJdbc.java`, `repository/api/DossierRepo.java`, `repository/jdbc/DossierRepoJdbc.java`.
- `service/api/PatientService.java`, `service/impl/PatientServiceImpl.java` : `creerAvecDossier()` avec transaction JDBC (`setAutoCommit(false)`, commit/rollback).
- `dto/PatientDto.java` : **sans champ clinique** pour la secrétaire (recette REC-03).
- `ui/view/PatientPanel.java`, `ui/model/PatientTableModel.java`.
- `config/ApplicationContext.java` : enregistrer le DAO patient selon `repository.mode`.

## 6. Critères d'acceptation à prouver

| CA | Résultat attendu |
|---|---|
| CA-08 / CA-09 / CA-10 | Ajout, édition et recherche patient fonctionnels après rechargement. |
| CA-11 | Exactement **un** dossier créé avec le patient ; si l'insert du dossier échoue, aucun patient partiel (rollback). |
| CA-13 | Antécédents/notes absents du DTO secrétaire, côté service **et** DAO. |
| RG-04 | Patient archivé conservé ; aucun nouveau RDV possible. |

## 7. Dépendances et relecture
- **Dépend de :** M1 (configuration JDBC, rôles), M4 (actes/tarifs plus tard).
- **Fournit à :** M3 (patient pour RDV), M4 (dossier clinique), M5 (facture), M6 (indicateurs).
- **Relecteurs :** Ali (SB-03), Amjad (SB-04), Yassine (SB-05).

## 8. ⚠️ Points d'arbitrage
- **PV-04 :** contrainte `UNIQUE` sur `dossier_medical.medecin_id` du guide paraît trop restrictive → ne pas l'imposer sans décision.
- **Charte :** utiliser `#673AB7` / `#03A9F4` (cahier), pas le Navy/Teal du PDF, tant que l'encadrant n'a pas tranché.

## 9. Checklist avant PR
- [ ] `.\mvnw.cmd -B test` vert.
- [ ] Test de rollback : simulation d'échec du dossier → 0 patient ajouté.
- [ ] Test de rechargement : patient retrouvé après nouvel appel du contexte.
- [ ] Schema et seed réexécutables sur base vierge.
- [ ] Relecture effective ( Ali / Amjad / Yassine) tracée dans `docs/02`.

---

## 10. Sprint à venir et avancement pondéré (03/12/2026)

Cette section applique la méthode du professeur : chaque tâche a un **poids**, un **taux d'achèvement** et une **contribution** = poids × taux. La somme des poids vaut 100 %.

| Tâche vérifiable | Poids | Taux | Contribution |
|---|---:|---:|---:|
| Domaine patient + dossier + antécédents | 20 % | 40 % | 8 |
| Repositories + SQL (patient, dossier) | 25 % | 30 % | 7.5 |
| Services + validation + transaction | 25 % | 25 % | 6.25 |
| DTO + contrôleur + vues Swing | 25 % | 10 % | 2.5 |
| Tests + documentation | 5 % | 20 % | 1 |
| **Total** | **100 %** | — | **25.25 / 100** |

**Avancement réel du module : 25.2 %.**

### Objectifs du sprint à venir

Porter les cas d'utilisation Patient du professeur : modèle complet, `PatientFormValidator`, inscription patient + dossier + antécédents en une transaction, DTO, contrôleur, vues Swing. Cible 65 %.

### Travail restant, dépendances et risques

Reste le cœur du module. Dépend de M1 (configuration) et du référentiel fourni. Risque : divergence entre le `Patient` simplifié actuel et le modèle du professeur.

> Mise à jour du 3 décembre 2026. Les preuves (commits, tests, CI) restent dans `ETAT_AVANCEMENT.md` et dans le rapport d'intégration `docs/10_Rapport_integration.md`.
