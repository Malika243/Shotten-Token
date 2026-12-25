package cartes;

import joueurs.Joueur;
import partie.Partie;

/**
 * Ruse : carte Tactique dont on réalise l'action puis que l'on dépose face visible
 * dans la défausse. La cible éventuelle est choisie avant l'appel de {@link #jouer(Partie, Joueur)}
 * (méthode <code>cibler</code> des sous-classes).
 */
public abstract class Ruse extends CarteTactique {

	private static final long serialVersionUID = 1L;

	/**
	 * Réalise l'effet propre à la ruse. Appelée par {@link #jouer(Partie, Joueur)}
	 * une fois la carte retirée de la main du joueur.
	 *
	 * @param partie la partie en cours
	 * @param joueur le joueur qui joue la ruse
	 */
	public abstract void agir(Partie partie, Joueur joueur);

	/**
	 * Indique si la cible actuellement choisie est valide.
	 *
	 * @param partie la partie en cours
	 * @param joueur le joueur qui joue la ruse
	 * @return vrai si la ruse peut être exécutée avec la cible choisie
	 */
	protected abstract boolean cibleValide(Partie partie, Joueur joueur);

	/**
	 * Efface la cible choisie (appelée après le jeu de la carte). Ne fait rien par défaut.
	 */
	protected void reinitialiserCible() {
		// Par défaut, une ruse n'a pas de cible à effacer.
	}

	@Override
	public void jouer(Partie partie, Joueur joueur) {
		verifierJouable(partie, joueur);
		if (!cibleValide(partie, joueur)) {
			throw new IllegalStateException("Cible invalide pour " + getNom() + ".");
		}
		enregistrerJeu(joueur);
		agir(partie, joueur);
		partie.getDefausse().ajouterDessus(this);
		reinitialiserCible();
	}

	/**
	 * Place une carte de combat dans la défausse (remise à zéro si c'est une troupe d'élite).
	 *
	 * @param partie la partie en cours
	 * @param carte  la carte à défausser (doit être une {@link Carte})
	 * @throws IllegalArgumentException si l'objet n'est pas une {@link Carte}
	 */
	protected void defausser(Partie partie, Combattante carte) {
		if (!(carte instanceof Carte)) {
			throw new IllegalArgumentException("Seule une Carte peut être défaussée.");
		}
		if (carte instanceof TroupeElite) {
			((TroupeElite) carte).reinitialiser();
		}
		partie.getDefausse().ajouterDessus((Carte) carte);
	}
	
	@Override
	public boolean cibleCorrecte(Partie partie, Joueur joueur) {
		return cibleValide(partie, joueur);
	}
}
