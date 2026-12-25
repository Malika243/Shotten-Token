package cartes;

import java.io.Serializable;

import joueurs.Joueur;

import partie.*;
import plateau.Borne;
import plateau.RegleRevendication;

/**
 * Mode de combat : carte Tactique jouée sur une tuile Borne (et non dans une formation)
 * qui modifie la règle de revendication de cette borne et/ou la taille des formations.
 * Elle reste sur la borne jusqu'à la fin de la manche. Une borne ne peut recevoir qu'un seul mode.
 */
public abstract class ModeCombat extends CarteTactique implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * Borne sur laquelle le mode s'applique.
	 */
	private Borne borneCible;

	/**
	 * Crée la règle de revendication imposée par ce mode.
	 *
	 * @return la règle de revendication à appliquer sur la borne
	 */
	public abstract RegleRevendication creerRegle();

	/**
	 * Donne le nombre de cartes que chaque joueur doit poser sur la borne pour pouvoir la revendiquer.
	 *
	 * @return la taille des formations sur la borne
	 */
	public abstract int getTailleFormation();

	/**
	 * Choisit la borne sur laquelle le mode sera appliqué.
	 *
	 * @param borne la borne cible (non nulle)
	 * @throws IllegalArgumentException si la borne est nulle
	 */
	public void cibler(Borne borne) {
		if (borne == null) {
			throw new IllegalArgumentException("La borne ne peut pas être nulle.");
		}
		this.borneCible = borne;
	}

	/**
	 * Donne la borne ciblée.
	 *
	 * @return la borne ciblée, ou <code>null</code> si aucune
	 */
	public Borne getBorneCible() {
		return borneCible;
	}

	@Override
	public boolean peutEtreJouee(Partie partie, Joueur joueur) {
		if (!respecteLimiteTactique(partie, joueur)) {
			return false;
		}
		for (Borne borne : partie.getPlateau().getBornes()) {
			if (!borne.estRevendiquee() && !borne.aUnMode()) {
				return true;
			}
		}
		return false;
	}

	@Override
	public void jouer(Partie partie, Joueur joueur) {
		verifierJouable(partie, joueur);
		if (this.borneCible == null || this.borneCible.estRevendiquee() || this.borneCible.aUnMode()) {
			throw new IllegalStateException("Borne cible invalide pour " + getNom() + ".");
		}
		this.borneCible.appliquerMode(this);
		enregistrerJeu(joueur);
	}
	
	@Override
	public boolean cibleCorrecte(Partie partie, Joueur joueur) {
		return borneCible != null && !borneCible.estRevendiquee() && !borneCible.aUnMode();
	}
}
