package vue;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import Sauvegarder.GestionSauvegarde;
import cartes.Extension;
import cartes.ExtensionGuerriers;
import joueurs.Joueur;
import joueurs.JoueurPhysique;
import joueurs.JoueurVirtuel;
import joueurs.StrategieAleatoire;
import joueurs.StrategieDefensive;
import joueurs.StrategieHumaine;
import joueurs.StrategieJeu;
import joueurs.StrategieOffensive;
import partie.Partie;
import controleur.Controleur;

/**
 * Interface en ligne de commande : menu de démarrage puis déroulement de la partie.
 */
public class Terminal {

	/**
	 * Lecteur commun des saisies clavier.
	 */
	public static final Scanner SAISIE = new Scanner(System.in);
	/**
	 * Nom du fichier de sauvegarde.
	 */
	private static final String FICHIER_SAUVEGARDE = "sauvegarde.ser";

	/**
	 * Constructeur privé : classe non instanciable.
	 */
	private Terminal() {
		// Classe utilitaire : pas d'instance.
	}

	/**
	 * Pose une question oui/non.
	 * @param question la question
	 * @return true pour oui
	 */
	private static boolean lireOuiNon(String question) {
		while (true) {
			System.out.print(question + " (o/n) : ");
			String reponse = SAISIE.nextLine().trim();
			if (reponse.equalsIgnoreCase("o")) {
				return true;
			}
			if (reponse.equalsIgnoreCase("n")) {
				return false;
			}
		}
	}

	/**
	 * Lit un entier compris entre deux bornes.
	 * @param question la question
	 * @param min minimum
	 * @param max maximum
	 * @return l'entier saisi
	 */
	private static int lireEntier(String question, int min, int max) {
		while (true) {
			System.out.print(question);
			try {
				int n = Integer.parseInt(SAISIE.nextLine().trim());
				if (n >= min && n <= max) {
					return n;
				}
			} catch (NumberFormatException e) {
				// saisie non numérique : on redemande
			}
			System.out.println("Entrez un entier entre " + min + " et " + max + ".");
		}
	}

	/**
	 * Crée un joueur à partir des réponses saisies.
	 * @param numero numéro du joueur
	 * @return le joueur
	 */
	private static Joueur creerJoueur(int numero) {
		if (lireOuiNon("Joueur " + numero + " physique")) {
			String saisi = "";
			while (saisi.isEmpty()) {
			    System.out.print("Nom : ");
			    saisi = SAISIE.nextLine().trim();
			}
			return new JoueurPhysique(saisi, new StrategieHumaine());
		}
		int choix = lireEntier("Stratégie du joueur virtuel : 1 = aléatoire, 2 = offensive, 3 = défensive : ", 1, 3);
		StrategieJeu strategie;
		String nom;
		if (choix == 1) {
			strategie = new StrategieAleatoire();
			nom = "Bot " + numero + " (aléatoire)";
		} else if (choix == 2) {
			strategie = new StrategieOffensive();
			nom = "Bot " + numero + " (offensive)";
		} else {
			strategie = new StrategieDefensive();
			nom = "Bot " + numero + " (défensive)";
		}
		return new JoueurVirtuel(nom, strategie);
	}

	/**
	 * Configure une nouvelle partie.
	 * @return la partie
	 */
	private static Partie nouvellePartie() {
		Joueur j1 = creerJoueur(1);
		Joueur j2 = creerJoueur(2);
		boolean tactique = lireOuiNon("Variante tactique");
		List<Extension> extensions = new ArrayList<>();
		if (lireOuiNon("Ajouter l'extension Guerriers (nouvelles cartes)")) {
			extensions.add(new ExtensionGuerriers());
		}
		int nbManches = lireEntier("Nombre de manches : ", 1, 9);
		Partie partie = Partie.getInstance();
		partie.configurer(j1, j2, tactique, extensions, nbManches);
		return partie;
	}

	/**
	 * Propose de reprendre une partie sauvegardée.
	 * @return la partie, ou null
	 */
	private static Partie reprendrePartie() {
		try {
			return GestionSauvegarde.charger(FICHIER_SAUVEGARDE);
		} catch (IOException | ClassNotFoundException e) {
			System.out.println("Impossible de reprendre la partie : " + e.getMessage());
			return null;
		}
	}

	/**
	 * Point d'entrée de l'application.
	 * @param args arguments non utilisés
	 */
	public static void main(String[] args) {
		System.out.println("=== SCHOTTEN TOTTEN ===");
		Partie partie = null;
		if (new File(FICHIER_SAUVEGARDE).exists() && lireOuiNon("Reprendre la partie sauvegardée")) {
			partie = reprendrePartie();
		}
		if (partie == null) {
			partie = nouvellePartie();
		}
		VueConsole console = new VueConsole();
		Controleur.getInstance().ajouterVue(console);
		partie.ajouterObservateur((p, message) -> {
		    if (message.contains("manche")) {
		        Affichage.plateau(p.getPlateau());
		    }
		    Controleur.getInstance().message(message);
		});
		console.ecouterClavier();
		Joueur gagnant = partie.jouerPartie();
		new File(FICHIER_SAUVEGARDE).delete(); 
		System.out.println("Vainqueur : " + gagnant.getNom());
	}
}