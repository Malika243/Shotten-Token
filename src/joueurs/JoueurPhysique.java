package joueurs;


/**
 * Joueur humain.
 */
public class JoueurPhysique extends Joueur  {

	
	private static final long serialVersionUID = 1L;

	/**
	 * Crée un joueur humain.
	 * @param nom son nom
	 * @param strategie sa stratégie
	 */
	public JoueurPhysique(String nom, StrategieJeu strategie) {
		super(nom, strategie);
	}
	

}
