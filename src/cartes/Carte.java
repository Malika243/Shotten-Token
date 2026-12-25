package cartes;

import java.io.Serializable;

/**
 * Classe mère de toutes les cartes du jeu (Clan, Tactique, cartes d'extension).
 */
public abstract class Carte implements Serializable{

	private static final long serialVersionUID = 1L;

	/**
	 * Donne le nom affichable de la carte.
	 *
	 * @return le nom de la carte
	 */
	public abstract String getNom();

	@Override
	public String toString() {
		return getNom();
	}
}
