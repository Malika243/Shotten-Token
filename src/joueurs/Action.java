package joueurs;

import java.io.Serializable;

import partie.Partie;

/**
 * Action qu'un joueur peut effectuer pendant son tour.
 */
public interface Action extends Serializable {

	/**
	 * Exécute l'action.
	 *
	 * @param partie la partie en cours
	 * @param joueur le joueur qui agit
	 * @throws IllegalStateException si l'action n'est pas valide
	 */
	void executer(Partie partie, Joueur joueur);

	/**
	 * Indique si l'action est autorisée par les règles.
	 *
	 * @param partie la partie en cours
	 * @param joueur le joueur qui agit
	 * @return vrai si l'action est valide
	 */
	boolean estValide(Partie partie, Joueur joueur);
}