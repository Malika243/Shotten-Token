
package cartes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Extension personnalisée : regroupe des cartes ajoutées au jeu (par exemple de nouvelles
 * ruses, troupes d'élite ou modes de combat). Les cartes Clan vont dans la pioche Clan,
 * les cartes Tactique dans la pioche Tactique.
 */
public class ExtensionPerso implements Extension {

    private static final long serialVersionUID = 1L;
	/**
	 * Nom de l'extension.
	 */
	private final String nom;
    /**
     * Cartes apportées par l'extension.
     */
    private final List<Carte> cartes = new ArrayList<>();

    /**
     * Crée une extension vide.
     *
     * @param nom le nom de l'extension (non nul)
     * @throws IllegalArgumentException si le nom est nul
     */
    public ExtensionPerso(String nom) {
        if (nom == null) {
            throw new IllegalArgumentException("Le nom ne peut pas être nul.");
        }
        this.nom = nom;
    }

    /**
     * Crée une extension avec des cartes.
     *
     * @param nom    le nom de l'extension
     * @param cartes les cartes de l'extension
     * @throws IllegalArgumentException si la liste ou une carte est nulle
     */
    public ExtensionPerso(String nom, List<? extends Carte> cartes) {
        this(nom);

        if (cartes == null) {
            throw new IllegalArgumentException(
                "La liste ne peut pas être nulle."
            );
        }

        for (Carte carte : cartes) {
            ajouterCarte(carte);
        }
    }

    /**
     * Ajoute une carte à l'extension.
     *
     * @param carte la carte à ajouter (non nulle)
     * @throws IllegalArgumentException si la carte est nulle
     */
    public void ajouterCarte(Carte carte) {
        if (carte == null) {
            throw new IllegalArgumentException(
                "La carte ne peut pas être nulle."
            );
        }
        cartes.add(carte);
    }

    @Override
    public String getNom() {
        return nom;
    }

    @Override
    public List<Carte> getCartes() {
        return Collections.unmodifiableList(cartes);
    }
}
