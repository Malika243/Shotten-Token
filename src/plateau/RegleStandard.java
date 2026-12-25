package plateau;

public class RegleStandard implements RegleRevendication {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public RegleStandard() {
		
	}

	@Override
	public Combinaison evaluer(Formation formation) {
		return formation.evaluer();
	}

}
