package ma.uca.mlia.jersey;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

// Test d'integration HTTP reel : Jersey est servi par le conteneur Tomcat,
// donc on ne peut pas utiliser MockMvc (qui ne connait que Spring MVC).
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LivreResourceTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate rest;

    private String url(String path) {
        return "http://localhost:" + port + "/api" + path;
    }

    private ResponseEntity<String> poster(String json) {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        return rest.exchange(url("/livres"), HttpMethod.POST, new HttpEntity<>(json, h), String.class);
    }

    @Test
    void listerLesLivres() {
        ResponseEntity<String> r = rest.getForEntity(url("/livres"), String.class);
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(r.getBody()).contains("Le Petit Prince").contains("Calculs numeriques");
    }

    @Test
    void filtrerParQueryParam() {
        ResponseEntity<String> r = rest.getForEntity(url("/livres?auteur=Saint-Exupery"), String.class);
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(r.getBody()).contains("Le Petit Prince").doesNotContain("Calculs numeriques");
    }

    @Test
    void lireParPathParam() {
        ResponseEntity<String> r = rest.getForEntity(url("/livres/1"), String.class);
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(r.getBody()).contains("\"titre\":\"Le Petit Prince\"");
    }

    @Test
    void identifiantInconnuRetourne404Json() {
        ResponseEntity<String> r = rest.getForEntity(url("/livres/999"), String.class);
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(r.getBody()).contains("\"status\":404");
    }

    @Test
    void creationRetourne201EtLocation() {
        ResponseEntity<String> r = poster("{\"titre\":\"Algebre\",\"auteur\":\"X\",\"prix\":30.0}");
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(r.getHeaders().getLocation()).isNotNull();
        assertThat(r.getBody()).contains("\"titre\":\"Algebre\"");
    }

    @Test
    void titreVideRejete() {
        ResponseEntity<String> r = poster("{\"titre\":\"\",\"auteur\":\"X\",\"prix\":1.0}");
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void modificationEtSuppression() throws Exception {
        ResponseEntity<String> create = poster("{\"titre\":\"Temp\",\"auteur\":\"Y\",\"prix\":5.0}");
        assertThat(create.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        long id = new com.fasterxml.jackson.databind.ObjectMapper()
                .readTree(create.getBody()).get("id").asLong();

        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> put = rest.exchange(url("/livres/" + id), HttpMethod.PUT,
                new HttpEntity<>("{\"titre\":\"Temp modifie\",\"auteur\":\"Y\",\"prix\":6.0}", h), String.class);
        assertThat(put.getStatusCode()).isEqualTo(HttpStatus.OK);

        // DELETE n'a pas de corps : ne pas imposer de Content-Type (sinon 415)
        ResponseEntity<Void> del = rest.exchange(url("/livres/" + id), HttpMethod.DELETE, HttpEntity.EMPTY, Void.class);
        assertThat(del.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        ResponseEntity<String> get = rest.getForEntity(url("/livres/" + id), String.class);
        assertThat(get.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
