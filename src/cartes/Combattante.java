package cartes;

import java.io.Serializable;

/**
 * Carte pouvant être posée dans une formation.
 */
public interface Combattante extends Serializable {
	/**
	 * Donne la valeur de la carte.
	 * @return la valeur
	 */
	public int getValeur();
	/**
	 * Donne la couleur de la carte.
	 * @return la couleur
	 */
	public Couleur getCouleur();

}
