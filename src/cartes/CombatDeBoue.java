package cartes;

import plateau.RegleCombatDeBoue;
import plateau.RegleRevendication;

/**
 * Combat de Boue : pour revendiquer la borne, il faut poser quatre cartes de chaque côté.
 */
public class CombatDeBoue extends ModeCombat {

	private static final long serialVersionUID = 1L;
	/** Nombre de cartes par formation avec ce mode. */
	public static final int TAILLE_FORMATION = 4;

	@Override
	public RegleRevendication creerRegle() {
		return new RegleCombatDeBoue();
	}

	@Override
	public int getTailleFormation() {
		return TAILLE_FORMATION;
	}

	@Override
	public String getNom() {
		return "Combat de Boue";
	}
}
