# Fiche M3 — Yassine Taimi — Agenda, rendez-vous et contrôle des conflits

**Source :** dossier V2.0, chapitre 4 (M3) + annexe A.  
**Branche :** `feature/M3-agenda-rdv`.  
**Statut au 19/11/2026 :** à démarrer (S2). Prérequis : patients de M2.

## 1. Objectif vérifiable
Deux tentatives simultanées sur le même créneau d'un même médecin ne produisent qu'un seul RDV ; l'agenda est filtré par médecin et par date ; la file d'attente des arrivées évolue de `ARRIVE` vers `EN_COURS` de façon stable.

## 2. Besoins couverts
BF-15, BF-16, BF-17, BF-18, BF-19 · RG-05 (chevauchement), RG-06 (RDV ↔ consultation).

## 3. Tâches assignées

| Tâche | Contenu | Sprint | Priorité | Co-responsable |
|---|---|---|---|---|
| T08 | Coder le modèle RDV et la contrainte calendrier | S2 | M | — |
| T09 | Service RDV + contrôle de conflit | S2 | M | — |
| T10 | Agenda Swing filtré par médecin/date | S2 | M | — |
| T19 | Antécédents et indisponibilités | S3 | S | Sami (M4) |
| T20 | File d'attente des arrivées | S3 | S | — |

## 4. Tickets S1 (appui)
| Ticket | Tâche | Relecteur | Charge | Preuve |
|---|---|---|---|---|
| SB-07 | Jeu de données et tests intégrés (avec Ali) | Meryem | 4 h | scénario bout en bout |

## 5. Fichiers à créer / modifier
- `src/main/resources/db/schema.sql` : table `rdv` (FK patient/médecin, `debut < fin`, index sur `medecin_id, debut, fin`), `indisponibilite`, `file_attente`.
- `domain/Rdv.java`, `domain/Indisponibilite.java`, `domain/EtatRdv.java`, `domain/EtatFile.java`.
- `dto/RdvDto.java` avec contrôle rôle (secrétaire vs médecin).
- `repository/api/RdvRepo.java`, `repository/jdbc/RdvRepoJdbc.java` : requête de chevauchement `debut < newFin AND fin > newDebut`.
- `service/api/RdvService.java`, `service/impl/RdvServiceImpl.java` : **verrouillage transactionnel** du créneau, via `AuthorizationService.requireAnyRole(...)`.
- `ui/view/AgendaPanel.java`, `ui/model/RdvTableModel.java`.
- `src/test/java/ma/dentalsoft/RdvConflitTest.java` : deux appels concurrents.

## 6. Critères d'acceptation à prouver

| CA | Résultat attendu |
|---|---|
| CA-15 | RDV créé avec début < fin, médecin actif. |
| CA-17 / CA-18 | Deux RDV actifs du même médecin ne se chevauchent **jamais**, même en concurrence. |
| CA-19 | File d'attente ordre stable ; passage `EN_COURS` retire le patient de la file. |
| CA-16 | Indisponibilité bloque la prise de RDV. |
| Erreur | Créneau occupé → « Le créneau est déjà occupé pour ce médecin. », aucun RDV créé. |

## 7. Dépendances et relecture
- **Dépend de :** M2 (patient/dossier), M1 (rôles).
- **Fournit à :** M4 (consultation liée au RDV), M5 (facture depuis consultation), M6 (indicateurs RDV).
- **Relecteurs :** M2, Ali (SB-07), Meryem.

## 8. ⚠️ Points d'arbitrage
- Concurrence : prévoir `SELECT ... FOR UPDATE` ou équivalent transactionnel ; un simple test en mémoire ne suffit pas à prouver REC-04.
- Le déplacement/annulation doit conserver l'historique (pas de suppression physique).

## 9. Checklist avant PR
- [ ] `.\mvnw.cmd -B test` vert, y compris le test de conflit concurrent.
- [ ] Scénario REC-04 rejoué par Meryem.
- [ ] Contrôle d'accès via `AuthorizationService`, pas dans le `JPanel`.
- [ ] Agenda filtré et rechargé depuis MySQL.
- [ ] Preuve tracée dans `docs/02` et `docs/07`.

---

## 10. Sprint à venir et avancement pondéré (03/12/2026)

Cette section applique la méthode du professeur : chaque tâche a un **poids**, un **taux d'achèvement** et une **contribution** = poids × taux. La somme des poids vaut 100 %.

| Tâche vérifiable | Poids | Taux | Contribution |
|---|---:|---:|---:|
| Domaine agenda (RDV, créneau, états) | 20 % | 10 % | 2 |
| Repository + SQL + index anti-conflit | 30 % | 0 % | 0 |
| Service RDV + validation des conflits | 25 % | 0 % | 0 |
| DTO + contrôleur + agenda Swing | 20 % | 0 % | 0 |
| Tests de chevauchement | 5 % | 0 % | 0 |
| **Total** | **100 %** | — | **2.00 / 100** |

**Avancement réel du module : 2.0 %.**

### Objectifs du sprint à venir

Créer le domaine agenda, le repository SQL avec index (médecin, début, fin), le service anti-conflit, les DTO et l'écran agenda filtré. Cible 45 %.

### Travail restant, dépendances et risques

Tout le module reste à coder. Dépend de M2 pour les clés patient. Risque : course sur deux créneaux simultanés → transaction + contrainte.

> Mise à jour du 3 décembre 2026. Les preuves (commits, tests, CI) restent dans `ETAT_AVANCEMENT.md` et dans le rapport d'intégration `docs/10_Rapport_integration.md`.
