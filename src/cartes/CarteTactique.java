package cartes;

import joueurs.Joueur;
import partie.Partie;
import plateau.Borne;

/**
 * Carte Tactique (variante tactique). Trois familles existent : les troupes
 * d'élite ({@link TroupeElite}), les modes de combat ({@link ModeCombat}) et les
 * ruses ({@link Ruse}).
 *
 * <p>Règle commune : un joueur ne peut jamais avoir joué plus d'une carte
 * Tactique de plus que son adversaire.</p>
 */
public abstract class CarteTactique extends Carte {

	private static final long serialVersionUID = 1L;

	/**
	 * Indique si la carte peut être jouée maintenant par ce joueur
	 * (limite de cartes Tactique, existence d'une cible possible, règles propres à la carte).
	 *
	 * @param partie la partie en cours
	 * @param joueur le joueur qui veut jouer la carte
	 * @return vrai si la carte peut être jouée
	 */
	public abstract boolean peutEtreJouee(Partie partie, Joueur joueur);

	/**
	 * Joue la carte : applique son effet, la retire de la main du joueur et
	 * comptabilise la carte Tactique jouée. La cible doit avoir été choisie
	 * avant l'appel (méthode <code>cibler</code> des sous-classes).
	 *
	 * @param partie la partie en cours
	 * @param joueur le joueur qui joue la carte
	 * @throws IllegalStateException si la carte ne peut pas être jouée ou si la cible est invalide
	 */
	public abstract void jouer(Partie partie, Joueur joueur);

	/**
	 * Vérifie que la carte peut vraiment être jouée : arguments non nuls, carte présente
	 * dans la main du joueur et {@link #peutEtreJouee(Partie, Joueur)} vrai.
	 *
	 * @param partie la partie en cours
	 * @param joueur le joueur qui joue la carte
	 * @throws IllegalArgumentException si la partie ou le joueur est nul
	 * @throws IllegalStateException    si la carte n'est pas en main ou ne peut pas être jouée
	 */
	protected void verifierJouable(Partie partie, Joueur joueur) {
		if (partie == null || joueur == null) {
			throw new IllegalArgumentException("La partie et le joueur ne peuvent pas être nuls.");
		}
		if (!joueur.getMain().contains(this)) {
			throw new IllegalStateException(getNom() + " n'est pas dans la main du joueur.");
		}
		if (!peutEtreJouee(partie, joueur)) {
			throw new IllegalStateException(getNom() + " ne peut pas être jouée maintenant.");
		}
	}

	/**
	 * Vérifie la règle « au maximum une carte Tactique de plus que l'adversaire ».
	 *
	 * @param partie la partie en cours
	 * @param joueur le joueur qui veut jouer
	 * @return vrai si le joueur n'a pas déjà joué plus de cartes Tactique que son adversaire
	 */
	protected boolean respecteLimiteTactique(Partie partie, Joueur joueur) {
		Joueur adversaire = partie.getAdversaire(joueur);
		return joueur.getNbTactiquesJoues() <= adversaire.getNbTactiquesJoues();
	}

	/**
	 * Retire la carte de la main du joueur et l'ajoute à son compteur de cartes Tactique jouées.
	 *
	 * @param joueur le joueur qui joue la carte
	 */
	protected void enregistrerJeu(Joueur joueur) {
		joueur.retirerCarte(this);
		joueur.incrementerTactiquesJoues();
	}

	/**
	 * Indique si le joueur peut encore poser une carte de son côté d'une borne
	 * (borne non revendiquée et formation du joueur non complète).
	 *
	 * @param borne  la borne testée
	 * @param joueur le joueur
	 * @return vrai si une carte peut être posée
	 */
	protected static boolean borneDisponible(Borne borne, Joueur joueur) {
		return !borne.estRevendiquee() && !borne.formationDe(joueur).estComplete();
	}

	/**
	 * Indique s'il existe au moins une borne où le joueur peut poser une carte.
	 *
	 * @param partie la partie en cours
	 * @param joueur le joueur
	 * @return vrai si une telle borne existe
	 */
	protected static boolean existeBorneDisponible(Partie partie, Joueur joueur) {
		for (Borne borne : partie.getPlateau().getBornes()) {
			if (borneDisponible(borne, joueur)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Indique s'il existe au moins une borne non revendiquée.
	 *
	 * @param partie la partie en cours
	 * @return vrai si une borne n'est pas encore revendiquée
	 */
	protected static boolean existeBorneNonRevendiquee(Partie partie) {
		for (Borne borne : partie.getPlateau().getBornes()) {
			if (!borne.estRevendiquee()) {
				return true;
			}
		}
		return false;
	}
	/**
	 * Indique si la cible choisie pour cette carte est légale.
	 *
	 * @param partie la partie en cours
	 * @param joueur le joueur qui veut jouer la carte
	 * @return vrai si la carte peut s'appliquer à sa cible
	 */
	public boolean cibleCorrecte(Partie partie, Joueur joueur) {
		return true;
	}
}
