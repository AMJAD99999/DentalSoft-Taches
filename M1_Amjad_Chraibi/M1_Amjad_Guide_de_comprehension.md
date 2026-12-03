# Guide de compréhension — Ma partie (M1)

> **À lire avant le dossier de suivi.** Ce document explique *comment ça marche* et *quoi dire à l'oral*.  
> Le dossier `M1_Amjad_Chraibi_Dossier_de_realisation.md` reste la preuve écrite (commits, tests, cases à cocher).

---

## 1. Ma partie en une phrase

**Je réponds à trois questions : qui peut entrer dans l'application, qui est l'utilisateur connecté, et qu'a-t-il le droit de faire ?**  
Tout le monde dans l'équipe dépend de ce socle : Omar utilise ma configuration JDBC, Sami utilise mon `AuthorizationService`, et les écrans de tous passent par ma session.

---

## 2. Le modèle mental : 3 couches logiques, 2 tiers physiques

Le professeur demande **3 couches logiques** et **2 tiers physiques**. Concrètement, chez moi ça donne :

```
┌──────────────────────────────────────────────────────────────┐
│ POSTE DE TRAVAIL (tier 1)                                    │
│                                                              │
│  PRÉSENTATION   ui/view/ : LoginPanel, MainFrame,             │
│                  AccountPanel, ProfilPanel                    │
│                          │ appelle (jamais de SQL ici)        │
│                          ▼                                    │
│  MÉTIER         service/ : AuthService, AuthorizationService, │
│                  UserService   ← LES RÈGLES SONT ICI          │
│                          │ appelle                            │
│                          ▼                                    │
│  DONNÉES        repository/ : UserRepository (contrat)        │
│                  ├─ memoryDataBase/ → faux jeu de démo         │
│                  └─ mySql/          → vrai JDBC               │
└──────────────────────────────────────────────────────────────┘
                          │ SQL uniquement dans le DAO
                          ▼
┌──────────────────────────────────────────────────────────────┐
│ SERVEUR MySQL (tier 2) : utilisateur / role / utilisateur_role │
└──────────────────────────────────────────────────────────────┘
```

**Les trois notions à ne jamais confondre :**

| Notion | Où ça vit | Exemple |
|---|---|---|
| **Domaine** | `domain/` | `Utilisateur`, `Role`, `Session` — des objets, aucune technique |
| **Règle métier** | `service/impl/` | « le dernier admin ne peut pas être désactivé » |
| **Détail technique** | `repository/` | `SELECT ... FROM utilisateur WHERE login = ?` |

> Si je me surprends à écrire `if (role == ...)` dans un `JPanel` ou un `SELECT` dans un service, je me suis trompé de couche.

---

## 3. Le fil rouge : le trajet d'une connexion

C'est l'histoire à raconter en démonstration. Elle se déroule en 5 étapes :

1. **Démarrage** — `DentalSoftApplication.main()` demande à `ApplicationContext` les objets dont il a besoin. Le conteneur lit `application.properties` et choisit le mode `memory` ou `mysql`. C'est le conteneur **Spring Boot (IoC)** : on ne fait pas `new` à la main, on injecte par constructeur.

2. **Saisie** — `LoginPanel` lit les deux champs et appelle `authService.login(login, password)`. La vue ne sait pas hacher un mot de passe, elle ne sait pas interroger la base.

3. **Vérification** — `AuthServiceImpl` demande `userRepository.findByLogin(login)`, puis vérifie trois choses : le compte existe, il est `actif`, et `PasswordHasher.verify(password, hash)` est vrai. **Si ça échoue, le message est toujours le même** : « Identifiant ou mot de passe incorrect. » — comme ça on ne révèle pas si le login existe (BNF-01).

4. **Session** — si tout est bon, on construit `new Session(utilisateur, roles)`. C'est **ici et nulle part ailleurs** que RG-02 est appliquée : le constructeur de `Session` ajoute `SECRETAIRE` dès que `MEDECIN` est présent.

5. **Navigation** — `MainFrame` reçoit la session. Il affiche le prénom, les rôles, et masque le bouton « Comptes » pour les non-administrateurs. Le bouton « Déconnexion » appelle `authService.logout()` et revient au `LoginPanel`.

> À retenir : **je n'ai pas écrit « médecin = secrétaire » dans la base de données.** Je l'ai écrit une seule fois dans le code, donc ça marche aussi pour un compte créé six mois plus tard.

---

## 4. Les 5 règles à connaître par cœur

| Règle | Ce qu'elle dit | Où elle est écrite | Comment je la prouve |
|---|---|---|---|
| **RG-02** | Médecin hérite de Secrétaire | Constructeur de `Session` | `AuthorizationServiceTest`, `UserServiceTest` |
| **RG-03** | Aucune action protégée sans session | `AuthorizationServiceImpl.requireSession()` | `AuthorizationServiceTest` |
| **BNF-01** | Message d'erreur identique partout | `AuthServiceImpl.login()` | `AuthServiceTest` |
| **BNF-02** | Jamais de mot de passe en clair | `PasswordHasher` (PBKDF2) + `seed.sql` | `PasswordHasherTest`, `SeedSqlTest` |
| **Dernier admin** | On ne peut pas désactiver le dernier administrateur | `UserServiceImpl` | `UserServiceTest` |

**Détail de BNF-02 à pouvoir expliquer :** on utilise `PBKDF2WithHmacSHA256`, **120 000 itérations**, un **sel aléatoire de 16 octets**, une clé de 256 bits. Le format stocké est `PBKDF2$120000$sel$hash`. Deux comptes avec le même mot de passe n'auront donc pas le même hash — c'est ça qui tue les tables arc-en-ciel. MD5 ou SHA seraient instantanés à casser.

---

## 5. Fichier par fichier — ce que je dis à l'oral

| Fichier | Rôle | Phrase à retenir |
|---|---|---|
| `domain/Session.java` | Session connectée + RG-02 | « La règle est calculée une seule fois, dans le domaine. » |
| `domain/Utilisateur.java`, `Role.java` | Les notions métier | « Aucune technique dans ces classes. » |
| `service/api/AuthorizationService.java` | Contrat des droits | « Tous les services délèguent à ce contrat. » |
| `service/impl/AuthorizationServiceImpl.java` | Implémentation | `requireSession()`, `hasRole()`, `requireAnyRole()` |
| `service/api/UserService.java` | Contrat des comptes | « Créer, activer, attribuer des rôles, modifier un profil. » |
| `service/impl/UserServiceImpl.java` | Règles des comptes | « Unicité du login, dernier admin, délégation des droits. » |
| `service/impl/AuthServiceImpl.java` | Connexion | « Message générique et session volatile. » |
| `repository/api/UserRepository.java` | Contrat DAO | « Le service ne connaît pas MySQL. » |
| `repository/memoryDataBase/UserRepoImpl.java` | DAO de démo | « Tests reproductibles sans serveur. » |
| `repository/mySql/UserRepoImpl.java` | DAO JDBC | « Le seul endroit où il y a du SQL sur les comptes. » |
| `config/ApplicationContext.java` | Conteneur IoC | « Je fabrique les objets et j'injecte par constructeur. » |
| `resources/db/schema.sql`, `seed.sql` | Tables + comptes fictifs | « `utilisateur`, `role`, `utilisateur_role` ; 3 comptes de démo. » |
| `ui/view/LoginPanel.java` | E-07 | « La vue appelle le service, elle ne décide rien. » |
| `ui/view/AccountPanel.java` | Admin comptes | « Les boutons sont masqués pour l'œil, pas pour la sécurité. » |
| `ui/view/ProfilPanel.java` | E-02 | « On modifie son propre profil via `modifierProfil`. » |
| `ui/model/AccountTableModel.java` | Tableau Swing | « Modèle purement d'affichage, testable sans écran. » |

---

## 6. Les deux modes : `memory` et `mysql`

Dans `application.properties` :

```properties
repository.mode=mysql      # ou memory
dao.userDao=ma.dentalsoft.repository.mySql.UserRepoImpl
dao.userDao.memory=ma.dentalsoft.repository.memoryDataBase.UserRepoImpl
```

- **`memory`** : trois comptes fictifs en mémoire. Sert aux tests et à la soutenance **sans serveur MySQL**. C'est pour ça que la CI est toujours verte.
- **`mysql`** : le vrai DAO JDBC, avec les tables du `schema.sql`. Le fichier `application-local.properties` contient les identifiants locaux et **ne doit jamais être commité** (il est ignoré par Git).

`ApplicationContext.createUserRepository(properties, mode)` fait le choix avec un `switch`. C'est le seul endroit qui sait quelle implémentation utiliser.

**Comptes de démonstration** (données fictives, BNF-02) :

| Login | Mot de passe | Rôle stocké | Rôles effectifs dans la session |
|---|---|---|---|
| `admin` | `admin123` | ADMINISTRATEUR | ADMINISTRATEUR |
| `secretaire` | `sec123` | SECRETAIRE | SECRETAIRE |
| `medecin` | `med123` | MEDECIN | MEDECIN + SECRETAIRE **(RG-02)** |

---

## 7. Ce que je n'ai PAS fait, et pourquoi

| Non fait | Raison |
|---|---|
| Spring / Spring Boot / Hibernate | Interdits par le guide du professeur : Java 17 + Maven + Swing + JDBC + Lombok seulement |
| SQL dans un `JPanel` | Le SQL est uniquement dans les DAO |
| `if (role == ...)` dans la vue | Tout passe par `AuthorizationService` |
| Droits financiers du médecin | PV-02 : on attend la décision écrite de l'encadrant ; Ali (M5) est concerné |
| JDK 25, charte Navy/Teal, `src/main/resources/sql` | Le PDF V2.0 est une **proposition à valider**, pas une consigne ; je garde le guide et le code existant |

---

## 8. Démonstration en 2 minutes (à rejouer)

```powershell
cd C:\Users\amjad\DentalSoft_4IIR
$env:JAVA_HOME='C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.4\jbr'
.\mvnw.cmd -B clean test
```

1. **Architecture (30 s)** — « 3 couches logiques : présentation, métier, données ; 2 tiers physiques : le poste et MySQL. Le SQL n'existe que dans le DAO. »
2. **RG-02 (30 s)** — « Le médecin hérite de la secrétaire. C'est calculé dans le constructeur de `Session`, une seule fois, pas dupliqué dans les données. Je le prouve par un test. »
3. **Preuve (40 s)** — « 29 tests verts via le wrapper Maven. Je montre `UserServiceTest` : doublon de login refusé, dernier admin non désactivable, et refus sans session. »
4. **Sécurité (20 s)** — « Même message pour mauvais mot de passe et login inconnu ; PBKDF2 avec sel ; config locale ignorée par Git. »

Résultat attendu : `Tests run: 29, Failures: 0, Errors: 0, Skipped: 0` — `BUILD SUCCESS`.

---

## 9. Questions probables du professeur — mes réponses

- **« Pourquoi la RG-02 dans `Session` et pas dans la base ? »** — Une seule source de vérité. Si on l'avait mise dans `utilisateur_role`, il faudrait se souvenir d'ajouter le rôle à chaque création de médecin. Là, c'est automatique, même pour un compte créé plus tard.
- **« Pourquoi un DAO mémoire alors que vous avez MySQL ? »** — Pour que les tests tournent partout, sans serveur ni identifiants. C'est ce qui rend la CI verte et la démo reproductible.
- **« Le bouton est masqué pour un secrétaire : suffit-il ? »** — Non, et je le dis clairement : c'est du confort d'affichage. La vraie protection est dans `UserService.creerCompte()`, qui appelle `authorization.requireAnyRole(ADMINISTRATEUR)` et lève une `SecurityException`.
- **« Pourquoi le login est-il insensible à la casse ? »** — Parce que la contrainte SQL utilise une collation `_ci` et que le service normalise en minuscules avant de chercher. `Admin` et `admin` désignent le même compte.
- **« Qu'avez-vous fait, exactement, que les autres n'ont pas fait ? »** — J'ai fourni le conteneur IoC, la session, le `AuthorizationService` et le `UserService`. Omar branche sa config JDBC dessus, Sami s'appuie sur mes droits, et tout le monde utilise ma session.

---

## 10. Où sont les preuves

| Preuve | Référence |
|---|---|
| RG-02 + droits centralisés | commit `4dcac9d` |
| Comptes, tables SQL, `UserService`, 10 tests | commit `25dc80d` |
| Écrans Swing + câblage | commit `2704028` |
| Suite complète | 29 tests verts, `mvnw.cmd -B clean test` |
| Dossier de suivi détaillé | `docs/taches/M1_Amjad_Chraibi_Dossier_de_realisation.md` |
| Fiche de rôle officielle | `docs/02_Repartition_des_roles.md` |
| PDF à présenter | `docs/pdf/08_M1_Amjad_Guide_de_comprehension.pdf` |
