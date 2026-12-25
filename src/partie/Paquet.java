package partie;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import cartes.Carte;

/**
 * Pile de cartes : pioche Clan, pioche Tactique ou défausse. Le dessus de la pile
 * est le début de la liste.
 */
public class Paquet implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * Cartes du paquet.
	 */
	private final LinkedList<Carte> cartes;

	/**
	 * Crée un paquet.
	 * @param cartes les cartes initiales
	 */
	public Paquet (LinkedList<Carte> cartes) {
		this.cartes=cartes;
	}
	/**
	 * Indique si le paquet est vide.
	 * @return true s'il est vide
	 */
	public boolean estVide() {
		return this.cartes.isEmpty();
	}

	/**
	 * Donne le nombre de cartes.
	 * @return ce nombre
	 */
	public int taille() {
		return this.cartes.size();
	}

	/**
	 * Place une carte sur le paquet.
	 * @param carte la carte
	 */
	public void ajouterDessus(Carte carte) {
		this.cartes.addFirst(carte);
	}

	/**
	 * Place une carte sous le paquet.
	 * @param carte la carte
	 */
	public void ajouterDessous(Carte carte) {
		this.cartes.addLast(carte);
	}

	/**
	 * Retire et renvoie la carte du dessus.
	 */
	public Carte piocher() {
		return this.cartes.removeFirst();
	}

	/**
	 * Mélange le paquet.
	 */
	public void melanger() {
		Collections.shuffle(this.cartes);
	}

	/**
	 * Retire toutes les cartes.
	 */
	public void vider() {
		this.cartes.clear();
	}

	/**
	 * Donne les cartes du paquet.
	 * @return les cartes
	 */
	public List<Carte> getCartes() {
		return Collections.unmodifiableList(this.cartes);
	}
}
