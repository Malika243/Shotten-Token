package plateau;

/**
 * Règle Combat de Boue, pour des formations de quatre cartes.
 */
public class RegleCombatDeBoue implements RegleRevendication {

	private static final long serialVersionUID = 1L;

	/**
	 * Évalue la formation.
	 * @param formation la formation
	 * @return la combinaison
	 */
	@Override
	public Combinaison evaluer(Formation formation) {
		return formation.evaluer();
	}

}
