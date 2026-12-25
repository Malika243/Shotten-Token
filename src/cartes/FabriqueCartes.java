package cartes;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;

/**
 * Fabrique des jeux de cartes standards de Schotten Totten.
 */
public final class FabriqueCartes implements Serializable{

	private static final long serialVersionUID = 1L;

	/**
	 * Constructeur privé : classe utilitaire non instanciable.
	 */
	private FabriqueCartes() {
		// Classe utilitaire : pas d'instance.
	}

	/**
	 * Crée les 54 cartes Clan (6 couleurs x valeurs de 1 à 9).
	 *
	 * @return la liste des cartes Clan
	 */
	public static List<Carte> creerCartesClan() {
		List<Carte> cartes = new LinkedList<>();
		for (Couleur couleur : Couleur.values()) {
			for (int valeur = CarteClan.VALEUR_MIN; valeur <= CarteClan.VALEUR_MAX; valeur++) {
				cartes.add(new CarteClan(couleur, valeur));
			}
		}
		return cartes;
	}

	/**
	 * Crée les 10 cartes Tactique : 2 Jokers, Espion, Porte-Bouclier, Colin-Maillard,
	 * Combat de Boue, Chasseur de Tête, Stratège, Banshee et Traître.
	 *
	 * @return la liste des cartes Tactique
	 */
	public static List<Carte> creerCartesTactique() {
		List<Carte> cartes = new LinkedList<>();
		cartes.add(new Joker());
		cartes.add(new Joker());
		cartes.add(new Espion());
		cartes.add(new PorteBouclier());
		cartes.add(new ColinMaillard());
		cartes.add(new CombatDeBoue());
		cartes.add(new ChasseurDeTete());
		cartes.add(new Stratege());
		cartes.add(new Banshee());
		cartes.add(new Traitre());
		return cartes;
	}
}
