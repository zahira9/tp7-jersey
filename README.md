# TP 7 — Services REST avec JAX-RS / Jersey

Même ressource REST que le TP 8, réalisée avec le **standard Jakarta REST (JAX-RS)**
et son implémentation de référence **Jersey**, intégrée à Spring Boot.

📄 **Rapport : [docs/RAPPORT-TP07.md](docs/RAPPORT-TP07.md)**

## Aperçu

![API JAX-RS](docs/screenshots/tp7-api.png)

## Lancer

```powershell
mvn clean verify            # 7 tests (vrais appels HTTP)
java -jar target/tp7-jersey.jar
```

API : <http://localhost:8097/api/livres>

## API

| Méthode | Chemin | Statuts |
|---|---|---|
| GET | `/api/livres?auteur=` | 200 |
| GET | `/api/livres/{id}` | 200 / 404 |
| POST | `/api/livres` | 201 + `Location` |
| PUT | `/api/livres/{id}` | 200 |
| DELETE | `/api/livres/{id}` | 204 |

## Points clés

- Jersey servé par un `ServletRegistrationBean` sur `/api/*`, en parallèle de Spring MVC
- annotations standard : `@Path`, `@GET`, `@PathParam`, `@QueryParam`, `@Produces`, `@Consumes`
- `Response` pour maîtriser statut, entité et en-tête `Location`
- **`@Singleton` obligatoire** : sinon Jersey recrée la ressource à chaque requête et l'état est perdu
- tests via `TestRestTemplate` (MockMvc ne voit pas les routes Jersey)

## Validation

```
Tests run: 7, Failures: 0, Errors: 0  →  BUILD SUCCESS
```