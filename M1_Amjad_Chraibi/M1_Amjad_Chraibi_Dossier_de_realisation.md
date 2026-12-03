# Dossier individuel de réalisation — Amjad Chraibi (M1)

**Module :** Architecture Maven, connexion, rôles et comptes · **Équipe :** DentalSoft 4IIR — EMSI Rabat  
**Source d'autorité :** dossier de spécification V2.0, chapitre 4 (M1), annexes A/B/C, backlog T01–T04, SB-01–SB-02.  
**Branche de travail :** `feature/ac-auth-autorisation` · **État au 03/12/2026 :** P0 et P1 **complètement terminés** (métier/DAO + écrans Swing) — **46 tests verts**. Restent T23 / paramètres cabinet (S4).

---

## 1. Ma position dans l'équipe

| Élément | Valeur |
|---|---|
| Numéro | M1 |
| Module officiel | Architecture Maven, connexion, rôles et comptes |
| Livrables attendus du PDF | `LoginPanel`, `AuthService`, `UtilisateurDAO`, contrôle d'accès |
| Besoins couverts | BF-01 à BF-07, BNF-01, BNF-02, RG-02, RG-03 |
| Tâches du backlog | T01, T02 (avec Omar), T03, T04, T23 (avec Meryem, S4) |
| Tickets S1 | SB-01 (relecteur Omar), SB-02 (relecteur Sami) |
| Je dépend de | Rien : je fournis la configuration commune |
| Ont besoin de moi | Omar (JDBC), Sami (autorisations documents), toute l'équipe (`AuthorizationService`) |
| Mes relecteurs | Omar, Sami, Meryem |

---

## 2. Ce qui est déjà livré (ne pas refaire)

| Commit | Contenu | Preuve |
|---|---|---|
| `1a36cd2` | Socle du projet + Maven Wrapper 3.3.2 / Maven 3.9.16 | `.\mvnw.cmd -B clean test` → 9 tests verts à l'époque |
| `4dcac9d` | RG-02 centralisée dans `Session`, `AuthorizationService`, `volatile currentSession`, 9 nouveaux tests | **18 tests verts**, démarrage IoC `memory` validé |
| `8f6a887` | Preuve de contribution dans `docs/02` | Ligne de tableau à mon nom |
| `324353e` | Répartition officielle des 6 rôles selon le PDF | `docs/02` + 6 fiches |
| `61dbdb1` | Versions PDF de la répartition et des fiches | `docs/pdf/` |
| `25dc80d` | Tables de sécurité, DAO memoire/JDBC, `UserService`, 10 nouveaux tests | **28 tests verts** à ce stade, démarrage IoC `memory` avec le bean `User` |
| `ff5ac44` | Documentation de preuve alignée (28 tests, `25dc80d`, traçabilité) | `docs/02`, `docs/05`, `docs/06`, `docs/07` |
| `2704028` | `LoginPanel`, `AccountPanel`, `ProfilPanel`, `AccountTableModel`, câblage `MainFrame` | **29 tests verts**, compilation des 38 sources OK |

**État technique actuel :** `Tests run: 29, Failures: 0, Errors: 0, Skipped: 0` — `BUILD SUCCESS`.  
**Contexte IoC :** `[OK] Contexte IoC initialise (mode=memory) : Repository, Service, Controller, Auth, Authorization, User.`  
**Comptes fictifs :** `admin/admin123`, `secretaire/sec123`, `medecin/med123` — hachage PBKDF2WithHmacSHA256.  
**Règle RG-02 :** `MEDECIN` hérite de `SECRETAIRE`, calculé une seule fois dans `Session`, pas dupliqué dans les données.

---

## 3. Objectif final de ma partie

> Un utilisateur autorisé se connecte, crée et gère des comptes, consulte son profil, et **toute action protégée est refusée sans session valide** — avec un message générique qui ne révèle pas l'existence d'un compte.

---

## 4. Lot P1 — réalisation (terminé le 19/11/2026, commits `25dc80d` et `2704028`)

✅ P1.1 à P1.7 sont livrés : 10 tests métier + 1 test headless du modèle de tableau. P1.8 (profil/cabinet, T23 S4) reste à faire avec Meryem.

| ID | Tâche | Fichiers concernés | Critère à prouver | Relecteur |
|---|---|---|---|---|
| P1.1 | Étendre `UserRepository` : `create`, `update`, `activate`, `setRoles`, `findAll`, `existsByLogin` | `repository/api/UserRepository.java`, `repository/memoryDataBase/UserRepoImpl.java` | Login unique insensible à la casse | Omar |
| P1.2 | Créer `UserService` : unicité du login, activation, protection du **dernier admin**, attribution des rôles | `service/api/UserService.java`, `service/impl/UserServiceImpl.java` | CA-04/05/06 : dernier admin non désactivable, rôles modifiables | Sami |
| P1.3 | Écrire les tables de sécurité et un seed fictif | `src/main/resources/db/schema.sql`, `seed.sql` | `utilisateur`, `role`, `utilisateur_role` réexécutables sur base vierge | Omar |
| P1.4 | Choisir le DAO utilisateur selon `repository.mode` dans le conteneur IoC | `config/ApplicationContext.java`, `application.properties` | Démarrage OK en `memory` **et** en `mysql` | Meryem |
| P1.5 | Écran `LoginPanel` (Swing) avec message générique | `ui/view/LoginPanel.java` | ✅ `2704028` : `LoginView` délègue au panneau ; déconnexion → retour au login | Sami |
| P1.6 | Écran `AccountPanel` : créer, désactiver, attribuer des rôles | `ui/view/AccountPanel.java`, `ui/model/AccountTableModel.java` | ✅ `2704028` : boutons admin masqués pour les non-admin, service seule protection | Omar |
| P1.7 | Tests JUnit des nouveaux comportements | `src/test/java/ma/dentalsoft/UserServiceTest.java` | +6 tests minimum : doublon login, inactif, dernier admin, rôles, déconnexion | Meryem |
| P1.8 | Profil et paramètres cabinet (T23, **S4**) | `ui/view/ProfilPanel.java`, `service/impl/CabinetServiceImpl.java` | CA-03/07 : profil et paramètres rechargés après redémarrage | Meryem |

---

## 5. Ordre d'exécution recommandé

1. **P1.3 d'abord** (tables SQL) — Omar en a besoin pour ses scripts patient ; écrire `utilisateur_role` dès maintenant évite une migration plus tard.
2. **P1.1** (repository) — laisser le mode `memory` fonctionner en premier, sans MySQL.
3. **P1.2** (service) — c'est là que sont les règles métier ; tester **avant** de toucher à la vue.
4. **P1.4** (IoC) — brancher le DAO `mysql` une fois le service stable.
5. **P1.7** (tests) — verrouiller les 6 nouveaux tests avant l'interface.
6. **P1.5 puis P1.6** (Swing) — la vue ne fait qu'appeler le service ; aucun test de rôle dans un `JPanel`.
7. **P1.8** en S4, avec Meryem.
8. **PR + revue + CI verte** à chaque étape, pas seulement à la fin.

---

## 6. Critères d'acceptation à prouver

| Exigence | Scénario à rejouer | Résultat attendu |
|---|---|---|
| BF-01 | `admin` / `admin123` | Session ouverte, `currentSession() != null` |
| BF-02 | `logout()` puis action protégée | `IllegalStateException`, aucune écriture |
| BNF-01 | Mauvais mot de passe **et** login inconnu | Même message : « Identifiant ou mot de passe incorrect. » |
| BF-03 | Modifier son profil | Modification persistée, rechargée |
| BF-04 | Créer un compte avec un login existant | Refus, aucun doublon (casse ignorée) |
| BF-05 | Désactiver l'unique compte `admin` restant | Refus, compte toujours actif |
| BF-06 | Attribuer `SECRETAIRE` puis `MEDECIN` à un compte | RG-02 calculée automatiquement dans `Session` |
| BNF-02 | Rechercher `application-local.properties` dans Git | Absent ; identifiants hachés uniquement |
| RG-03 | Appeler un service sans session | `SecurityException` / `IllegalStateException` côté service |

---

## 7. Commandes de vérification

```powershell
cd C:\Users\amjad\DentalSoft_4IIR
.\mvnw.cmd -B clean test
git status --short
git log --oneline -5
```

Smoke test du contexte IoC en mode mémoire :

```powershell
$env:JAVA_HOME='C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.4\jbr'
.\mvnw.cmd -B clean test
```

Le message attendu reste :

```text
[OK] Contexte IoC initialise (mode=memory) : Repository, Service, Controller, Auth, Authorization.
```

---

## 8. Actions GitHub à faire avant la soutenance

- [ ] Corriger mon identité Git :
  ```powershell
  git config user.name "Amjad Chraibi"
  git config user.email "<mon-email-etudiant>"
  ```
- [ ] Créer le dépôt privé `DentalSoft-4IIR` sur github.com (sans README ni `.gitignore` générés).
- [ ] Relier et pousser :
  ```powershell
  git remote add origin https://github.com/<COMPTE>/DentalSoft-4IIR.git
  git push -u origin main
  git push -u origin feature/ac-auth-autorisation
  ```
- [ ] Ouvrir la PR `feature/ac-auth-autorisation` → `main`, relecteur **Omar** ou **Meryem**.
- [ ] Coller dans la PR : `Tests : .\mvnw.cmd -B test → 46/46 verts ; preuves : 4dcac9d, 25dc80d, 2704028, e9eccd1 ; scénarios SC-01, SC-02, SC-03`.
- [ ] Ajouter les 5 collègues en **Write** dans *Settings → Collaborators*.
- [ ] Protéger `main` : PR obligatoire + 1 approbation + CI verte.
- [ ] Remplacer les pseudos d'exemple dans `.github/CODEOWNERS` par les vrais comptes GitHub.
- [ ] Vérifier l'onglet **Actions** : `Java CI — DentalSoft` vert.

---

## 9. Questions à poser à l'encadrant

| ID | Question | Décision provisoire (mon code) |
|---|---|---|
| PV-02 | Le médecin hérite-t-il des droits d'**écriture financière** (RG-02 vs cases N de la matrice) ? | Non accordé tant que la réponse n'est pas écrite ; Ali (M5) est concerné |
| Tech | JDK 25 (PDF) ou Java 17 (guide + CI + Lombok) ? | Java 17 maintenu, `pom.xml` inchangé |
| Charte | Navy/Teal (PDF) ou `#673AB7`/`#03A9F4` (cahier) ? | Charte du cahier maintenue |
| Paths | `src/main/resources/sql` ou `db/` ? `application.properties.example` ou `application-local.properties.example` ? | Chemins actuels maintenus |
| Message | « Connexion impossible » ou « Identifiant ou mot de passe incorrect. » ? | Message actuel maintenu (générique, BNF-01) |

---

## 10. Interdictions à ne jamais franchir

- Pas de Spring, Spring Boot, Hibernate ni ORM — Java 17 + Maven + Swing + JDBC + Lombok uniquement.
- Aucun SQL dans la vue ; SQL uniquement dans les DAO.
- Aucun `if (role == ...)` dans un `JPanel` : tout passe par `AuthorizationService`.
- Aucun mot de passe en clair : PBKDF2 uniquement, jamais de log de mot de passe.
- Aucune donnée patient réelle, aucun identifiant réel dans le dépôt.
- Aucun push direct sur `main`.
- Ne pas modifier le `pom.xml` pour suivre le JDK 25 du PDF sans validation.
- Ne pas réintroduire `SECRETAIRE` dans les données du compte `medecin` : RG-02 est dans `Session`.

---

## 11. Plan de soutenance — 2 minutes

1. **Le choix d'architecture (30 s)** : « J'ai centralisé RG-02 dans `Session` plutôt que de la dupliquer dans les données fictives. Le médecin hérite de la secrétaire par calcul, une seule fois. »
2. **La preuve (40 s)** : « 46 tests verts via le wrapper Maven, dont un test qui prouve qu'une secrétaire ne peut pas appeler une action clinique, qu'une session fermée lève une exception et que le dernier administrateur ne peut pas être désactivé. Commits `4dcac9d`, `25dc80d`, `2704028` et `e9eccd1`. »
3. **La sécurité (30 s)** : « Message d'erreur identique pour mauvais mot de passe et login inconnu ; mot de passe haché en PBKDF2 ; configuration locale ignorée par Git. »
4. **Le travail d'équipe (20 s)** : « J'ai fourni le conteneur IoC et le service d'autorisation utilisés par Omar et Sami ; chaque PR passe par une revue et la CI. »

---

## 12. Tableau de suivi à remplir

| Tâche | Date | Commit | Tests | Relecteur | État |
|---|---|---|---|---|---|
| P0 — auth + droits | 19/11/2026 | `4dcac9d` | 18/18 | Omar | ✅ fait |
| P1.1 — repository comptes | 19/11/2026 | `25dc80d` | 29/29 | Omar | ✅ fait (à relire) |
| P1.2 — UserService | 19/11/2026 | `25dc80d` | 29/29 | Sami | ✅ fait (à relire) |
| P1.3 — tables SQL | 19/11/2026 | `25dc80d` | 29/29 | Omar | ✅ fait (à relire) |
| P1.4 — IoC mode | 19/11/2026 | `25dc80d` | 29/29 | Meryem | ✅ fait (à relire) |
| P1.5 — LoginPanel | 19/11/2026 | `2704028` | 29/29 | Sami | ✅ fait (à relire) |
| P1.6 — AccountPanel | 19/11/2026 | `2704028` | 29/29 | Omar | ✅ fait (à relire) |
| P1.7 — tests | 19/11/2026 | `25dc80d`, `2704028` | 29/29 | Meryem | ✅ fait (à relire) |
| P1.8 — profil / cabinet (S4) | | | | Meryem | ☐ (profil fait, cabinet à venir) |
| GitHub — PR + collaborators | | | | — | ☐ |

---

## 13. Livrables finaux attendus de ma part

- [ ] Dépôt GitHub avec les deux branches poussées et `main` protégée.
- [ ] PR fusionnée avec preuves `4dcac9d`, `25dc80d` et `2704028` et CI verte.
- [x] Comptes fictifs créés via `UserService`, unicité et dernier admin prouvés par des tests.
- [x] `LoginPanel` et `AccountPanel` fonctionnels, câblés dans `MainFrame`, aucun test de rôle dans la vue.
- [x] Tables `utilisateur` / `role` / `utilisateur_role` dans `schema.sql` avec seed fictif.
- [ ] `docs/02` et `docs/07` mis à jour avec mes commits et scénarios.
- [ ] Aucun secret, aucun fichier local, aucune donnée réelle dans le dépôt.

> Ce dossier est mon fil conducteur : je le coche au fur et à mesure, et je le montre en réunion de sprint. Les nombres de commits ne remplacent pas la démonstration : je dois pouvoir expliquer chaque choix et rejouer chaque scénario.
