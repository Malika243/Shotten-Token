package joueurs;

import cartes.Carte;
import plateau.Borne;

/**
 * Stratégie qui privilégie les bornes où l'adversaire est le plus avancé.
 */
public class StrategieDefensive extends StrategieParScore {
	
	private static final long serialVersionUID = 1L;

	@Override
	public int scorer(Carte carte, Borne borne, Joueur joueur) {
		return 10 * this.nbCartesAdverses(borne, joueur) + this.valeurDe(carte);
	}

}
