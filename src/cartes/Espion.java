package cartes;

import java.util.List;

/**
 * Espion : carte Clan de valeur 7 dont on choisit la couleur à la revendication.
 */
public class Espion extends TroupeElite {

	private static final long serialVersionUID = 1L;
	/** Valeur fixe de l'Espion. */
	public static final int VALEUR = 7;

	@Override
	public List<Integer> valeursPossibles() {
		return List.of(VALEUR);
	}

	@Override
	public String getNom() {
		return "Espion";
	}
}
