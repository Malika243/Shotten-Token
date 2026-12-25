package cartes;

import java.util.ArrayList;
import java.util.List;

import joueurs.Joueur;
import partie.Partie;
import plateau.Borne;

/**
 * Joker (2 exemplaires) : carte Clan dont on choisit la couleur et la valeur (1 à 9)
 * à la revendication. Chaque joueur ne peut avoir qu'un seul Joker de son côté de la frontière.
 */
public class Joker extends TroupeElite {

	private static final long serialVersionUID = 1L;

	@Override
	public List<Integer> valeursPossibles() {
		List<Integer> valeurs = new ArrayList<>();
		for (int v = CarteClan.VALEUR_MIN; v <= CarteClan.VALEUR_MAX; v++) {
			valeurs.add(v);
		}
		return valeurs;
	}

	@Override
	public boolean peutEtreJouee(Partie partie, Joueur joueur) {
		return super.peutEtreJouee(partie, joueur) && !aDejaUnJoker(partie, joueur);
	}

	/**
	 * Indique si le joueur a déjà un Joker posé de son côté de la frontière.
	 *
	 * @param partie la partie en cours
	 * @param joueur le joueur testé
	 * @return vrai si un Joker est déjà posé
	 */
	private boolean aDejaUnJoker(Partie partie, Joueur joueur) {
		for (Borne borne : partie.getPlateau().getBornes()) {
			for (Combattante carte : borne.formationDe(joueur).getCartes()) {
				if (carte instanceof Joker) {
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public String getNom() {
		return "Joker";
	}
}
