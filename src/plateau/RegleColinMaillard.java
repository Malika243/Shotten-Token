package plateau;

/**
 * Règle Colin-Maillard : seule la somme compte.
 */
public class RegleColinMaillard implements RegleRevendication {

	private static final long serialVersionUID = 1L;

	/**
	 * Évalue la formation par sa somme.
	 * @param formation la formation
	 * @return la combinaison
	 */
	@Override
	public Combinaison evaluer(Formation formation) {
		return new Combinaison(TypeCombinaison.SOMME, formation.getSomme(), formation.getOrdreCompletion());
	}
}
