# EventStorming Platform

Plateforme collaborative d'Event Storming : 2 microservices Spring Boot organisés en DDD et une interface React.

![Le board](docs/apercu.png)

## Démarrer

Prérequis : Docker, avec environ 4 Go de mémoire disponible.

```bash
cp .env.example .env
docker compose up --build
```

Le premier démarrage télécharge les dépendances et prend plusieurs minutes.

| Adresse | Contenu |
|---|---|
| http://localhost:3000 | Application |
| http://localhost:8081/swagger-ui.html | API Workspace & Modeling |
| http://localhost:8082/swagger-ui.html | API Collaboration & Notification |
| http://localhost:15672 | RabbitMQ (`eventstorming` / `eventstorming`) |

`docker compose down` arrête tout ; ajoutez `-v` pour effacer aussi les données.

## Architecture

```
                     React (nginx :3000)
                 /api │              │ /api/activities, exports, notifications
                      ▼              ▼
        Workspace & Modeling  ◄───  Collaboration & Notification
              :8081           REST        :8082
                │  │                       ▲  ▲
   modeling_db ─┘  ├── Kafka ──────────────┘  │   └─ collab_db
                   └── RabbitMQ ──────────────┘
```

| Interaction | Où | Pourquoi |
|---|---|---|
| REST synchrone | Collaboration → `GET /api/workshops/{id}` | Vérifier que le workshop existe et que l'utilisateur en est membre |
| Kafka, topic `eventstorming.events`, clé `workshopId` | Chaque modification du board | Historique et validation, dans l'ordre pour un même workshop |
| RabbitMQ, `export.jobs` et `notifications.queue` | Export, invitation, message aux membres | Travail en arrière-plan, sans bloquer la requête HTTP |

Chaque service suit la même organisation :

```
domain/          agrégats, règles métier, événements (Java pur)
application/     cas d'utilisation et ports (Java pur)
infrastructure/  adaptateurs : web, JDBC, Kafka, RabbitMQ, sécurité (Spring)
```

### Choix importants

- **`Workshop` est la racine d'agrégat.** Éléments et liens ne se modifient qu'à travers elle : pas de lien orphelin, pas de lien interdit.
- **Outbox transactionnelle.** Les messages sont enregistrés dans la même transaction que la modification, puis publiés par `OutboxRelay`. Si Kafka ou RabbitMQ est arrêté, rien n'est perdu.
- **Consommateurs idempotents.** Un message livré deux fois ne crée ni doublon d'historique, ni second export.
- **Messages en échec** : après plusieurs essais, ils partent dans `eventstorming.events.DLT` ou dans une queue `*.dlq`.
- **Copie locale du board.** Le Collaboration Service la reconstruit depuis Kafka pour valider le modèle sans interroger l'autre service.

## Règles d'Event Storming

Liens autorisés, vérifiés par le Modeling Service (sinon erreur 422) :

| De | Vers |
|---|---|
| Actor | Command |
| Command | Aggregate, système externe, Event |
| Aggregate, système externe | Event |
| Event | Policy, Read Model |
| Policy | Command |
| Read Model | Actor |

Validation calculée par le Collaboration Service après chaque modification :

| Statut | Signification |
|---|---|
| `OK` | Aucun problème |
| `MISSING_COMMAND` | Un Event n'a pas de Command en amont |
| `MISSING_AGGREGATE` | Un Event n'est rattaché à aucun Aggregate ni système externe |
| `MISSING_ACTOR` | Une Command n'est déclenchée ni par un Actor ni par une Policy |
| `MISSING_EVENT` | Une Command n'aboutit à aucun Event, ou une Policy / un Read Model ne réagit à aucun Event |

Le lien direct Command → Event est accepté mais signalé `MISSING_AGGREGATE` : c'est l'étape 5 de la démonstration.

## Démonstration

**Avec Postman** : importez `postman/eventstorming.postman_collection.json`, puis « Run collection ». Elle déroule les 6 étapes du scénario et vérifie chaque résultat. En ligne de commande :

```bash
npx newman@6 run postman/eventstorming.postman_collection.json
```

**Avec l'interface** : créez un compte et un workshop, puis glissez des notes depuis la palette. Tirez un lien depuis le bord droit d'une note : celles qui ne peuvent pas le recevoir s'effacent. Double-cliquez pour renommer, `Suppr` pour supprimer.

## API

Toutes les routes demandent `Authorization: Bearer <jeton>`, sauf `/api/auth/*`.

**Workspace & Modeling**

| Route | Rôle |
|---|---|
| `POST /api/auth/register`, `POST /api/auth/login` | Compte et jeton JWT (12 h) |
| `GET`, `POST /api/workshops` | Lister, créer |
| `GET /api/workshops/{id}` | Board complet |
| `POST /api/workshops/{id}/members` | Ajouter un membre par email |
| `POST /api/workshops/{id}/actors`, `/systems`, `/notes` | Ajouter un élément |
| `PATCH`, `DELETE /api/workshops/{id}/elements/{elementId}` | Renommer ou déplacer, supprimer |
| `POST /api/workshops/{id}/links`, `DELETE …/links/{linkId}` | Relier, délier |
| `POST /api/workshops/{id}/export` | Demander un export `JSON` ou `PLANTUML` |
| `POST /api/workshops/{id}/notifications` | Prévenir les autres membres |

**Collaboration & Notification**

| Route | Rôle |
|---|---|
| `GET /api/activities?workshopId=` | Historique et validation |
| `GET /api/exports?workshopId=`, `GET /api/exports/{id}/content` | Lister, télécharger |
| `GET /api/notifications`, `POST /api/notifications/{id}/read`, `POST /api/notifications/read-all` | Notifications de l'utilisateur |

## Développer

Démarrez l'infrastructure, puis chaque partie dans son terminal (Java 21, Maven, Node 22) :

```bash
docker compose up -d modeling-db collab-db kafka rabbitmq
export JWT_SECRET=dev-only-secret-a-remplacer-0123456789   # même valeur dans les deux terminaux
(cd modeling-service && mvn spring-boot:run)
(cd collaboration-service && mvn spring-boot:run)
(cd frontend && npm install && npm run dev)                # http://localhost:5173
```

Tests : `mvn test` dans chaque service, `npm test` dans `frontend`. La CI GitHub lance aussi toute la plateforme et joue la collection Postman.

## Limites connues

- L'interface relit le board toutes les 3 secondes ; il n'y a pas de WebSocket.
- Kafka tourne avec un seul broker et sans chiffrement : cette configuration est faite pour le développement et la démonstration.
- Les mots de passe par défaut de `.env.example` doivent être changés avant toute mise en ligne.
- Spring Boot 3.5 ne reçoit plus de correctifs gratuits depuis juin 2026. Pour un usage durable, prévoyez une migration vers Spring Boot 4.
