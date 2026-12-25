package plateau;

/**
 * Règle de base des combinaisons.
 */
public class RegleStandard implements RegleRevendication {
	
	private static final long serialVersionUID = 1L;

	/**
	 * Crée la règle.
	 */
	public RegleStandard() {
		
	}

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
