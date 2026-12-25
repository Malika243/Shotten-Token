package cartes;

import joueurs.Joueur;
import partie.Partie;
import plateau.Borne;

/**
 * Traître : choisir une carte Clan du côté adverse devant une borne non revendiquée et la
 * placer devant une borne non revendiquée de son côté. Seules les cartes Clan sont concernées
 * (pas les cartes Tactique).
 */
public class Traitre extends Ruse {

	private static final long serialVersionUID = 1L;
	/**
	 * Borne où se trouve la carte adverse.
	 */
	private Borne borneSource;
	/**
	 * Carte Clan adverse à prendre.
	 */
	private Combattante carteCible;
	/**
	 * Borne du joueur qui reçoit la carte.
	 */
	private Borne borneDestination;

	/**
	 * Choisit la carte adverse à voler et la borne où la poser.
	 *
	 * @param source      la borne où se trouve la carte (côté adverse)
	 * @param carte       la carte Clan adverse
	 * @param destination la borne où la poser de son côté
	 */
	public void cibler(Borne source, Combattante carte, Borne destination) {
		this.borneSource = source;
		this.carteCible = carte;
		this.borneDestination = destination;
	}

	@Override
	public boolean peutEtreJouee(Partie partie, Joueur joueur) {
		if (!respecteLimiteTactique(partie, joueur) || !existeBorneDisponible(partie, joueur)) {
			return false;
		}
		Joueur adversaire = partie.getAdversaire(joueur);
		for (Borne borne : partie.getPlateau().getBornes()) {
			if (!borne.estRevendiquee()) {
				for (Combattante carte : borne.formationDe(adversaire).getCartes()) {
					if (carte instanceof CarteClan) {
						return true;
					}
				}
			}
		}
		return false;
	}

	@Override
	protected boolean cibleValide(Partie partie, Joueur joueur) {
		if (borneSource == null || carteCible == null || borneDestination == null) {
			return false;
		}
		if (borneSource.estRevendiquee() || !(carteCible instanceof CarteClan)) {
			return false;
		}
		Joueur adversaire = partie.getAdversaire(joueur);
		return borneSource.formationDe(adversaire).getCartes().contains(carteCible)
				&& borneDisponible(borneDestination, joueur);
	}

	@Override
	public void agir(Partie partie, Joueur joueur) {
		Joueur adversaire = partie.getAdversaire(joueur);
		borneSource.retirer(carteCible, adversaire);
		borneDestination.poser(carteCible, joueur);
	}

	@Override
	protected void reinitialiserCible() {
		borneSource = null;
		carteCible = null;
		borneDestination = null;
	}

	@Override
	public String getNom() {
		return "Traître";
	}
}
