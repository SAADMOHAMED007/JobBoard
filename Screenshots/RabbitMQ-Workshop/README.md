# Captures - Atelier RabbitMQ

## Scénario 1 : création d'un job via Swagger, publication par le broker, réception chez le consumer

### 01-swagger-post-job.png

- **Contenu** : interface Swagger UI de `job-service`, opération `POST /api/jobs`, corps de requête rempli (`JobRequest` : `name`, `description`, `available`, `date`), bouton `Execute`, puis résultat `Server response` : code **201** et body de réponse `JobResponse` (`id`, `name`, ...).
- **Exigence** : « ajout d'un job via Swagger ».
- **Résultat** : **OK** — la création via Swagger a renvoyé `HTTP 201` et publié la notification.

### 02-swagger-response-201.png

- **Contenu** : zone détaillée Swagger UI de l'opération `POST /api/jobs` : code de réponse **201**, body de réponse `{ "id": 13, "name": "Ingénieur DevOps", ... }`, `Content-Type: application/json`, section Curl et Request URL `http://localhost:8082/api/jobs`.
- **Exigence** : « réception du message par le broker » / réponse de création.
- **Résultat** : **OK**.

### 03-broker-reception-message.png

- **Contenu** : page RabbitMQ Management, file `jobQueue`, graphe *Message rates* (pic de publication et d'acquittement juste après l'envoi), détails de la file : `durable: true`, `Consumers 1`.
- **Exigence** : « réception du message par le broker ».
- **Résultat** : **OK** — le message a été publié puis consommé (file retombée à 0).

### 04-candidat-notification.png

- **Contenu** : console `candidat-service` : bloc `NOUVELLE NOTIFICATION`, affichage `Nouvelle offre disponible : Ingénieur DevOps`, log `Notification recue depuis RabbitMQ : ...`.
- **Exigence** : « affichage de la notification chez le consumer (Candidat) ».
- **Résultat** : **OK**.

## Scénario 2 : mise en attente d'un message (consumer arrêté puis redémarré)

### 05-consumer-arrete.png

- **Contenu** : console PowerShell vérifiant l'arrêt du consumer `candidat-service` (`Get-NetTCPConnection -State Listen -LocalPort 8081`) : aucune connexion écoute sur le port 8081.
- **Exigence** : « Arrêter le consumer (Candidat) ».
- **Résultat** : **OK**.

### 06-swagger-post-job.png

- **Contenu** : Swagger UI `POST /api/jobs` pendant que le consumer est arrêté : corps de requête (`Data Analyst`, `Offre créée via Swagger pendant l'arrêt du consumer`, `available: true`) et réponse **201** (`id: 15`).
- **Exigence** : « Ajouter un nouveau job via Swagger ».
- **Résultat** : **OK**.

### 07-broker-message-en-attente.png

- **Contenu** : page RabbitMQ Management, file `jobQueue` pendant l'arrêt du consumer : `durable: true`, `Consumers 0`, `messages_ready: 1`, `messages: 1`.
- **Exigence** : « Montrer que le message est en attente (Ready) dans la queue du broker. »
- **Résultat** : **OK**.

### 08-candidat-consommation.png

- **Contenu** : console `candidat-service` après redémarrage du service : log de démarrage puis notification `Nouvelle offre disponible : Data Analyst` et `Notification recue depuis RabbitMQ`.
- **Exigence** : « Redémarrer le consumer (Candidat). Montrer la consommation du message et sa suppression de la queue du broker. »
- **Résultat** : **OK** — consommation immédiate après redémarrage, file revenue à zéro.

### 09-broker-message-supprime.png

- **Contenu** : page RabbitMQ Management, file `jobQueue` après consommation : `Consumers 1`, `messages_ready: 0`, `messages: 0` (le message a été supprimé de la file).
- **Exigence** : « sa suppression de la queue du broker » / état final propre.
- **Résultat** : **OK**.

## Remarques

- Les captures 01/02/03/04 et 06/07/08/09 proviennent des scénarios décrits ci-dessus.
- Scénario 1 : Swagger UI (`http://localhost:8082/swagger-ui/index.html`, API OpenAPI sur `http://localhost:8082/v3/api-docs`) ; le message publié portait le nom « Ingénieur DevOps » et a été consommé par Candidat.
- Scénario 2 : Swagger UI `POST /api/jobs` pendant l'arrêt du consumer portait le nom « Data Analyst » ; le message est resté en file (`Ready 1`), puis a été consommé et retiré après redémarrage.
- Les compteurs RabbitMQ peuvent retarder de quelques secondes ; les valeurs affichées ont été croisées avec l'API `http://localhost:15672/api/queues/%2F/jobQueue`.
- Les anciennes captures de l'atelier (RabbitMQ Management, file, curl, producteur/consommateur) sont conservées dans [`archive/`](archive/).

## Vérifications associées (non capturées)

- Tests automatisés : `job-service` 6/6, `candidat-service` 2/2 (H2, sans broker ni MySQL réel).
- Queue `jobQueue` final : `durable: true`, `consumers: 1`, `messages: 0`.
