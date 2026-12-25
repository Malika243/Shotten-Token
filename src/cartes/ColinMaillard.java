package cartes;

import plateau.RegleColinMaillard;
import plateau.RegleRevendication;

/**
 * Colin-Maillard : pour revendiquer la borne, on additionne uniquement la valeur des
 * cartes posées, sans tenir compte des combinaisons.
 */
public class ColinMaillard extends ModeCombat {

	private static final long serialVersionUID = 1L;
	/** Nombre de cartes par formation avec ce mode. */
	public static final int TAILLE_FORMATION = 3;

	@Override
	public RegleRevendication creerRegle() {
		return new RegleColinMaillard();
	}

	@Override
	public int getTailleFormation() {
		return TAILLE_FORMATION;
	}

	@Override
	public String getNom() {
		return "Colin-Maillard";
	}
}
