package joueurs;

import java.io.Serializable;

import cartes.*;
import partie.Partie;
import plateau.Borne;

/**
 * Action de poser une carte Clan ou une troupe d'élite sur une borne.
 */
public class PoserCarte implements Action, Serializable{
	
	private static final long serialVersionUID = 1L;
	/**
	 * Carte à poser.
	 */
	private final  Carte carte;
	/**
	 * Position de la borne, de 0 à 8.
	 */
	private  final int positionBorne;
	
	

	/**
	 * Crée l'action.
	 * @param carte la carte
	 * @param positionBorne position de la borne
	 */
	public PoserCarte(Carte carte, int positionBorne) {
		this.carte = carte;
		this.positionBorne = positionBorne;
	}



	/**
	 * Donne la carte.
	 * @return la carte
	 */
	public Carte getCarte() {
		return carte;
	}



	/**
	 * Donne la position visée.
	 * @return la position
	 */
	public int getPositionBorne() {
		return positionBorne;
	}
	
	@Override
	public String toString() {
		return "pose " + this.carte + " sur la borne " + (this.positionBorne + 1);
	}


	@Override
	public void executer(Partie partie, Joueur joueur) {
		if (!this.estValide(partie, joueur)) {
			throw new IllegalStateException("Coup invalide : l'action choisie n'est pas légale");
		}
		Borne borne = partie.getPlateau().getBorne(this.positionBorne);
		if (this.carte instanceof TroupeElite) {
			TroupeElite troupe = (TroupeElite) this.carte;
			troupe.cibler(borne);
			troupe.jouer(partie, joueur);
		} else {
			borne.poser((Combattante) this.carte, joueur);
			joueur.retirerCarte(this.carte);
		}
	}



	@Override
	public boolean estValide(Partie partie, Joueur joueur) {
		if (this.positionBorne < 0 || this.positionBorne >= 9) {
			return false;
		}
		if (!(this.carte instanceof Combattante) || !joueur.getMain().contains(this.carte)) {
			return false;
		}
		if (!partie.getPlateau().getBorne(this.positionBorne).peutPoser(joueur)) {
			return false;
		}
		if (this.carte instanceof TroupeElite) {
			return ((TroupeElite) this.carte).peutEtreJouee(partie, joueur);
		}
		return true;
	}
	
}
