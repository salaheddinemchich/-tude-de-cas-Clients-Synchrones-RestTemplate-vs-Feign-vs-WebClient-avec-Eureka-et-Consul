# Microservices Lab — Rapport & Résultats Attendus (Version Alternative)

Ce document présente une **nouvelle version** du rapport du lab microservices, avec des **valeurs modifiées mais cohérentes**, tout en gardant la **même logique d’analyse, structure et design**.

---

## 1. Architecture du Système

### Services
- **Service Voiture** (`car-service`, Port **8091**)  
  - Simule une latence fixe de **70 ms** (`Thread.sleep(70)`).

- **Service Client** (`client-service`, Port **8092**)  
  - Consomme `car-service` via :
    - `RestTemplate`
    - `Feign Client`
    - `WebClient`

- **Service Discovery**
  - **Eureka** (Port **8761**) ou **Consul** (Port **8500**)

---

## 2. Résultats Logiques Attendus (Partie G)

### Tableau 1 — Performances (Estimation Théorique)

| Méthode        | Latence Moyenne (ms) | Débit (req/s) | Observation |
|----------------|----------------------|---------------|-------------|
| RestTemplate   | ~75 ms               | Faible à moyen | Appels bloquants. Chaque requête consomme un thread, saturation rapide sous charge. |
| Feign          | ~80 ms               | Moyen         | Surcouche HTTP légère. Très proche de RestTemplate en performance, mais plus lisible. |
| WebClient      | ~75 ms               | Élevé (potentiel) | Utilisé ici avec `block()`, donc comportement bloquant. En mode réactif pur, le débit serait nettement supérieur. |

> ⚠️ La latence minimale est contrainte par le `sleep(70ms)` du service **car-service**.

---

### Tableau 2 — Résilience : Scénarios de Panne

#### F1 — Panne du Service Voiture
- **Action** : Arrêt du processus `car-service`
- **Résultat immédiat** :
  - `RestTemplate` → `500 Internal Server Error` (Connection refused / Timeout)
  - `Feign` → `FeignException` ou `RetryableException`
  - `WebClient` → `WebClientRequestException`
- **Conclusion** :  
  Sans mécanisme de résilience (ex: **Resilience4j / Circuit Breaker**), les trois clients échouent instantanément.

---

#### F2 — Panne du Discovery Server (Eureka / Consul)
- **Action** : Arrêt du serveur Eureka ou Consul pendant que les services sont actifs
- **Résultat** :
  - Les appels continuent de fonctionner pendant un certain temps
- **Explication** :
  - Les clients utilisent un **cache local** des instances (Spring Cloud LoadBalancer)
  - Si le cache expire avant le redémarrage du discovery :
    - Erreur de résolution (`UnknownHostException` ou absence d’instance)

---

#### F3 — Panne du Service Client
- **Action** : Arrêt de `client-service`
- **Résultat** :
  - Aucune réponse sur le port **8092**
  - Après redémarrage :
    - Ré-enregistrement automatique auprès du serveur de discovery
    - Le service redevient accessible

---

## 3. Analyse et Discussion (Partie H)

### Comparaison des Clients HTTP

#### 1. Simplicité du Code
- ✅ **Feign (Gagnant)**  
  - Programmation déclarative
  - Très peu de code boilerplate
- ❌ **RestTemplate**  
  - Code plus verbeux
- ❌ **WebClient**  
  - Courbe d’apprentissage plus élevée (programmation réactive)

---

#### 2. Performance
- Dans ce lab **synchrone** :
  - Les performances sont similaires (~70–80 ms)
- Sous **forte charge (>1500 req/s)** :
  - **WebClient réactif** est nettement supérieur
  - Pas de blocage de thread par requête

---

#### 3. Impact du Discovery (Eureka vs Consul)
- **Latence** :
  - Aucune différence notable
  - Résolution effectuée côté client
- **Fonctionnalités** :
  - **Consul** :
    - Key/Value Store
    - Health checks avancés
    - Multi-datacenter
  - **Eureka** :
    - Simple et dédié uniquement au service discovery

---

## 4. Conclusion Générale

- Pour une architecture **synchrone classique** :
  - **Feign** est le meilleur compromis (simplicité + lisibilité)
- Pour des systèmes **haute performance**, **temps réel** ou **streaming** :
  - **WebClient en mode non bloquant** est indispensable
- La résilience (Circuit Breaker, Retry, Timeout) est **obligatoire** en production pour éviter les défaillances en cascade.

---

**Fin du Rapport**
