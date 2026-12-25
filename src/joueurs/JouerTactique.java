package joueurs;

import cartes.CarteTactique;
import partie.Partie;
import plateau.Plateau;

/**
 * Action consistant à jouer une carte Tactique.
 */
public class JouerTactique implements Action {

	private static final long serialVersionUID = 1L;
	/**
	 * Carte Tactique jouée.
	 */
	private final CarteTactique carte;
	
	/**
	 * Crée l'action.
	 * @param carte la carte, dont la cible est déjà choisie
	 */
	public JouerTactique(CarteTactique carte) { 
		this.carte = carte;
	}
	
	/**
	 * Donne la carte jouée.
	 * @return la carte
	 */
	public CarteTactique getCarte() {
		return carte;
	}
	
	@Override
	public String toString() {
		return "joue " + this.carte.getNom();
	}

	@Override
	public void executer(Partie partie, Joueur joueur) {
		if (!this.estValide(partie, joueur)) {
			throw new IllegalStateException("Coup invalide : " + this.carte.getNom() + " ne peut pas être jouée");
		}
		this.carte.jouer(partie, joueur);
	}

	@Override
	public boolean estValide(Partie partie, Joueur joueur) {
		return joueur.getMain().contains(this.carte) && this.carte.peutEtreJouee(partie, joueur) && this.carte.cibleCorrecte(partie, joueur);
	}

}
