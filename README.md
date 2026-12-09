# JobBoard - Microservices

JobBoard combine des microservices Spring Boot avec la découverte Eureka, une API Gateway et des services Node.js/Python existants.

## Architecture

| Service | Identifiant Eureka | Technologie | Port |
|---|---|---|---:|
| Eureka Server | — | Spring Boot | 8761 |
| API Gateway | `api-gateway` | Spring Cloud Gateway | 8080 |
| Candidat | `candidat-service` | Spring Boot MVC | 8081 |
| Job | `job-service` | Spring Boot MVC, JPA/MySQL, RabbitMQ | 8082 |
| Candidature | `candidature-service` | Spring Boot MVC, OpenFeign, JPA/H2 | 8085 |
| Meeting | `meeting-service` | Node.js / Express | 8083 (2e instance possible : 8084) |
| Notification | `NOTIFICATION-SERVICE` | Python / Flask | 8086 (configurable avec `PORT`) |

Java 21, Spring Boot 4.1.3 et Spring Cloud 2025.1.x sont utilisés pour les applications Java. Candidat et Job conservent leurs endpoints de démonstration existants et fournissent également les contrats métier minimaux nécessaires à Candidature. Les données de démonstration de Candidat restent en mémoire et sont réinitialisées au redémarrage ; Job persiste désormais les offres dans MySQL et publie une notification RabbitMQ après chaque création.

Le service Candidature conserve dans une base H2 en mémoire ses identifiants distants, sa motivation et sa date. Il ne crée aucune relation JPA vers Candidat ou Job. Les deux appels synchrones passent par OpenFeign et les noms Eureka `candidat-service` et `job-service`, sans URL fournisseur codée dans les clients.

Le port de Notification était aussi fixé à 8085 ; il est maintenant configurable (`$env:PORT`) et vaut 8086 par défaut afin de laisser 8085 à Candidature.

## Démarrage (PowerShell)

Lancer chaque commande dans un terminal PowerShell séparé, depuis la racine du dépôt, dans cet ordre :

```powershell
Set-Location Backend\eureka-server
.\mvnw.cmd spring-boot:run
```

```powershell
Set-Location Backend\microservices\candidat-service
.\mvnw.cmd spring-boot:run
```

```powershell
Set-Location Backend\microservices\job-service
.\mvnw.cmd spring-boot:run
```

```powershell
Set-Location Backend\microservices\candidature-service
..\candidat-service\mvnw.cmd -f pom.xml spring-boot:run
```

```powershell
Set-Location Backend\api-gateway
.\mvnw.cmd spring-boot:run
```

Le profil `dynamic` est le profil par défaut de la Gateway et résout les routes `lb://` via Eureka. Les profils `dynamic-class`, `static` et `static-props` conservent leurs configurations de démonstration.

Les services optionnels inchangés se lancent depuis leur répertoire :

```powershell
Set-Location Backend\microservices\meeting-service
npm install
node server.js
```

```powershell
Set-Location Backend\microservices\notification-service
pip install flask py_eureka_client
python app.py
```

## Endpoints

| Méthode | URL | Description |
|---|---|---|
| GET | `/candidats`, `/candidats/{id}` | Endpoints de démonstration Candidat conservés |
| GET | `/mic1/candidates/{id}` | Contrat candidat utilisé par Feign |
| GET | `/jobs`, `/jobs/{id}` | Endpoints de démonstration Job conservés |
| POST | `/api/jobs` | Créer une offre (201), persistée puis publiée sur RabbitMQ |
| GET | `/api/jobs/{id}` | Détail métier d'une offre |
| PATCH | `/api/jobs/{id}/availability?available=false` | Modifier la disponibilité |
| GET | `/mic3/candidature/applications` | Lister; filtres `candidateId` et `jobId` optionnels |
| GET | `/mic3/candidature/applications/{id}` | Détail enrichi avec candidat et offre |
| POST | `/mic3/candidature/applications` | Créer une candidature (201) |
| PUT | `/mic3/candidature/applications/{id}` | Modifier motivation et/ou date |
| DELETE | `/mic3/candidature/applications/{id}` | Supprimer (204) |

La Gateway expose également `/mic3/candidature/**` sur `http://localhost:8080`; les endpoints sont accessibles directement sur `http://localhost:8085`.

### Exemples JSON

```json
{
  "id": 1,
  "firstname": "Badia",
  "lastname": "Abouhdid",
  "email": "badia@example.com",
  "address": {
    "id": 1,
    "street": "Avenue Habib Bourguiba",
    "houseNumber": "12B",
    "zipCode": "1001",
    "candidateId": 1
  }
}
```

```json
{
  "id": 1,
  "name": "Développeur Java",
  "description": "Développement d'applications Java et Spring Boot",
  "available": true,
  "date": "2026-12-02"
}
```

Création d'une candidature :

```json
{
  "candidateId": 1,
  "jobId": 2,
  "motivation": "Je suis très intéressé par cette offre.",
  "applicationDate": "2026-12-02"
}
```

## Scénarios de vérification

Avec Eureka, Candidat, Job et Candidature lancés, les exemples suivants ciblent directement les services :

```powershell
$body = '{"candidateId":1,"jobId":2,"motivation":"Je suis très intéressé par cette offre.","applicationDate":"2026-12-02"}'
Invoke-RestMethod -Method Post -Uri http://localhost:8085/mic3/candidature/applications -ContentType 'application/json' -Body $body
Invoke-RestMethod http://localhost:8085/mic3/candidature/applications
Invoke-RestMethod http://localhost:8085/mic3/candidature/applications/1
```

Une seconde création du même couple renvoie `409`; un candidat ou job inconnu renvoie `404`; un job désactivé renvoie `409`; une date future renvoie `400`.

```powershell
Invoke-RestMethod -Method Patch -Uri 'http://localhost:8082/api/jobs/1/availability?available=false'
```

```powershell
$update = '{"motivation":"Motivation mise à jour","applicationDate":"2026-12-02"}'
Invoke-RestMethod -Method Put -Uri http://localhost:8085/mic3/candidature/applications/1 -ContentType 'application/json' -Body $update
Invoke-RestMethod -Method Delete -Uri http://localhost:8085/mic3/candidature/applications/1
```

Tableau de bord Eureka : <http://localhost:8761>. Les services à observer sont `CANDIDAT-SERVICE`, `JOB-SERVICE` et `CANDIDATURE-SERVICE`.

| URL | Description |
|---|---|
| <http://localhost:8761/eureka/apps> | Registre Eureka au format JSON |
| <http://localhost:8080/actuator/gateway/routes> | Routes actives de la Gateway |
| <http://localhost:8081/actuator/health> | Santé de Candidat |
| <http://localhost:8082/actuator/health> | Santé de Job |
| <http://localhost:8083/> | Service Meeting |
| <http://localhost:8086/health> | Santé de Notification |

## Communication asynchrone avec RabbitMQ

### Objectif

Lorsqu'une offre d'emploi est créée, `job-service` la persiste dans MySQL puis publie un message dans RabbitMQ. `candidat-service` consomme ce message et affiche la notification dans sa console. Aucun appel REST direct n'est effectué entre les deux services.

```text
POST /api/jobs
      |
      v
 job-service (8082) --save()--> MySQL (jobboard.job)
      |
      +--convertAndSend("jobQueue", "Nouvelle offre disponible : <nom>")--> RabbitMQ (5672)
                                                                              |
                                                                              v
                                                                   candidat-service (8081)
                                                                   @RabbitListener -> console
```

Le message est une simple chaîne de caractères : `Nouvelle offre disponible : <nom de l'offre>`. Il est publié uniquement après le retour de `save()` ; il n'existe pas de transaction distribuée entre MySQL et RabbitMQ (voir [Limites](#limites)).

### Prérequis

Versions réellement utilisées et testées :

- RabbitMQ 4.4.1 avec Erlang/OTP 29.1.3 ;
- plugin `rabbitmq_management` activé : `rabbitmq-plugins enable rabbitmq_management` ;
- MySQL 9.4.0 sur `localhost:3306`, base `jobboard`, utilisateur `jobboard` / `jobboard` ;
- Java 21 ;
- Swagger UI via `springdoc-openapi-starter-webmvc-ui` 3.2.1 (job-service) : <http://localhost:8082/swagger-ui/index.html>, OpenAPI sur <http://localhost:8082/v3/api-docs>.

Le broker écoute sur `localhost:5672` et l'interface de gestion sur <http://localhost:15672> avec les identifiants par défaut `guest` / `guest`.

La base et l'utilisateur MySQL peuvent être créés une fois avec :

```sql
CREATE DATABASE IF NOT EXISTS jobboard;
CREATE USER IF NOT EXISTS 'jobboard'@'localhost' IDENTIFIED BY 'jobboard';
GRANT ALL PRIVILEGES ON jobboard.* TO 'jobboard'@'localhost';
FLUSH PRIVILEGES;
```

Les paramètres de connexion Job peuvent être surchargés avec `JOB_DB_URL`, `JOB_DB_USERNAME` et `JOB_DB_PASSWORD`.

### Configuration

`job-service/src/main/resources/application.properties` :

```properties
spring.datasource.url=${JOB_DB_URL:jdbc:mysql://localhost:3306/jobboard?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC}
spring.datasource.username=${JOB_DB_USERNAME:jobboard}
spring.datasource.password=${JOB_DB_PASSWORD:jobboard}
spring.jpa.hibernate.ddl-auto=update

spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
```

`candidat-service/src/main/resources/application.properties` contient les mêmes propriétés `spring.rabbitmq.*`.

Côté Job, `JobProducer` publie avec `RabbitTemplate#convertAndSend`. Côté Candidat, `RabbitMQConfig` déclare la file durable :

```java
@Bean
public Queue jobQueue() {
    return new Queue("jobQueue", true);
}
```

et `JobConsumer` l'écoute avec `@RabbitListener(queues = RabbitMQConfig.JOB_QUEUE)`.

### Démarrage

Ordre recommandé, une commande par terminal :

1. MySQL (port 3306) ;
2. RabbitMQ (ports 5672 et 15672) ;
3. Eureka :
   ```powershell
   Set-Location Backend\eureka-server
   .\mvnw.cmd spring-boot:run
   ```
4. Candidat :
   ```powershell
   Set-Location Backend\microservices\candidat-service
   .\mvnw.cmd spring-boot:run
   ```
5. Job :
   ```powershell
   Set-Location Backend\microservices\job-service
   .\mvnw.cmd spring-boot:run
   ```

Candidat peut aussi démarrer après Job : la file étant durable, les messages attendent un consommateur.

### Vérification de la file

Dans RabbitMQ Management : <http://localhost:15672/#/queues/%2F/jobQueue>. La page doit afficher `durable: true`, `Consumers 1` et, au repos, `Messages 0`.

Contrôle par API (PowerShell) :

```powershell
$auth = @{ Authorization = 'Basic ' + [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes('guest:guest')) }
Invoke-RestMethod -Uri 'http://localhost:15672/api/queues/%2F/jobQueue' -Headers $auth |
    Select-Object name, durable, consumers, messages_ready, messages
```

### Test de bout en bout

Avec les deux services démarrés :

```powershell
$body = @{
  name        = 'Développeur Java Spring'
  description = "Offre créée pour l'atelier RabbitMQ"
  available   = $true
  date        = '2026-12-09'
} | ConvertTo-Json

Invoke-WebRequest -UseBasicParsing -Method Post -Uri 'http://localhost:8082/api/jobs' `
    -ContentType 'application/json; charset=utf-8' `
    -Body ([Text.Encoding]::UTF8.GetBytes($body))
```

Résultat observé : `HTTP 201` et une réponse du type :

```json
{"id":10,"name":"Développeur Java Spring","description":"Offre créée pour l'atelier RabbitMQ","available":true,"date":"2026-12-09"}
```

Log attendu dans la console Job :

```text
Notification envoyée à RabbitMQ : Nouvelle offre disponible : Développeur Java Spring
```

Log attendu dans la console Candidat :

```text
===========================
    NOUVELLE NOTIFICATION
===========================
Nouvelle offre disponible : Développeur Java Spring
===========================
Notification recue depuis RabbitMQ : Nouvelle offre disponible : Développeur Java Spring
```

La ligne est enregistrée dans MySQL (`select * from jobboard.job;`) avant la publication.

### Test de mise en mémoire tampon (Scénario 2)

1. Arrêter `candidat-service` (le port 8081 doit être libéré).
2. Créer une offre via Swagger (`POST /api/jobs` sur <http://localhost:8082/swagger-ui/index.html>) : la réponse reste `201`.
3. Dans RabbitMQ Management, la file `jobQueue` affiche `Consumers 0` et `Ready 1`.
4. Redémarrer `candidat-service` : le message est consommé immédiatement, la console affiche la notification et la file revient à `Messages 0` avec `Consumers 1`.

Ce scénario a été exécuté avec l'offre `Data Analyst` ; il est illustré par les captures `Screenshots/RabbitMQ-Workshop/scenario-2/`.

### Tests automatisés

```powershell
Set-Location Backend\microservices\job-service
.\mvnw.cmd test

Set-Location ..\candidat-service
.\mvnw.cmd test
```

Résultats : `job-service` 6/6 tests, `candidat-service` 2/2 tests. Les tests utilisent H2 et désactivent le démarrage du listener RabbitMQ (`spring.rabbitmq.listener.simple.auto-startup=false`) : aucun broker ni serveur MySQL réel n'est requis.

### Captures

Les captures sont organisées par scénario dans [`Screenshots/RabbitMQ-Workshop/`](Screenshots/RabbitMQ-Workshop/README.md) :

| Scénario | Fichier | Contenu |
|---|---|---|
| 1 - Création via Swagger | `scenario-1/01-swagger-post-job.png` | `POST /api/jobs` via Swagger : corps, `Execute`, réponse `201` |
| 1 - Création via Swagger | `scenario-1/02-swagger-response-201.png` | Réponse `201` et body JSON du `JobResponse` |
| 1 - Broker | `scenario-1/03-broker-reception-message.png` | File `jobQueue` : message publié puis consommé (graphe de taux) |
| 1 - Consumer | `scenario-1/04-candidat-notification.png` | Notification reçue par Candidat |
| 2 - Consumer arrêté | `scenario-2/05-consumer-arrete.png` | Consumer arrêté (aucune écoute sur le port 8081) |
| 2 - Création pendant arrêt | `scenario-2/06-swagger-post-job.png` | `POST /api/jobs` via Swagger pendant l'arrêt : réponse `201` |
| 2 - File en attente | `scenario-2/07-broker-message-en-attente.png` | File `jobQueue` : `Ready 1` / `Consumers 0` |
| 2 - Consommation | `scenario-2/08-candidat-consommation.png` | Notification reçue après redémarrage du consumer |
| 2 - Suppression | `scenario-2/09-broker-message-supprime.png` | File `jobQueue` : `Consumers 1` / `Ready 0` / `messages 0` |

### Limites

- Pas d'atomicité entre la persistance MySQL et la publication RabbitMQ : `save()` peut réussir puis la publication échouer (pas de pattern outbox ni de transaction distribuée).
- Le message est une chaîne simple, sans DTO JSON ni identifiant d'offre.
- La file est déclarée durable ; la reprise des messages après un redémarrage complet du broker n'a pas été testée.
- Candidat se contente d'écrire dans la console : aucun endpoint REST de notification n'a été ajouté.
- Un seul consommateur est utilisé ; aucun mécanisme de retry/DLQ n'est configuré.

## Équipe

- Farah Shimi
- Mohamed saad
- Hyathem ben Messaoud
- Wajih soussou
