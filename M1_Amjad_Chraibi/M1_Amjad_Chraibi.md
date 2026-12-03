# Fiche M1 — Amjad Chraibi — Architecture, connexion, rôles et comptes

**Source :** dossier V2.0, chapitre 4 (M1) + annexe A.  
**Branche :** `feature/M1-acces` (en cours : `feature/ac-auth-autorisation`).  
**Statut au 03/12/2026 :** socle IoC + auth + droits (`4dcac9d`), comptes métier/DAO (`25dc80d`), écrans Swing (`2704028`) et cas d'utilisation du professeur (DTO, contrôleur de connexion, changement de mot de passe, JAR configurable — `e9eccd1`) **terminés** — **46 tests verts**. Reste T23 / paramètres cabinet en S4.

## 1. Objectif vérifiable
Un utilisateur autorisé se connecte ; un mauvais identifiant est refusé sans révéler l'existence du compte ; toute action protégée exige une session valide ; les comptes sont créés, activés et assignés à des rôles sans pouvoir supprimer le dernier administrateur.

## 2. Besoins couverts
BF-01, BF-02, BF-03, BF-04, BF-05, BF-06, BF-07 · BNF-01, BNF-02 · RG-02, RG-03.

## 3. Tâches assignées

| Tâche | Contenu | Sprint | Priorité | Co-responsable |
|---|---|---|---|---|
| T01 | Configurer Maven, JDK et structure DAO ⚠️ | S1 | M | — |
| T02 | Configurer MySQL, scripts et données fictives | S1 | M | Omar (M2) |
| T03 | Créer l'écran Login et l'authentification | S1 | M | — |
| T04 | Créer comptes, rôles et contrôle d'accès | S1 | M | — |
| T23 | Profil et paramètres du cabinet ⚠️ | S4 | S | Meryem (M6) |

## 4. Tickets S1

| Ticket | Tâche | Relecteur | Charge | Preuve |
|---|---|---|---|---|
| SB-01 | Initialiser Maven / environnement | Omar | 4 h | ✅ `mvn test`, appli démarre — fait |
| SB-02 | Compte utilisateur, login et session | Sami | 6 h | ✅ connexion/refus prouvés — fait (`4dcac9d`) |

## 5. Fichiers à créer / modifier

**Déjà livrés :**
- `domain/Session.java` (RG-02), `service/api/AuthorizationService.java`, `service/impl/AuthorizationServiceImpl.java`.
- `repository/api/UserRepository.java` étendu : `create`, `update`, `setActif`, `setRoles`, `findAll`, `existsByLogin`.
- `repository/memoryDataBase/UserRepoImpl.java` (unicité login) et `repository/mySql/UserRepoImpl.java` (mode `mysql`).
- `service/api/UserService.java` + `service/impl/UserServiceImpl.java` : unicité, activation, dernier admin, rôles, profil.
- `config/ApplicationContext.java` : DAO utilisateur choisi selon `repository.mode`, bean `UserService` enregistré.
- `src/main/resources/db/schema.sql` (tables `utilisateur`, `role`, `utilisateur_role`) et `src/main/resources/db/seed.sql` (3 comptes fictifs hachés).
- `ui/view/LoginPanel.java`, `ui/view/AccountPanel.java`, `ui/view/ProfilPanel.java` (`2704028`), `ui/model/AccountTableModel.java`.
- `LoginView` / `MainFrame` / `DentalSoftApplication` câblés avec `UserService` + `AuthorizationService`.
- `AuthServiceTest`, `AuthorizationServiceTest`, `UserServiceTest`, `SeedSqlTest`, `AccountTableModelTest`.
- DTO `dto/security/*`, `LoginFormValidator`, `PasswordEncoder` (`Pbkdf2PasswordEncoder`), `LoginController`, `PasswordChangeDialog`.
- `AuthUseCaseTest` (11 tests) et `LoginFormValidatorTest` (6 tests).

**Reste à faire :**
- Paramètres cabinet (BF-07 / CA-07, T23 S4) avec Meryem : table `cabinet` + `CabinetServiceImpl`.
- `application-local.properties.example` (déjà présent) — ne jamais committer le fichier réel.

## 6. Critères d'acceptation à prouver

| CA | Résultat attendu |
|---|---|
| CA-01 / CA-02 | Connexion valide admise ; compte inactif refusé ; message neutre identique. |
| CA-03 | Profil consultable et modifiable par son propriétaire. |
| CA-04 / CA-05 | Login unique (insensible à la casse) ; dernière désactivation d'admin refusée. |
| CA-06 | Rôles attribuables ; RG-02 calculée une seule fois dans `Session`. |
| CA-07 | Paramètres cabinet enregistrés et rechargés après redémarrage (T23). |
| BNF-01 | Session déconnectée → `IllegalStateException` sur action protégée. |

## 7. Dépendances et relecture
- **Dépend de :** rien (fournit la configuration commune aux autres).
- **Fournit à :** M2 (config JDBC), M4 (autorisations documents), tous (`AuthorizationService`).
- **Relecteurs :** Omar (SB-01), Sami (SB-02), Meryem (T23).

## 8. ⚠️ Points d'arbitrage
- **Java :** le PDF demande JDK 25 + `release=25`. On **maintient Java 17** (guide + CI + Lombok). Ne pas modifier `pom.xml` sans validation.
- **Message :**PDF « Connexion impossible » vs notre « Identifiant ou mot de passe incorrect. ». On garde le nôtre.
- **RG-02 finance (PV-02) :** ne pas accorder l'écriture financière au médecin ; attendre l'encadrant. Ali (M5) est concerné.

## 9. Checklist avant PR
- [ ] `.\mvnw.cmd -B test` vert (nombre de tests mis à jour dans `docs/05`).
- [ ] Scénario refus générique rejoué par Sami.
- [ ] Aucun secret dans `application.properties` ; `application-local.properties` ignoré.
- [ ] `docs/02` et `docs/07` mis à jour avec le commit et la preuve.
- [ ] `git status` propre, branche poussée, PR avec 1 relecteur.

---

## 10. Sprint à venir et avancement pondéré (03/12/2026)

Cette section applique la méthode du professeur : chaque tâche a un **poids**, un **taux d'achèvement** et une **contribution** = poids × taux. La somme des poids vaut 100 %.

| Tâche vérifiable | Poids | Taux | Contribution |
|---|---:|---:|---:|
| Domaine : Session, Utilisateur, rôles (RG-02) | 15 % | 100 % | 15 |
| Repositories + SQL (memory / MySQL, schema, seed) | 20 % | 100 % | 20 |
| Services + validateurs (auth, comptes, autorisation) | 25 % | 95 % | 23.75 |
| DTO + contrôleur de connexion | 15 % | 100 % | 15 |
| Vues Swing + modèles UI | 15 % | 90 % | 13.5 |
| Configuration externe + JAR exécutable | 5 % | 100 % | 5 |
| Tests + documentation | 5 % | 100 % | 5 |
| **Total** | **100 %** | — | **97.25 / 100** |

**Avancement réel du module : 97.2 %.**

### Objectifs du sprint à venir

Clore M1 à 100 % : guide de démonstration du JAR, capture MySQL réelle, relecture croisée de M2. Le contrôleur de connexion, les DTO et le changement de mot de passe sont déjà livrés.

### Travail restant, dépendances et risques

Reste 3 % (vues). Dépend de l'arbitrage JDK 17/27 et de PV-13. Risque : `application.properties` mal placé à côté du JAR.

> Mise à jour du 3 décembre 2026. Les preuves (commits, tests, CI) restent dans `ETAT_AVANCEMENT.md` et dans le rapport d'intégration `docs/10_Rapport_integration.md`.
