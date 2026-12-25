package partie;

/**
 * Vue qui suit le déroulement de la partie (patron Observateur, utile pour le MVC).
 */
public interface ObservateurPartie {

	/**
	 * Un événement est à annoncer (coup joué, borne revendiquée, fin de manche...).
	 *
	 * @param partie  la partie observée
	 * @param message le texte de l'événement
	 */
	void evenement(Partie partie, String message);
}