package cartes;

/**
 * Carte Clan : un membre de la tribu, caractérisé par une couleur et une force
 * (valeur) comprise entre 1 et 9. Le jeu contient 54 cartes Clan (6 couleurs x 9 valeurs).
 */
public class CarteClan extends Carte implements Combattante {

	/** Valeur minimale d'une carte Clan. */
	public static final int VALEUR_MIN = 1;

	/** Valeur maximale d'une carte Clan. */
	public static final int VALEUR_MAX = 9;

	/**
	 * Couleur de la carte.
	 */
	private final Couleur couleur;
	/**
	 * Valeur de la carte, de 1 à 9.
	 */
	private final int valeur;

	/**
	 * Crée une carte Clan.
	 *
	 * @param couleur la couleur de la carte (non nulle)
	 * @param valeur  la force de la carte, entre 1 et 9
	 * @throws IllegalArgumentException si la couleur est nulle ou la valeur hors de [1 ; 9]
	 */
	public CarteClan(Couleur couleur, int valeur) {
		if (couleur == null) {
			throw new IllegalArgumentException("La couleur ne peut pas être nulle.");
		}
		if (valeur < VALEUR_MIN || valeur > VALEUR_MAX) {
			throw new IllegalArgumentException(
					"La valeur doit être comprise entre " + VALEUR_MIN + " et " + VALEUR_MAX + " : " + valeur);
		}
		this.couleur = couleur;
		this.valeur = valeur;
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
	public String getNom() {
		return "Clan " + valeur + " " + couleur;
	}
}
