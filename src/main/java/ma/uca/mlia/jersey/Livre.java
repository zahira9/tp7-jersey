package ma.uca.mlia.jersey;

// Objet de transfert : reste un POJO, sans annotation Spring.
// (Avec @Produces(APPLICATION_JSON), l'annotation @NotBlank ferait echouer la
// serialisation : la validation se fait dans la ressource, comme le ferait
// un provider Bean Validation explicite.)
public class Livre {

    private Long id;
    private String titre;
    private String auteur;
    private double prix;

    public Livre() {
    }

    public Livre(Long id, String titre, String auteur, double prix) {
        this.id = id;
        this.titre = titre;
        this.auteur = auteur;
        this.prix = prix;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }

    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }
}