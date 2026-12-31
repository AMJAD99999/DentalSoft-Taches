# M6 – Pilotage (Meryem Yousfi) : T17 et T18

## Essayer sans MySQL
    javac -encoding UTF-8 -d out src/main/java/ma/dentalsoft/pilotage/*.java
    java -cp out ma.dentalsoft.pilotage.DemoPilotage

## Intégrer au projet
1. Copier `src/` dans le projet Maven et adapter le nom du package.
2. Exécuter `db/pilotage.sql`.
3. Vérifier les requêtes de `JdbcStatsDao` (tables de M2, M3, M5).
4. Brancher `ConnectionProvider` et le contrôle de droits sur les classes de M1 :
   `new PilotageService(new JdbcChargeDao(db), new JdbcStatsDao(db), () -> /* AuthorizationService */ false)`
5. Lancer les tests : `.\mvnw.cmd -B test` (JUnit 5).

## Non inclus
T21, T22, T23, T25 (tickets partagés) et les tests d'intégration MySQL.
