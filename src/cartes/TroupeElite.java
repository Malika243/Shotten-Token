package cartes;

import java.util.List;

import joueurs.Joueur;
import partie.Partie;
import plateau.Borne;

/**
 * Troupe d'élite : carte Tactique qui se joue comme une carte Clan (posée devant
 * une borne) mais dont la couleur et/ou la valeur sont choisies au moment de la
 * revendication de la borne. Tant que la carte n'est pas « fixée », sa valeur
 * vaut 0 et sa couleur est <code>null</code>.
 */
public abstract class TroupeElite extends CarteTactique implements Combattante {

	private static final long serialVersionUID = 1L;
	/**
	 * Valeur fixée pour la carte.
	 */
	private int valeur;
	/**
	 * Couleur fixée pour la carte.
	 */
	private Couleur couleur;
	/**
	 * Borne choisie pour poser la carte.
	 */
	private Borne borneCible;

	/**
	 * Donne les valeurs que cette troupe peut prendre.
	 *
	 * @return la liste des valeurs autorisées
	 */
	public abstract List<Integer> valeursPossibles();

	/**
	 * Fixe la valeur et la couleur de la carte (au moment de la revendication).
	 *
	 * @param valeur  la valeur choisie, parmi {@link #valeursPossibles()}
	 * @param couleur la couleur choisie (non nulle)
	 * @throws IllegalArgumentException si la valeur n'est pas autorisée ou la couleur est nulle
	 */
	public void fixer(int valeur, Couleur couleur) {
		if (!valeursPossibles().contains(valeur)) {
			throw new IllegalArgumentException("Valeur interdite pour " + getNom() + " : " + valeur);
		}
		if (couleur == null) {
			throw new IllegalArgumentException("La couleur ne peut pas être nulle.");
		}
		this.valeur = valeur;
		this.couleur = couleur;
	}

	/**
	 * Annule le choix de valeur et de couleur (carte défaussée ou remise en main).
	 */
	public void reinitialiser() {
		this.valeur = 0;
		this.couleur = null;
	}

	/**
	 * Indique si la valeur et la couleur ont été fixées.
	 *
	 * @return vrai si la carte est fixée
	 */
	public boolean estFixee() {
		return couleur != null && valeur != 0;
	}

	/**
	 * Choisit la borne devant laquelle la carte sera posée.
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
	public int getValeur() {
		return valeur;
	}

	@Override
	public Couleur getCouleur() {
		return couleur;
	}

	@Override
	public boolean peutEtreJouee(Partie partie, Joueur joueur) {
		return respecteLimiteTactique(partie, joueur) && existeBorneDisponible(partie, joueur);
	}

	@Override
	public void jouer(Partie partie, Joueur joueur) {
		verifierJouable(partie, joueur);
		if (borneCible == null || !borneDisponible(borneCible, joueur)) {
			throw new IllegalStateException("Borne cible invalide pour " + getNom() + ".");
		}
		borneCible.poser(this, joueur);
		enregistrerJeu(joueur);
		borneCible = null;
	}

	@Override
	public String toString() {
		if (estFixee()) {
			return getNom() + " (" + valeur + " " + couleur + ")";
		}
		return getNom();
	}
}
