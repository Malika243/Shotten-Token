package cartes;

import java.util.List;

/**
 * Mercenaire (carte de l'extension Guerriers) : carte Clan de valeur 4, 5 ou 6 dont on
 * choisit la couleur et la valeur à la revendication.
 */
public class Mercenaire extends TroupeElite {

	private static final long serialVersionUID = 1L;

	@Override
	public List<Integer> valeursPossibles() {
		return List.of(4, 5, 6);
	}

	@Override
	public String getNom() {
		return "Mercenaire";
	}
}