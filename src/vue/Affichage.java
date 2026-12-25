package vue;

import java.io.Serializable;

import plateau.Borne;
import plateau.Plateau;

/**
 * Affichage du jeu dans le terminal.
 */
public class Affichage implements Serializable{
	private static final long serialVersionUID = 1L;
	
	/**
	 * Constructeur privé : classe utilitaire non instanciable.
	 */
	private Affichage() {
		// Classe utilitaire : pas d'instance.
	}

	/**
	 * Affiche le plateau.
	 * @param plateau le plateau
	 */
	public static void plateau(Plateau plateau) {
		for (Borne b : plateau.getBornes()) {
			String etat = b.estRevendiquee() ? " [prise par " + b.getProprietaire().getNom() + "]" : "";
			String mode = b.aUnMode() ? " (" + b.getMode().getNom() + ")" : "";
			System.out.println("Borne " + (b.getPosition() + 1) + mode + etat);
			System.out.println("   " + b.getJoueur1().getNom() + " : " + b.getFormation1().getCartes());
			System.out.println("   " + b.getJoueur2().getNom() + " : " + b.getFormation2().getCartes());
		}
	}
}