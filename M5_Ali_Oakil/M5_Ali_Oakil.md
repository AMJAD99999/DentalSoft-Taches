# Fiche M5 — Ali Oakil — Factures, paiements et caisse

**Source :** dossier V2.0, chapitre 4 (M5) + annexe A.  
**Branche :** `feature/M5-facturation-caisse`.  
**Statut au 19/11/2026 :** à démarrer (S3). Prérequis : consultation validée de M4.

> **Correction :** l'ancienne répartition attribuait la facturation à Sami et les ordonnances à Ali. C'est désormais **Ali = facturation/caisse** et **Sami = consultations/documents cliniques**, conformément au PDF.

## 1. Objectif vérifiable
Actes de 400 + 450 MAD → facture de 850 MAD sans ressaisie ; deux paiements de 300 et 550 soldent la facture ; un troisième paiement est refusé ; le montant reste figé même si les tarifs catalogue changent ensuite.

## 2. Besoins couverts
BF-28, BF-29, BF-30, BF-31, BF-35 · RG-08, RG-09, RG-10, RG-12.

## 3. Tâches assignées

| Tâche | Contenu | Sprint | Priorité | Co-responsable |
|---|---|---|---|---|
| T14 | Générer et valider une facture unique ⚠️ | S3 | M | — |
| T15 | Paiements partiels / idempotence | S3 | M | — |
| T16 | Vue caisse et situation financière ⚠️ | S3 | M | — |
| T24 | Prévisualiser / imprimer documents | S4 | S | Sami (M4) |

## 4. Tickets S1 (appui)
| Ticket | Tâche | Relecteur | Charge | Preuve |
|---|---|---|---|---|
| SB-07 | Jeu de données et tests intégrés (avec Yassine) | Meryem | 4 h | scénario bout en bout |

## 5. Fichiers à créer / modifier
- `src/main/resources/db/schema.sql` : `facture`, `ligne_facture`, `paiement` ; `DECIMAL(12,2)` ; `UQ(consultation_id)` ; référence unique paiement.
- `domain/Facture.java`, `LigneFacture.java`, `Paiement.java` : **`BigDecimal` partout**, jamais `double`.
- `repository/api/FactureRepo.java`, `repository/jdbc/FactureRepoJdbc.java`, `PaiementRepo.java` / `PaiementRepoJdbc.java`.
- `service/impl/FacturationServiceImpl.java` : génération depuis consultation validée, gel du total à la validation.
- `service/impl/CaisseServiceImpl.java` : `payer()` avec `montant > 0`, `montant <= reste`, référence unique (idempotence).
- `ui/view/CaissePanel.java`, `ui/model/FactureTableModel.java`.
- `src/test/java/ma/dentalsoft/FacturationTest.java` : 850 / 300+550 / 3e paiement refusé ; REC-07.

## 6. Critères d'acceptation à prouver

| CA | Résultat attendu |
|---|---|
| CA-28 | Actes 400 + 450 → total **850 MAD**, sans ressaisie. |
| CA-29 | Total figé malgré changement ultérieur des tarifs catalogue. |
| CA-30 | Paiements 300 + 550 soldent 850 ; un troisième est refusé. |
| CA-31 | Reste 550 après paiement 300 sur 850, y compris après rechargement. |
| CA-35 | Aperçu/impression sans effet de bord (aucune facture/paiement créé). |

## 7. Dépendances et relecture
- **Dépend de :** M4 (consultation validée), M1 (autorisations), M6 (charges pour solde).
- **Fournit à :** M6 (recettes pour indicateurs).
- **Relecteurs :** Meryem, Yassine (SB-07), Sami (T24).

## 8. ⚠️ Points d'arbitrage — IMPORTANT
- **PV-02 / RG-02 :** la matrice du PDF met « N » pour le médecin sur « créer/valider facture » et « enregistrer paiement », alors que RG-02 fait hériter le médecin de la secrétaire. **Ne pas accorder l'écriture financière au médecin avant décision de l'encadrant.** Écrire le contrôle dans le service (`AuthorizationService.requireAnyRole`) pour pouvoir le changer sans toucher à la vue.
- **PV-06 :** une consultation validée = au plus une facture, même annulée (UQ + traitement de l'annulation à préciser).
- **PV-07 :** impression PDF réelle ou aperçu Swing ? Choisir le minimum démontrable après validation.

## 9. Checklist avant PR
- [ ] `.\mvnw.cmd -B test` vert, REC-07 rejoué par Meryem.
- [ ] Aucun `double` pour l'argent ; `DECIMAL(12,2)` en SQL.
- [ ] Troisième paiement refusé avec « Le montant dépasse le reste à payer. ».
- [ ] Contrôle financier centralisé côté service, conforme à la décision PV-02.
- [ ] Preuve tracée dans `docs/02` et `docs/07`.

---

## 10. Sprint à venir et avancement pondéré (03/12/2026)

Cette section applique la méthode du professeur : chaque tâche a un **poids**, un **taux d'achèvement** et une **contribution** = poids × taux. La somme des poids vaut 100 %.

| Tâche vérifiable | Poids | Taux | Contribution |
|---|---:|---:|---:|
| Domaine facture / paiement / caisse | 20 % | 10 % | 2 |
| Repositories + SQL (facture, paiement) | 30 % | 0 % | 0 |
| Services + calcul du reste + idempotence | 25 % | 0 % | 0 |
| DTO + contrôleur + vue caisse | 20 % | 0 % | 0 |
| Tests + impression | 5 % | 0 % | 0 |
| **Total** | **100 %** | — | **2.00 / 100** |

**Avancement réel du module : 2.0 %.**

### Objectifs du sprint à venir

Créer facture/paiement/caisse, calcul du reste et idempotence des paiements, DTO et vue caisse. Cible 40 %, sous réserve de PV-02.

### Travail restant, dépendances et risques

Tout le module reste à coder. Dépend de M4 (actes) et de l'arbitrage PV-02. Risque : arrondis `BigDecimal` et double paiement.

> Mise à jour du 3 décembre 2026. Les preuves (commits, tests, CI) restent dans `ETAT_AVANCEMENT.md` et dans le rapport d'intégration `docs/10_Rapport_integration.md`.
