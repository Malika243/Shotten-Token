package cartes;

import java.util.List;

/**
 * Porte-Bouclier : carte Clan de valeur 1, 2 ou 3 dont on choisit la couleur et la valeur
 * à la revendication.
 */
public class PorteBouclier extends TroupeElite {

	private static final long serialVersionUID = 1L;

	@Override
	public List<Integer> valeursPossibles() {
		return List.of(1, 2, 3);
	}

	@Override
	public String getNom() {
		return "Porte-Bouclier";
	}
}
