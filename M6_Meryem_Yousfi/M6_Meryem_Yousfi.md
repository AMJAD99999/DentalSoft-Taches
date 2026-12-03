# Fiche M6 — Meryem Yousfi — Statistiques, charges, tableaux de bord et documentation

**Source :** dossier V2.0, chapitre 4 (M6) + annexe A.  
**Branche :** `feature/M6-pilotage-qualite`.  
**Statut au 19/11/2026 :** documentation et stratégie de tests maintenues ; le pilotage métier reste à coder (S3).

> **Correction :** les charges (BF-32) et les indicateurs (BF-33/34) appartiennent à **Meryem**, pas à Ali. Ali s'occupe des factures/paiements/caisse (M5).

## 1. Objectif vérifiable
Recettes 850 MAD, charges 200 MAD, solde 650 MAD, calculés depuis MySQL et non codés en dur dans l'interface ; le projet est installable sur un poste propre avec le seul README + les scripts SQL.

## 2. Besoins couverts
BF-32, BF-33, BF-34, BF-36 · BNF-03, BNF-05, BNF-07, BNF-08 · RG-12.

## 3. Tâches assignées

| Tâche | Contenu | Sprint | Priorité | Co-responsable |
|---|---|---|---|---|
| T17 | Requêtes des indicateurs de base | S3 | S | — |
| T18 | Charges du cabinet | S3 | S | — |
| T21 | Ordonnances / médicaments | S3 | S | Sami (M4) |
| T22 | Certificats médicaux | S3 | S | Sami (M4) |
| T23 | Profil et paramètres du cabinet | S4 | S | Amjad (M1) |
| T25 | Filtres / pagination sur listes | S4 | M | Omar (M2) |
| T26 | Tests droits et erreurs métiers | S4 | M | Tous |
| T27 | README, scripts, guide et vidéo | S4 | M | Tous |
| T28 | Stabilisation, revue et paquet final | Clôture | M | Tous |

## 4. Tickets S1

| Ticket | Tâche | Relecteur | Charge | Preuve |
|---|---|---|---|---|
| SB-05 | Écran de saisie et recherche patient (avec Omar) | Yassine | 6 h | Swing + rechargement |
| SB-08 | README et bilan sprint | Tous | 3 h | ✅ installation reproduite — en cours |

## 5. Fichiers à créer / modifier
- `src/main/resources/db/schema.sql` : table `charge` ; vues/requêtes `indicateurs`.
- `domain/Charge.java`, `domain/Indicateurs.java`, `domain/Periode.java`.
- `repository/api/ChargeRepo.java`, `repository/jdbc/ChargeRepoJdbc.java`, `DashboardRepo.java`.
- `service/impl/DashboardServiceImpl.java` : `recettes = paiements encaissés`, `solde = recettes − charges` (RG-12).
- `ui/view/DashboardPanel.java`, `ui/model/IndicateurTableModel.java`, `ui/view/ChargePanel.java`.
- `src/test/` : tests d'intégration contrôlés, scénarios de recette REC-01 à REC-10.
- `docs/` , `README.md`, `.github/workflows/ci.yml`, matrice de traçabilité `docs/07`.

## 6. Critères d'acceptation à prouver

| CA | Résultat attendu |
|---|---|
| CA-32 | Une charge de 200 réduit le solde, **pas** le total des factures. |
| CA-33 / CA-34 | RDV / patients / consultations / recettes / charges filtrés et recomptés **depuis MySQL**. |
| CA-36 | Filtres et pagination déterministes ; total cohérent. |
| REC-08 | Recettes 850, charges 200, solde **650**, après rechargement. |
| BNF-08 | Construction et lancement sur un second poste propres, sans modifier le code. |

## 7. Dépendances et relecture
- **Dépend de :** tous (elle consolide les livrables). Données de M5 (paiements) et M2 (patients).
- **Fournit à :** tous (README, CI, stratégie de tests).
- **Relecteurs :** Amjad, Omar, Sami.

## 8. ⚠️ Points d'arbitrage
- **Charte :** le PDF propose Navy `#152B3D` / Teal `#047E73` / fond `#F8FAFC` ; notre cahier impose `#673AB7` / `#03A9F4` / `#2E8B72` / `#C62828`. **Utiliser la charte du cahier** pour `DashboardPanel` et tous les écrans jusqu'à décision de l'encadrant.
- Aucune statistique ne doit être codée en dur dans l'UI (REC-08).
- Ne jamais committer `application-local.properties` ni de mot de passe réel (BNF-02/BNF-05).

## 9. Checklist avant PR
- [ ] `.\mvnw.cmd -B test` vert ; REC-08 rejoué sur base MySQL.
- [ ] Trois mesures de performance conservées (BNF-03).
- [ ] Installation sur poste vierge réussie avec README + scripts seuls.
- [ ] Matrice `docs/07` et rapport `docs/06` à jour (18 tests puis nouveaux tests).
- [ ] Aucun secret ni donnée réelle dans les livrables ; ZIP propre régénéré.

---

## 10. Sprint à venir et avancement pondéré (03/12/2026)

Cette section applique la méthode du professeur : chaque tâche a un **poids**, un **taux d'achèvement** et une **contribution** = poids × taux. La somme des poids vaut 100 %.

| Tâche vérifiable | Poids | Taux | Contribution |
|---|---:|---:|---:|
| Documentation et supports de coordination | 25 % | 60 % | 15 |
| Domaine statistiques / charges | 20 % | 5 % | 1 |
| Repository + requêtes agrégées | 25 % | 0 % | 0 |
| Services + DTO | 20 % | 0 % | 0 |
| Tableau de bord Swing | 10 % | 0 % | 0 |
| **Total** | **100 %** | — | **16.00 / 100** |

**Avancement réel du module : 16.0 %.**

### Objectifs du sprint à venir

Coder les indicateurs et charges depuis MySQL, construire le tableau de bord, consolider les supports et les tests croisés. Cible 45 %.

### Travail restant, dépendances et risques

Reste les agrégats et le dashboard. Dépend des données de M2 à M5. Risque : dashboard vide tant que les modules métier ne produisent pas de données.

> Mise à jour du 3 décembre 2026. Les preuves (commits, tests, CI) restent dans `ETAT_AVANCEMENT.md` et dans le rapport d'intégration `docs/10_Rapport_integration.md`.
