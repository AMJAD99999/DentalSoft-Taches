# Fiche M4 — Sami Zinbi — Consultations, actes et interventions

**Source :** dossier V2.0, chapitre 4 (M4) + annexe A.  
**Branche :** `feature/M4-clinique`.  
**Statut au 19/11/2026 :** à démarrer (S2). Prérequis : patient (M2) et RDV (M3).

> **Correction :** l'ancienne répartition attribuait la facturation à Sami. C'est **Ali (M5)** qui s'en charge désormais, conformément au PDF.

## 1. Objectif vérifiable
Un RDV validé donne au plus une consultation ; les actes et interventions conservent le tarif appliqué au moment de l'acte, même si le catalogue change ensuite ; les documents cliniques ne sont accessibles qu'aux rôles autorisés.

## 2. Besoins couverts
BF-12, BF-14, BF-20, BF-21, BF-22, BF-23, BF-24, BF-25, BF-26, BF-27 · RG-06, RG-07, RG-11.

## 3. Tâches assignées

| Tâche | Contenu | Sprint | Priorité | Co-responsable |
|---|---|---|---|---|
| T11 | Dossier clinique autorisé par rôle | S2 | M | — |
| T12 | DAO consultations liées au dossier/RDV | S2 | M | — |
| T13 | Actes et interventions avec prix figés | S2 | M | — |
| T19 | Antécédents et indisponibilités | S3 | S | Yassine (M3) |
| T21 | Ordonnances / médicaments | S3 | S | Meryem (M6) |
| T22 | Certificats médicaux | S3 | S | Meryem (M6) |

## 4. Tickets S1 (appui)
| Ticket | Tâche | Relecteur | Charge | Preuve |
|---|---|---|---|---|
| SB-06 | Contrôle DTO selon rôle | Amjad | 3 h | notes masquées côté requête |

## 5. Fichiers à créer / modifier
- `src/main/resources/db/schema.sql` : `consultation`, `intervention`, `acte`, `medicament`, `ordonnance`, `prescription`, `certificat`, `dossier_antecedent`.
- `domain/Consultation.java`, `Intervention.java`, `Acte.java`, `Medicament.java`, `Ordonnance.java`, `Certificat.java`, `Antecedent.java`.
- `dto/ConsultationDto.java`, `dto/DossierCliniqueDto.java` : **masquer les notes au rôle secrétaire dans le service/DAO**.
- `repository/api/ConsultationRepo.java`, `repository/jdbc/ConsultationRepoJdbc.java`, `InterventionRepo.java`.
- `service/impl/ConsultationServiceImpl.java` : `requireAnyRole(MEDECIN)` via `AuthorizationService`.
- `ui/view/DossierPanel.java`, `ui/view/ConsultationPanel.java`, `ui/model/ConsultationTableModel.java`.
- `domain/Montant.java` ou `BigDecimal` pour les tarifs (RG-08).

## 6. Critères d'acceptation à prouver

| CA | Résultat attendu |
|---|---|
| CA-12 / CA-14 | Notes cliniques invisibles pour la secrétaire, même par une requête directe au service (REC-03). |
| CA-20 / CA-21 | Un RDV → **au plus une** consultation ; une consultation validée est verrouillée. |
| CA-22 / CA-23 / CA-24 | Acte, quantité, tarif appliqué et dent conservés ; modifier le tarif catalogue ne réécrit pas l'historique (REC-06). |
| CA-25 | Seuls les médicaments actifs sont sélectionnables. |
| CA-26 | Ordonnance refusée sans prescription valide. |
| CA-27 | Certificat : date de fin ≥ date de début ; médecin/patient/motif cohérents. |

## 7. Dépendances et relecture
- **Dépend de :** M2 (dossier), M3 (RDV), M1 (rôles).
- **Fournit à :** M5 (consultation validée → facture), M6 (indicateurs consultations).
- **Relecteurs :** Amjad (SB-06), Yassine, Meryem (T21/T22).

## 8. ⚠️ Points d'arbitrage
- **PV-04 :** ne pas imposer `UNIQUE(medecin_id)` sur `dossier_medical`.
- **Charte :** `#673AB7` (cahier), pas Navy/Teal (PDF) tant que l'encadrant n'a pas tranché.

## 9. Checklist avant PR
- [ ] `.\mvnw.cmd -B test` vert.
- [ ] Test : tarif catalogue modifié → total historique inchangé.
- [ ] Test : secrétaire ne reçoit aucune note via le service (REC-03).
- [ ] Test : ordonnance vide refusée ; certificat à dates inversées refusé.
- [ ] Relecture tracée dans `docs/02`.

---

## 10. Sprint à venir et avancement pondéré (03/12/2026)

Cette section applique la méthode du professeur : chaque tâche a un **poids**, un **taux d'achèvement** et une **contribution** = poids × taux. La somme des poids vaut 100 %.

| Tâche vérifiable | Poids | Taux | Contribution |
|---|---:|---:|---:|
| Domaine consultation / acte / intervention | 20 % | 10 % | 2 |
| Repositories + SQL (dossier, actes) | 30 % | 0 % | 0 |
| Services + prix figés + autorisations | 25 % | 0 % | 0 |
| DTO + contrôleur + vues cliniques | 20 % | 0 % | 0 |
| Tests + documents | 5 % | 0 % | 0 |
| **Total** | **100 %** | — | **2.00 / 100** |

**Avancement réel du module : 2.0 %.**

### Objectifs du sprint à venir

Créer le domaine clinique, les repositories, le service avec prix figés et contrôle des rôles, les DTO et les vues. Cible 40 %.

### Travail restant, dépendances et risques

Tout le module reste à coder. Dépend de M2 (dossier) et M3 (RDV). Risque : tarif modifié après l'acte et droits des documents.

> Mise à jour du 3 décembre 2026. Les preuves (commits, tests, CI) restent dans `ETAT_AVANCEMENT.md` et dans le rapport d'intégration `docs/10_Rapport_integration.md`.
