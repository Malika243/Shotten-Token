package cartes;

import joueurs.Joueur;
import partie.Partie;
import plateau.Borne;

/**
 * Banshee : choisir une carte Clan ou Tactique du côté adverse sur une borne non
 * revendiquée et la défausser face visible.
 */
public class Banshee extends Ruse {

	private static final long serialVersionUID = 1L;
	/**
	 * Borne où se trouve la carte visée.
	 */
	private Borne borneSource;
	/**
	 * Carte adverse à défausser.
	 */
	private Combattante carteCible;

	/**
	 * Choisit la carte adverse à défausser.
	 *
	 * @param source la borne où se trouve la carte (côté adverse)
	 * @param carte  la carte adverse à défausser
	 */
	public void cibler(Borne source, Combattante carte) {
		this.borneSource = source;
		this.carteCible = carte;
	}

	@Override
	public boolean peutEtreJouee(Partie partie, Joueur joueur) {
		if (!respecteLimiteTactique(partie, joueur)) {
			return false;
		}
		Joueur adversaire = partie.getAdversaire(joueur);
		for (Borne borne : partie.getPlateau().getBornes()) {
			if (!borne.estRevendiquee() && !borne.formationDe(adversaire).getCartes().isEmpty()) {
				return true;
			}
		}
		return false;
	}

	@Override
	protected boolean cibleValide(Partie partie, Joueur joueur) {
		if (borneSource == null || carteCible == null || borneSource.estRevendiquee()) {
			return false;
		}
		Joueur adversaire = partie.getAdversaire(joueur);
		return borneSource.formationDe(adversaire).getCartes().contains(carteCible);
	}

	@Override
	public void agir(Partie partie, Joueur joueur) {
		Joueur adversaire = partie.getAdversaire(joueur);
		borneSource.retirer(carteCible, adversaire);
		defausser(partie, carteCible);
	}

	@Override
	protected void reinitialiserCible() {
		borneSource = null;
		carteCible = null;
	}

	@Override
	public String getNom() {
		return "Banshee";
	}
}
