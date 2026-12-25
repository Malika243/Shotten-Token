package cartes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import joueurs.Joueur;
import partie.Partie;
import partie.Paquet;

/**
 * Chasseur de Tête : piocher trois cartes d'une seule ou des deux pioches, puis choisir
 * deux cartes de sa main et les placer sous la pioche correspondante (Clan sous la pioche
 * Clan, Tactique sous la pioche Tactique).
 *
 * <p>Si les pioches ne permettent pas de piocher trois cartes, le joueur remet autant de
 * cartes qu'il en a piochées, avec un maximum de deux.</p>
 */
public class ChasseurDeTete extends Ruse {

	private static final long serialVersionUID = 1L;

	/** Nombre de cartes à piocher. */
	public static final int NB_CARTES_PIOCHEES = 3;

	/** Nombre de cartes à remettre sous les pioches. */
	public static final int NB_CARTES_A_REMETTRE = 2;

	@Override
	public boolean peutEtreJouee(Partie partie, Joueur joueur) {
		return respecteLimiteTactique(partie, joueur)
				&& (!partie.getPioche().estVide() || !partie.getPiocheTactique().estVide());
	}

	@Override
	protected boolean cibleValide(Partie partie, Joueur joueur) {
		return true;
	}

	@Override
	public void agir(Partie partie, Joueur joueur) {
		int piochees = 0;
		for (int i = 0; i < NB_CARTES_PIOCHEES; i++) {
			Paquet paquet = choisirPaquetNonVide(partie, joueur);
			if (paquet == null) {
				break;
			}
			joueur.piocher(paquet);
			piochees++;
		}
		int nombre = Math.min(NB_CARTES_A_REMETTRE, piochees);
		if (nombre == 0) {
			return;
		}
		List<Carte> aRemettre = joueur.choisirCartesARemettre(nombre);
		if (!choixValide(joueur, aRemettre, nombre)) {
			// Choix invalide : on remet automatiquement les dernières cartes de la main.
			List<Carte> main = joueur.getMain();
			aRemettre = new ArrayList<>(main.subList(main.size() - nombre, main.size()));
		}
		for (Carte carte : aRemettre) {
			joueur.retirerCarte(carte);
			paquetCorrespondant(partie, carte).ajouterDessous(carte);
		}
	}

	/**
	 * Demande au joueur dans quelle pioche piocher ; si elle est vide, prend l'autre pioche.
	 *
	 * @param partie la partie en cours
	 * @param joueur le joueur qui pioche
	 * @return une pioche non vide, ou <code>null</code> si les deux sont vides
	 */
	private Paquet choisirPaquetNonVide(Partie partie, Joueur joueur) {
		Paquet choix = joueur.choisirPioche(partie);
		if ((choix == partie.getPioche() || choix == partie.getPiocheTactique()) && !choix.estVide()) {
			return choix;
		}
		if (!partie.getPioche().estVide()) {
			return partie.getPioche();
		}
		if (!partie.getPiocheTactique().estVide()) {
			return partie.getPiocheTactique();
		}
		return null;
	}

	/**
	 * Vérifie que les cartes choisies sont bien en main, distinctes et en bon nombre.
	 *
	 * @param joueur    le joueur
	 * @param cartes    les cartes choisies
	 * @param attendues le nombre de cartes attendu
	 * @return vrai si le choix est valide
	 */
	private boolean choixValide(Joueur joueur, List<Carte> cartes, int attendues) {
		return cartes != null && cartes.size() == attendues && new HashSet<>(cartes).size() == attendues
				&& joueur.getMain().containsAll(cartes);
	}

	/**
	 * Donne la pioche sous laquelle une carte doit être remise.
	 *
	 * @param partie la partie en cours
	 * @param carte  la carte à remettre
	 * @return la pioche Tactique pour une carte Tactique, la pioche Clan sinon
	 */
	private Paquet paquetCorrespondant(Partie partie, Carte carte) {
		if (carte instanceof CarteTactique) {
			return partie.getPiocheTactique();
		}
		return partie.getPioche();
	}

	@Override
	public String getNom() {
		return "Chasseur de Tête";
	}
}
