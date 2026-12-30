# Suivi de candidatures (en cours)

Java 21, Spring Boot, Angular 18, PostgreSQL 16.

## Fonctionnalités

- Suivi du statut des candidatures
- Dépôt et téléchargement d’un CV au format PDF (5 Mo maximum)
- Signalement des relances après 7 jours sans nouvelles

## Lancement (PowerShell)

Docker Desktop doit être démarré. Depuis le dossier du projet :

```powershell
docker compose up -d
cd backend
mvn spring-boot:run
```

Dans un second terminal, depuis le dossier du projet :

```powershell
cd frontend
npm install
npm start
```

Ouvrir http://localhost:4201.

| Service | Port |
| --- | --- |
| Frontend | 4201 |
| Backend | 8082 |
| PostgreSQL | 5434 |

## Tests

```powershell
cd backend
mvn test
```

## À faire

Authentification, rappels par e-mail, modification et suppression des candidatures.
