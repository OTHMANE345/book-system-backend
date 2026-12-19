# Heirloom Kitchen — API (Spring Boot)

API REST de la plateforme de cookbooks marocains : authentification JWT + OTP, Publisher Studio (chefs),
catalogue, Cooking Mode et avis (lecteurs), PDF avec Social DRM.

## Démarrer

```bash
cp .env.example .env      # puis remplir DB_*, MAIL_*, JWT_SECRET_KEY
./mvnw spring-boot:run    # http://localhost:8080
```

Prérequis : Java 21 (JDK), PostgreSQL avec une base `cook_db`.

## Comptes de démonstration

Créés automatiquement au démarrage (`SEED_DEMO_DATA=true`, idempotent). Mot de passe commun : **`Heirloom@2026`**

| Rôle | Email | Cookbooks |
|---|---|---|
| Chef | chef.fatima@heirloom.test | Tajine Djaj b L7amd Marked w Zitoun · Bastila Djaj b Louz (DRM) |
| Chef | chef.youssef@heirloom.test | Chlada Mghribiya Fresh · Djaj M3ammer b Cha3riya w Louz |
| Lecteur | salma@heirloom.test | — |
| Lecteur | omar@heirloom.test | — |

Les recettes sont écrites en darija ; leurs PDF sont générés avec Apache PDFBox.
Crédits des photos : `src/main/resources/seed/CREDITS.md` (toutes CC0 / domaine public).

## Principales routes

| Méthode | Route | Accès |
|---|---|---|
| POST | /api/v1/auth/register, /verify-otp, /login | public |
| GET | /api/v1/catalog, /api/v1/catalog/{id}/cover | public |
| GET | /api/v1/catalog/{id}, /pdf, /reviews, /pantry-index | connecté |
| PUT | /api/v1/catalog/{id}/reviews/me | connecté |
| * | /api/v1/cookbooks/** (Publisher Studio) | propriétaire |
