package joueurs;

import cartes.Carte;
import cartes.CarteClan;
import partie.Partie;
import plateau.Plateau;

public class Passer implements Action{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	@Override
	public String toString() {
		return "passe son tour";
	}

	@Override
	public void executer(Partie partie, Joueur joueur) {
		if (!this.estValide(partie, joueur)) {
			throw new IllegalStateException("Passer interdit : une carte Clan est encore jouable");
		}
	}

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
