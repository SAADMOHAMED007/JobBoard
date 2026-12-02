# JobBoard - Microservices

JobBoard combine des microservices Spring Boot avec la découverte Eureka, une API Gateway et des services Node.js/Python existants.

## Architecture

| Service | Identifiant Eureka | Technologie | Port |
|---|---|---|---:|
| Eureka Server | — | Spring Boot | 8761 |
| API Gateway | `api-gateway` | Spring Cloud Gateway | 8080 |
| Candidat | `candidat-service` | Spring Boot MVC | 8081 |
| Job | `job-service` | Spring Boot MVC | 8082 |
| Candidature | `candidature-service` | Spring Boot MVC, OpenFeign, JPA/H2 | 8085 |
| Meeting | `meeting-service` | Node.js / Express | 8083 (2e instance possible : 8084) |
| Notification | `NOTIFICATION-SERVICE` | Python / Flask | 8086 (configurable avec `PORT`) |

Java 21, Spring Boot 4.1.3 et Spring Cloud 2025.1.x sont utilisés pour les applications Java. Candidat et Job conservent leurs endpoints de démonstration existants et fournissent également les contrats métier minimaux nécessaires à Candidature. Ces données sont en mémoire et réinitialisées au redémarrage.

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

## Équipe

- Farah Shimi
- Mohamed saad
- Hyathem ben Messaoud
- Wajih soussou
