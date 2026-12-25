package plateau;

public class RegleColinMaillard implements RegleRevendication {

	private static final long serialVersionUID = 1L;

	@Override
	public Combinaison evaluer(Formation formation) {
		return new Combinaison(TypeCombinaison.SOMME, formation.getSomme(), formation.getOrdreCompletion());
	}
}
