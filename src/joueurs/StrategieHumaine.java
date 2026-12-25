package joueurs;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import Sauvegarder.GestionSauvegarde;
import cartes.Banshee;
import cartes.Carte;
import cartes.CarteClan;
import cartes.CarteTactique;
import cartes.ChasseurDeTete;
import cartes.Combattante;
import cartes.ModeCombat;
import cartes.Stratege;
import cartes.Traitre;
import partie.Paquet;
import partie.Partie;
import plateau.Borne;
import plateau.Formation;
import plateau.Plateau;
import vue.Affichage;
import vue.Terminal;

/**
 * Stratégie d'un joueur physique : les choix sont demandés au clavier.
 */
public class StrategieHumaine implements StrategieJeu {

	private static final long serialVersionUID = 1L;
	/**
	 * Nom du fichier de sauvegarde.
	 */
	private static final String FICHIER_SAUVEGARDE = "sauvegarde.ser";

	/**
	 * Lit un entier compris entre deux bornes, en redemandant si besoin.
	 * @param message question affichée
	 * @param min minimum
	 * @param max maximum
	 * @return l'entier saisi
	 */
	private int lireEntier(String message, int min, int max) {
		while (true) {
			System.out.print(message);
			try {
				int valeur = Integer.parseInt(Terminal.SAISIE.nextLine().trim());
				if (valeur >= min && valeur <= max) {
					return valeur;
				}
			} catch (NumberFormatException e) {
				// saisie non numérique : on redemande
			}
			System.out.println("Entrez un nombre entre " + min + " et " + max + ".");
		}
	}

	/**
	 * Affiche le plateau et la main.
	 * @param joueur le joueur
	 * @param plateau le plateau
	 */
	private void afficherMain(Joueur joueur, Plateau plateau) {
		Affichage.plateau(plateau);
		System.out.println("Main de " + joueur.getNom() + " :");
		for (int i = 0; i < joueur.getMain().size(); i++) {
			System.out.println((i + 1) + " : " + joueur.getMain().get(i));
		}
	}

	@Override
	public Action choisirAction(Joueur joueur, Partie partie) {
		while (true) {
			this.afficherMain(joueur, partie.getPlateau());
			int numero = this.lireEntier("Numero de la carte (0 pour passer, -1 pour sauvegarder) : ", -1,
					joueur.getMain().size());
			if (numero == -1) {
				this.sauvegarder(partie);
			} else if (numero == 0) {
				Action passer = new Passer();
				if (passer.estValide(partie, joueur)) {
					return passer;
				}
				System.out.println("Vous ne pouvez pas passer : une carte Clan est encore jouable.");
			} else {
				Carte carte = joueur.getMain().get(numero - 1);
				if (carte instanceof CarteTactique
						&& !((CarteTactique) carte).peutEtreJouee(partie, joueur)) {
					System.out.println("Cette carte Tactique ne peut pas être jouée maintenant (limite ou cible indisponible).");
					continue;
				}
				Action coup = this.construireAction(carte, joueur, partie);
				if (coup != null && coup.estValide(partie, joueur)) {
					return coup;
				}
				System.out.println("Coup impossible, recommencez.");
			}
		}
	}

	/**
	 * Sauvegarde la partie et propose de quitter.
	 * @param partie la partie
	 */
	private void sauvegarder(Partie partie) {
		try {
			GestionSauvegarde.sauvegarder(partie, FICHIER_SAUVEGARDE);
		} catch (IOException e) {
			System.out.println("Sauvegarde impossible : " + e.getMessage());
			return;
		}
		System.out.println(">>> Partie sauvegardée !");
		String reponse = "";
		while (!reponse.equals("o") && !reponse.equals("n")) {
			System.out.print("Continuer la partie ? (o/n) : ");
			reponse = Terminal.SAISIE.nextLine().trim().toLowerCase();
		}
		if (reponse.equals("n")) {
			System.out.println("A bientôt ! Relancez le jeu pour reprendre la partie.");
			System.exit(0);
		}
	}

	/**
	 * Construit l'action correspondant à la carte choisie, en demandant sa cible au joueur.
	 *
	 * @return l'action, ou <code>null</code> si la carte n'a aucune cible possible
	 */
	private Action construireAction(Carte carte, Joueur joueur, Partie partie) {
		Plateau plateau = partie.getPlateau();
		Joueur adversaire = partie.getAdversaire(joueur);
		if (carte instanceof Combattante) {
			return new PoserCarte(carte, this.lireEntier("Numero de la borne (1 a 9) : ", 1, 9) - 1);
		}
		if (!(carte instanceof CarteTactique)) {
			return null;
		}
		if (carte instanceof ModeCombat) {
			List<Borne> cibles = new ArrayList<>();
			for (Borne borne : plateau.getBornes()) {
				if (!borne.estRevendiquee() && !borne.aUnMode()) cibles.add(borne);
			}
			Borne cible = this.choisirBorneParmi(cibles, "Borne qui subit le mode : ");
			if (cible == null) return null;
			((ModeCombat) carte).cibler(cible);
		} else if (carte instanceof Banshee) {
			List<Borne> sources = this.bornesAvecCartes(plateau, adversaire, false);
			Borne source = this.choisirBorneParmi(sources, "Borne contenant une carte adverse : ");
			if (source == null) return null;
			Combattante cible = this.choisirCarteDans(source.formationDe(adversaire), false);
			if (cible == null) return null;
			((Banshee) carte).cibler(source, cible);
		} else if (carte instanceof Stratege) {
			List<Borne> sources = this.bornesAvecCartes(plateau, joueur, false);
			Borne source = this.choisirBorneParmi(sources, "Borne contenant votre carte : ");
			if (source == null) return null;
			Combattante cible = this.choisirCarteDans(source.formationDe(joueur), false);
			if (cible == null) return null;
			List<Borne> destinations = new ArrayList<>();
			for (Borne borne : plateau.getBornes()) {
				if (borne != source && !borne.estRevendiquee()
						&& !borne.formationDe(joueur).estComplete()) destinations.add(borne);
			}
			Borne destination = this.choisirDestinationStratege(destinations);
			((Stratege) carte).cibler(source, cible, destination);
		} else if (carte instanceof Traitre) {
			List<Borne> sources = this.bornesAvecCartes(plateau, adversaire, true);
			Borne source = this.choisirBorneParmi(sources, "Borne contenant une carte Clan adverse : ");
			if (source == null) return null;
			Combattante cible = this.choisirCarteDans(source.formationDe(adversaire), true);
			if (cible == null) return null;
			List<Borne> destinations = new ArrayList<>();
			for (Borne borne : plateau.getBornes()) {
				if (!borne.estRevendiquee() && !borne.formationDe(joueur).estComplete()) destinations.add(borne);
			}
			Borne destination = this.choisirBorneParmi(destinations, "Borne ou la poser de votre cote : ");
			if (destination == null) return null;
			((Traitre) carte).cibler(source, cible, destination);
		} else if (carte instanceof ChasseurDeTete) {
			// Cette ruse ne demande aucune cible sur le plateau.
		} else {
			return null;
		}
		return new JouerTactique((CarteTactique) carte);
	}

	/** Retourne les bornes non revendiquées qui contiennent une cible admissible. */
	private List<Borne> bornesAvecCartes(Plateau plateau, Joueur proprietaire, boolean seulementClan) {
		List<Borne> resultat = new ArrayList<>();
		for (Borne borne : plateau.getBornes()) {
			if (borne.estRevendiquee()) continue;
			for (Combattante carte : borne.formationDe(proprietaire).getCartes()) {
				if (!seulementClan || carte instanceof CarteClan) {
					resultat.add(borne);
					break;
				}
			}
		}
		return resultat;
	}

	/** Demande un choix parmi une liste déjà filtrée de bornes légales. */
	private Borne choisirBorneParmi(List<Borne> choix, String message) {
		if (choix.isEmpty()) return null;
		for (int i = 0; i < choix.size(); i++) {
			System.out.println((i + 1) + " : Borne " + (choix.get(i).getPosition() + 1));
		}
		return choix.get(this.lireEntier(message, 1, choix.size()) - 1);
	}

	/** Propose les destinations légales de Stratège, plus 0 pour défausser. */
	private Borne choisirDestinationStratege(List<Borne> choix) {
		System.out.println("0 : Défausser la carte");
		for (int i = 0; i < choix.size(); i++) {
			System.out.println((i + 1) + " : Borne " + (choix.get(i).getPosition() + 1));
		}
		int numero = this.lireEntier("Destination : ", 0, choix.size());
		return numero == 0 ? null : choix.get(numero - 1);
	}

	/**
	 * Demande un numéro de borne.
	 * @param plateau le plateau
	 * @param message question affichée
	 * @return la borne choisie
	 */
	private Borne lireBorne(Plateau plateau, String message) {
		return plateau.getBorne(this.lireEntier(message, 1, 9) - 1);
	}

	/**
	 * Fait choisir une carte parmi celles d'une formation.
	 *
	 * @param seulementClan si vrai, seules les cartes Clan sont proposées
	 * @return la carte choisie, ou <code>null</code> s'il n'y en a aucune
	 */
	private Combattante choisirCarteDans(Formation formation, boolean seulementClan) {
		List<Combattante> choix = new ArrayList<>();
		for (Combattante c : formation.getCartes()) {
			if (!seulementClan || c instanceof CarteClan) {
				choix.add(c);
			}
		}
		if (choix.isEmpty()) {
			return null;
		}
		for (int i = 0; i < choix.size(); i++) {
			System.out.println((i + 1) + " : " + choix.get(i));
		}
		return choix.get(this.lireEntier("Quelle carte ? ", 1, choix.size()) - 1);
	}

	@Override
	public Paquet choisirPioche(Joueur joueur, Partie partie) {
		if (!partie.getPioche().estVide() && !partie.getPiocheTactique().estVide()) {
			int n = this.lireEntier("Piocher : 1 = carte Clan, 2 = carte Tactique : ", 1, 2);
			return n == 1 ? partie.getPioche() : partie.getPiocheTactique();
		}
		return StrategieJeu.super.choisirPioche(joueur, partie);
	}

	@Override
	public List<Carte> cartesARemettre(Joueur joueur, int nombre) {
		List<Carte> choisies = new ArrayList<>();
		List<Carte> restantes = new ArrayList<>(joueur.getMain());
		int n = Math.min(nombre, restantes.size());
		while (choisies.size() < n) {
			for (int i = 0; i < restantes.size(); i++) {
				System.out.println((i + 1) + " : " + restantes.get(i));
			}
			int numero = this.lireEntier("Carte a remettre sous la pioche : ", 1, restantes.size());
			choisies.add(restantes.remove(numero - 1));
		}
		return choisies;
	}

	@Override
	public List<Integer> choisirRevendications(Joueur joueur, Plateau plateau) {
		while (true) {
			System.out.println("Bornes a revendiquer (numeros 1 a 9 separes par des espaces, vide = aucune) : ");
			String ligne = Terminal.SAISIE.nextLine().trim();
			List<Integer> positions = new ArrayList<>();
			boolean correct = true;
			if (!ligne.isEmpty()) {
				for (String mot : ligne.split("\\s+")) {
					try {
						int n = Integer.parseInt(mot);
						if (n < 1 || n > 9) {
							correct = false;
						} else if (!positions.contains(n - 1)) {
							positions.add(n - 1);
						}
					} catch (NumberFormatException e) {
						correct = false;
					}
				}
			}
			if (correct) {
				return positions;
			}
			System.out.println("Saisie incorrecte, recommencez.");
		}
	}
}