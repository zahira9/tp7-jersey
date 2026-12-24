# TP 7 — Services REST avec JAX-RS / Jersey

**Cours :** Architecture Microservices — Services Web RESTful avec Spring MVC

**Objectif :** développer la même ressource REST qu'au TP 8, mais avec le **standard
Jakarta REST (JAX-RS)** implémenté par **Jersey**, puis comparer les deux approches.

> Le lab (161) est protégé par connexion ; ce TP s'appuie sur son titre officiel :
> **« TP 7 : JAXRS / Jersey »**.

---

## Capture d'exécution

Appels réels sur `http://localhost:8097/api/livres` :

![API JAX-RS](screenshots/tp7-api.png)

---

## 1. Principe

JAX-RS est une **spécification** (annotations standard, package `jakarta.ws.rs`).
Il faut un **moteur** pour l'exécuter : Jersey (la référence), RESTEasy ou Apache CXF.
Ici, Jersey est servi par le Tomcat de Spring Boot, **en parallèle** du `DispatcherServlet` :

```java
@Bean
ServletRegistrationBean<ServletContainer> jerseyServlet() {
    var config = new ResourceConfig().packages("ma.uca.mlia.jersey");
    return new ServletRegistrationBean<>(new ServletContainer(config), "/api/*");
}
```

Les classes du package sont des **ressources JAX-RS**, pas des contrôleurs Spring.

---

## 2. Correspondance des annotations

| Besoin | JAX-RS (Jersey) | Spring MVC (TP 8) |
|---|---|---|
| déclarer une ressource | `@Path("/livres")` | `@RequestMapping("/api/etudiants")` |
| verbe | `@GET`, `@POST`, `@PUT`, `@DELETE` | `@GetMapping`, `@PostMapping`… |
| négociation | `@Produces`, `@Consumes` | `produces`, `consumes` |
| paramètre d'URL | `@PathParam` | `@PathVariable` |
| paramètre de requête | `@QueryParam` | `@RequestParam` |
| corps JSON | paramètre nu (`Livre livre`) | `@RequestBody` |
| réponse détaillée | `Response.status(...).entity(...).build()` | `ResponseEntity` |
| URL de la ressource créée | `@Context UriInfo` | `ServletUriComponentsBuilder` |

### La ressource réalisée

| Méthode | Chemin | Statuts |
|---|---|---|
| GET | `/api/livres?auteur=` | 200 |
| GET | `/api/livres/{id}` | 200 / **404 JSON** |
| POST | `/api/livres` | **201** + `Location` / 400 si titre vide |
| PUT | `/api/livres/{id}` | 200 / 404 |
| DELETE | `/api/livres/{id}` | **204** / 404 |

---

## 3. Les deux pièges rencontrés (et pourquoi ils comptent)

### a) Le cycle de vie de la ressource : `PER_REQUEST` par défaut

Symptômes : le `POST` renvoie `201` avec `id=101`, puis `PUT /livres/101` répond **404**.

Cause : sans annotation, **Jersey crée une nouvelle instance de la ressource à chaque
requête**. La `Map` en mémoire était donc réinitialisée entre deux appels — l'état
n'existe que le temps d'une requête.

Correctif : `@Singleton` sur la classe (`jakarta.inject.Singleton`), comme un service
Spring (`@Service` est un singleton par défaut).

> En production, un singleton en mémoire n'est pas non plus une solution : il faut
> externaliser l'état (base de données) dès que plusieurs instances de service tournent.

### b) `@Consumes` et les requêtes sans corps

`DELETE` envoyait un `Content-Type: application/json` vide et recevait **415
Unsupported Media Type** : la classe déclarait `@Consumes(APPLICATION_JSON)`, donc Jersey
attendait un corps JSON. Correctif : déclarer `@Consumes` **sur les méthodes qui ont un
corps** (`POST`, `PUT`) et non sur toute la classe.

---

## 4. Vérifications

**Tests** (`mvn clean verify`) — ce sont de **vrais appels HTTP** (`TestRestTemplate`),
car `MockMvc` ne connaît que Spring MVC et ne verrait pas les routes Jersey :

```
Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Cas couverts : liste, filtre par `@QueryParam`, lecture par `@PathParam`, 404 JSON,
création 201 + `Location`, titre vide → 400, modification puis suppression (204, puis 404).

**Appels réels** :

```
POST   /api/livres            -> 201  Location: http://localhost:8097/api/livres/101
PUT    /api/livres/101        -> 200  {"id":101,"titre":"Algebre (2e ed.)",...}
DELETE /api/livres/101        -> 204
GET    /api/livres/101        -> 404  {"status":404,"message":"Livre 101 introuvable"}
GET    /api/livres?auteur=Saint-Exupery -> 200
```

---

## 5. JAX-RS ou Spring MVC ?

| Critère | JAX-RS / Jersey | Spring MVC |
|---|---|---|
| Standard | oui (Jakarta EE) — portable entre serveurs | non, spécifique à Spring |
| Intégration Spring Boot | correcte, mais servlet supplémentaire | native |
| Écosystème (validation, sécurité, doc) | via spécifications | très homogène |
| Typique en entreprise | serveurs Java EE / Payara, WildFly | applications Spring Boot |

Le choix se fait surtout par **écosystème existant** : un service Spring Boot utilise
naturellement `@RestController` ; un service déployé sur un serveur Jakarta EE peut
préférer JAX-RS. Les deux exposent la même API REST/JSON.