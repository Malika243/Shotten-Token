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

/**
 * Interface en ligne de commande : menu de démarrage puis déroulement de la partie.
 */
public class Terminal {

	public static final Scanner SAISIE = new Scanner(System.in);
	private static final String FICHIER_SAUVEGARDE = "sauvegarde.ser";

	private Terminal() {
		// Classe utilitaire : pas d'instance.
	}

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

	private static Joueur creerJoueur(int numero) {
		if (lireOuiNon("Joueur " + numero + " physique")) {
			System.out.print("Nom : ");
			return new JoueurPhysique(SAISIE.nextLine().trim(), new StrategieHumaine());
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

	private static Partie nouvellePartie() {
		Joueur j1 = creerJoueur(1);
		Joueur j2 = creerJoueur(2);
		boolean tactique = lireOuiNon("Variante tactique");
		List<Extension> extensions = new ArrayList<>();

		boolean guerriers = lireOuiNon(
		    "Ajouter l'extension Guerriers (Mercenaires)"
		);

		if (guerriers) {

		    if (!tactique) {
		        System.out.println(
		            "Attention : l'extension Guerriers contient des "
		            + "cartes Tactiques."
		        );

		        tactique = lireOuiNon(
		            "Activer la variante tactique pour utiliser Guerriers ?"
		        );
		    }

		    if (tactique) {
		        extensions.add(new ExtensionGuerriers());
		    } else {
		        System.out.println(
		            "Extension Guerriers désactivée : "
		            + "la variante tactique est nécessaire."
		        );
		    }
		}
		
		int nbManches = lireEntier("Nombre de manches : ", 1, 9);
		Partie partie = Partie.getInstance();
		partie.configurer(j1, j2, tactique, extensions, nbManches);
		return partie;
	}

	private static Partie reprendrePartie() {
		try {
			return GestionSauvegarde.charger(FICHIER_SAUVEGARDE);
		} catch (IOException | ClassNotFoundException e) {
			System.out.println("Impossible de reprendre la partie : " + e.getMessage());
			return null;
		}
	}

	public static void main(String[] args) {
		System.out.println("=== SCHOTTEN TOTTEN ===");
		Partie partie = null;
		if (new File(FICHIER_SAUVEGARDE).exists() && lireOuiNon("Reprendre la partie sauvegardée")) {
			partie = reprendrePartie();
		}
		if (partie == null) {
			partie = nouvellePartie();
		}
		partie.ajouterObservateur((p, message) -> System.out.println(message));
		Joueur gagnant = partie.jouerPartie();
		System.out.println("Vainqueur : " + gagnant.getNom());
	}
}