package cartes;

import joueurs.Joueur;
import partie.Partie;
import plateau.Borne;

/**
 * Stratège : choisir une carte Clan ou Tactique posée de son côté sur une borne non
 * revendiquée, puis la placer sur une autre borne non revendiquée ou la défausser.
 */
public class Stratege extends Ruse {

	private static final long serialVersionUID = 1L;
	/**
	 * Borne de départ de la carte déplacée.
	 */
	private Borne borneSource;
	/**
	 * Carte du joueur à déplacer.
	 */
	private Combattante carteCible;
	/**
	 * Borne d'arrivée, ou null pour défausser.
	 */
	private Borne borneDestination;

	/**
	 * Choisit la carte à déplacer et sa destination.
	 *
	 * @param source      la borne où se trouve la carte (côté du joueur)
	 * @param carte       la carte à déplacer
	 * @param destination l'autre borne où la poser, ou <code>null</code> pour la défausser
	 */
	public void cibler(Borne source, Combattante carte, Borne destination) {
		this.borneSource = source;
		this.carteCible = carte;
		this.borneDestination = destination;
	}

	@Override
	public boolean peutEtreJouee(Partie partie, Joueur joueur) {
		if (!respecteLimiteTactique(partie, joueur)) {
			return false;
		}
		for (Borne borne : partie.getPlateau().getBornes()) {
			if (!borne.estRevendiquee() && !borne.formationDe(joueur).getCartes().isEmpty()) {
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
		if (!borneSource.formationDe(joueur).getCartes().contains(carteCible)) {
			return false;
		}
		if (borneDestination == null && !(carteCible instanceof Carte)) {
			return false; 
		}
		return borneDestination == null
				|| (borneDestination != borneSource && borneDisponible(borneDestination, joueur));
	}

	@Override
	public void agir(Partie partie, Joueur joueur) {
		borneSource.retirer(carteCible, joueur);
		if (borneDestination == null) {
			defausser(partie, carteCible);
		} else {
			borneDestination.poser(carteCible, joueur);
		}
	}

	@Override
	protected void reinitialiserCible() {
		borneSource = null;
		carteCible = null;
		borneDestination = null;
	}

	@Override
	public String getNom() {
		return "Stratège";
	}
}
