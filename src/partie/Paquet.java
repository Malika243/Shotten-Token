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
	private final LinkedList<Carte> cartes;

	public Paquet (LinkedList<Carte> cartes) {
		this.cartes=cartes;
	}
	public boolean estVide() {
		return this.cartes.isEmpty();
	}

	public int taille() {
		return this.cartes.size();
	}

	public void ajouterDessus(Carte carte) {
		this.cartes.addFirst(carte);
	}

	public void ajouterDessous(Carte carte) {
		this.cartes.addLast(carte);
	}

	/**
	 * Retire et renvoie la carte du dessus.
	 */
	public Carte piocher() {
		return this.cartes.removeFirst();
	}

	public void melanger() {
		Collections.shuffle(this.cartes);
	}

	public void vider() {
		this.cartes.clear();
	}

	public List<Carte> getCartes() {
		return Collections.unmodifiableList(this.cartes);
	}
}
