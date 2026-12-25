package joueurs;

/**
 * Joueur contrôlé par l'ordinateur.
 */
public class JoueurVirtuel extends Joueur {
	
	
	private static final long serialVersionUID = 1L;

	/**
	 * Crée un joueur virtuel.
	 * @param nom son nom
	 * @param strategie sa stratégie
	 */
	public JoueurVirtuel(String nom, StrategieJeu strategie) {
		super(nom, strategie);
	}
	
}
