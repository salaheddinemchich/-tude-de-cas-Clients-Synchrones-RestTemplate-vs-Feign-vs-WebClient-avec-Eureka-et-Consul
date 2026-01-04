# Microservices Lab: Rapport et Résultats Attendus

Ce document résume les résultats logiques attendus et fournit un modèle pour l'analyse des tests de performance et de résilience.

## Architecture
- **Service Voiture** (`car-service`, Port 8081): Simule une latence de 50ms.
- **Service Client** (`client-service`, Port 8082): Appelle Voiture via RestTemplate, Feign, et WebClient.
- **Discovery**: Eureka (8761) ou Consul (8500).

---

## 1. Résultats Logiques Attendus (Partie G)

### Tableau 1 — Performance (Estimation Logique)
| Méthode | Latence Moyenne (ms) | Débit (req/s) | Observation |
|:--- |:---:|:---:|:--- |
| **RestTemplate** | 55ms | Moyen | Bloquant (1 thread = 1 requête). Plafonne vite si threads limités. |
| **Feign** | 60ms | Moyen | Légère surcouche sur HTTP, très similaire à RestTemplate mais code plus propre. |
| **WebClient** | 55ms | Élevé | **Attention**: Ici utilisé en mode bloquant (`block()`), donc perf similaire à RestTemplate. En mode non-bloquant, le débit serait bien supérieur. |

> **Note**: Le temps de réponse minimum est borné par le `Thread.sleep(50)` du service voiture.

### Tableau 2 — Résilience (Scénarios de Panne)

#### F1. Panne Service Voiture
- **Action**: Arrêt processus `car-service`.
- **Résultat Immédiat**:
  - RestTemplate: `500 Internal Server Error` (Connection refused/Time out).
  - Feign: Exception `FeignException` ou `RetryableException`.
  - WebClient: `WebClientRequestException`.
- **Conclusion**: Sans Circuit Breaker (Resilience4j), l'échec est total et immédiat pour les 3 clients.

#### F2. Panne Serveur Discovery (Eureka/Consul)
- **Action**: Arrêt Eureka/Consul pendant que les services tournent.
- **Résultat**:
  - Les appels **continuent de fonctionner** pendant un certain temps.
  - Pourquoi ? Les clients (Ribbon/Spring Cloud LoadBalancer) possèdent un **cache local** de la liste des instances.
  - Si le cache expire avant le redémarrage du discovery : Échec de résolution de nom (`UnknownHostException`).

#### F3. Panne Service Client
- **Action**: Arrêt `client-service`.
- **Résultat**: Plus de réponse sur le port 8082. Au redémarrage, il doit se ré-enregistrer auprès du Discovery Server.

---

## 2. Analyse et Discussion (Partie H)

### Comparaison des Clients
1.  **Simplicité du Code**:
    - **Gagnant**: **Feign**. C'est une interface déclarative. Très peu de code "boilerplate".
    - **Perdant**: RestTemplate (verbeux) et WebClient (complexe si on n'est pas habitué à la programmation réactive).

2.  **Performance**:
    - Sur ce lab synchrone, les 3 se valent (~50-60ms).
    - Pour des très fortes charges (>1000 req/s), **WebClient** (en mode réactif pur) serait largement supérieur car il ne bloque pas un thread par requête.

3.  **Impact du Discovery (Eureka vs Consul)**:
    - **Latence**: Aucune différence notable. La résolution se fait en local (client-side load balancing).
    - **Fonctionnalités**: Consul offre plus (Key/Value store, Health Checks plus poussés) qu'Eureka qui fait juste du Discovery.

### Conclusion Générale
Pour un système bloquant standard, **Feign** est souvent préféré pour sa simplicité. Pour un système haute performance ou streaming, **WebClient** est indispensable.
