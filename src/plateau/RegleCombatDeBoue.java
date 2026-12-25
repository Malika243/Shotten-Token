package plateau;

public class RegleCombatDeBoue implements RegleRevendication {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public Combinaison evaluer(Formation formation) {
		return formation.evaluer();
	}

}
