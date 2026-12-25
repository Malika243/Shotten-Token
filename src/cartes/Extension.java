package cartes;

import java.io.Serializable;
import java.util.List;

/**
 * Extension : un ensemble de nouvelles cartes que le joueur peut choisir d'ajouter à la
 * partie au début de celle-ci.
 */
public interface Extension extends Serializable{

	/**
	 * Donne le nom de l'extension.
	 *
	 * @return le nom de l'extension
	 */
	String getNom();

	/**
	 * Donne les cartes apportées par l'extension.
	 *
	 * @return la liste des cartes de l'extension
	 */
	List<Carte> getCartes();
}
