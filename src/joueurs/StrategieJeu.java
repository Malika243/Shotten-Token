package joueurs;

import java.io.Serializable;
import java.util.List;

import cartes.Carte;
import partie.Paquet;
import partie.Partie;
import plateau.Plateau;

/**
 * Façon de jouer d'un joueur (patron Stratégie).
 */
public interface StrategieJeu extends Serializable {

	/**
	 * Choisit l'action à jouer ce tour-ci.
	 */
	Action choisirAction(Joueur joueur, Partie partie);

	/**
	 * Choisit les cartes à remettre sous les pioches (Chasseur de Tête).
	 */
	List<Carte> cartesARemettre(Joueur joueur, int nombre);

	/**
	 * Choisit les positions (0 à 8) des bornes que le joueur tente de revendiquer.
	 */
	List<Integer> choisirRevendications(Joueur joueur, Plateau plateau);

	/**
	 * Choisit la pioche où piocher. Par défaut : au hasard, proportionnellement au nombre
	 * de cartes restant dans chaque pioche.
	 *
	 * @return la pioche choisie, ou <code>null</code> si les deux sont vides
	 */
	default Paquet choisirPioche(Joueur joueur, Partie partie) {
		int clan = partie.getPioche().taille();
		int tactique = partie.getPiocheTactique().taille();
		if (clan + tactique == 0) {
			return null;
		}
		return Math.random() * (clan + tactique) < clan ? partie.getPioche() : partie.getPiocheTactique();
	}
}
