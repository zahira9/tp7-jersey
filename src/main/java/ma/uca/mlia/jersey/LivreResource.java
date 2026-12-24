package ma.uca.mlia.jersey;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

/**
 * TP 7 - une ressource JAX-RS.
 *
 * Equivalent du @RestController du TP 8, mais avec les annotations standard :
 *   @Path (chemin), @GET/@POST/... (verbes), @Produces/@Consumes (negociation),
 *   @PathParam / @QueryParam (extraction), Response (statut + entites).
 */
@Path("/livres")
@Produces(MediaType.APPLICATION_JSON)
// @Singleton : sans cette annotation, Jersey instancie la ressource a chaque
// requete (cycle PER_REQUEST) et l'etat en memoire serait perdu entre deux appels.
@jakarta.inject.Singleton
public class LivreResource {

    private final Map<Long, Livre> livres = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public LivreResource() {
        livres.put(1L, new Livre(1L, "Le Petit Prince", "Saint-Exupery", 8.50));
        livres.put(2L, new Livre(2L, "Calculs numeriques", "M. Lachgar", 120.0));
    }

    @GET
    public List<Livre> lister(@QueryParam("auteur") String auteur) {
        return livres.values().stream()
                .filter(l -> auteur == null || auteur.equalsIgnoreCase(l.getAuteur()))
                .sorted((a, b) -> Long.compare(a.getId(), b.getId()))
                .toList();
    }

    @GET
    @Path("/{id}")
    public Response parId(@PathParam("id") Long id) {
        Livre l = livres.get(id);
        if (l == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("status", 404, "message", "Livre " + id + " introuvable"))
                    .build();
        }
        return Response.ok(l).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response creer(Livre livre, @Context UriInfo uriInfo) {
        if (livre.getTitre() == null || livre.getTitre().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("status", 400, "message", "Le titre est obligatoire"))
                    .build();
        }
        long id = sequence.incrementAndGet() + 100;
        Livre cree = new Livre(id, livre.getTitre(), livre.getAuteur(), livre.getPrix());
        livres.put(id, cree);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(id)).build();
        return Response.created(location).entity(cree).build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response modifier(@PathParam("id") Long id, Livre livre) {
        if (!livres.containsKey(id)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        Livre maj = new Livre(id, livre.getTitre(), livre.getAuteur(), livre.getPrix());
        livres.put(id, maj);
        return Response.ok(maj).build();
    }

    @DELETE
    @Path("/{id}")
    public Response supprimer(@PathParam("id") Long id) {
        return livres.remove(id) == null
                ? Response.status(Response.Status.NOT_FOUND).build()
                : Response.noContent().build();
    }
}
