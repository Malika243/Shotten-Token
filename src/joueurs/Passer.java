package joueurs;

import cartes.Carte;
import cartes.CarteClan;
import partie.Partie;
import plateau.Plateau;

/**
 * Action de passer son tour, autorisée si aucune carte Clan n'est jouable.
 */
public class Passer implements Action{

	private static final long serialVersionUID = 1L;
	
	/**
	 * Décrit l'action.
	 * @return le texte affiché
	 */
	@Override
	public String toString() {
		return "passe son tour";
	}

	/**
	 * Vérifie que passer est autorisé.
	 * @param partie la partie
	 * @param joueur le joueur
	 * @throws IllegalStateException si une carte Clan est jouable
	 */
	@Override
	public void executer(Partie partie, Joueur joueur) {
		if (!this.estValide(partie, joueur)) {
			throw new IllegalStateException("Passer interdit : une carte Clan est encore jouable");
		}
	}

	/**
	 * Indique si le joueur peut passer.
	 * @param partie la partie
	 * @param joueur le joueur
	 * @return true si aucune carte Clan n'est jouable
	 */
	@Override
	public boolean estValide(Partie partie, Joueur joueur) {
		for (Carte c : joueur.getMain()) {
			if (c instanceof CarteClan) {
				for (int i = 0; i < 9; i++) {
					if (new PoserCarte(c, i).estValide(partie, joueur)) {
						return false;
					}
				}
			}
		}
		return true;
	}
	
}
