package joueurs;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import controleur.*;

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


/**
 * Stratégie d'un joueur physique : les choix sont demandés au clavier.
 */
public class StrategieHumaine implements StrategieJeu {

	private static final long serialVersionUID = 1L;
	/**
	 * Nom du fichier de sauvegarde.
	 */
	private static final String FICHIER_SAUVEGARDE = "sauvegarde.ser";
	
	/** Pose une question jusqu'à obtenir un des choix proposés. */
	
	private int choisir(Plateau plateau, String question, Map<String, String> choix) {
		while (true) {
			String r = Controleur.getInstance().demander(new Demande(plateau, question,choix, false));
			if (choix.containsKey(r)) {
				return Integer.parseInt(r);
			}
			this.informer("Réponse non proposée, recommencez");
		}
	}
	
	/** Envoie un message à toutes les vues. */
	
	private void informer(String texte) {
		Controleur.getInstance().message(texte);
	}
	
	/** Numérote les éléments d'une liste à partir de 1. */
	
	private Map<String, String> numeroter(List<?> elements){
		Map<String, String> choix = new LinkedHashMap<>();
		for (int i = 0; i < elements.size(); i++) {
			choix.put(String.valueOf(i+1),  String.valueOf(elements.get(i)));
			
		}
		return choix;
	}
	
	/** Donne un choix numéroté pour chaque borne de la liste. */
	
	private Map<String, String> libellesBornes(List<Borne> bornes){
		List<String> noms = new ArrayList<>();
		for (Borne borne : bornes)	{
			noms.add("Borne "+ (borne.getPosition()+1));
		}
		return this.numeroter(noms);
	}

	@Override
	public Action choisirAction(Joueur joueur, Partie partie) {
		while (true) {
			Map<String, String> choix = this.numeroter(joueur.getMain());
			choix.put("0", "Passer");
			choix.put("-1", "Sauvegarder");
			int numero = this.choisir(partie.getPlateau(),
			        "Défausse : " + partie.getDefausse().getCartes()
			        + "\n" + joueur.getNom() + ", choisissez une carte :", choix);
			if (numero == -1) {
				this.sauvegarder(partie);
			} else if (numero == 0) {
				Action passer = new Passer();
				if (passer.estValide(partie, joueur)) {
					return passer;
				}
				this.informer("Vous ne pouvez pas passer : une carte Clan est encore jouable.");
			} else {
				Carte carte = joueur.getMain().get(numero - 1);
				if (carte instanceof CarteTactique
						&& !((CarteTactique) carte).peutEtreJouee(partie, joueur)) {
					this.informer("Cette carte Tactique ne peut pas être jouée maintenant (limite ou cible indisponible).");
					continue;
				}
				Action coup = this.construireAction(carte, joueur, partie);
				if (coup != null && coup.estValide(partie, joueur)) {
					return coup;
				}
				this.informer("Coup impossible, recommencez.");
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
			this.informer("Sauvegarde impossible : " + e.getMessage());
			return;
		}
		Map<String, String> choix = new LinkedHashMap<>();
	    choix.put("1", "Continuer");
	    choix.put("2", "Quitter");
	    if (this.choisir(null, "Partie sauvegardée. Que faire ?", choix) == 2) {
	        this.informer("À bientôt !");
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
			return new PoserCarte(carte, this.choisir(null, "Sur quelle borne ?",
			        this.libellesBornes(plateau.getBornes())) - 1);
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
	private Borne choisirBorneParmi(List<Borne> bornes, String message) {
	    if (bornes.isEmpty()) return null;
	    return bornes.get(this.choisir(null, message, this.libellesBornes(bornes)) - 1);
	}

	/** Propose les destinations légales de Stratège, plus 0 pour défausser. */
	private Borne choisirDestinationStratege(List<Borne> bornes) {
		Map<String, String> choix = this.libellesBornes(bornes);
	    choix.put("0", "Défausser la carte");
	    int numero = this.choisir(null, "Destination :", choix);
	    return numero == 0 ? null : bornes.get(numero - 1);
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
		return choix.get(this.choisir(null, "Quelle carte ?", this.numeroter(choix)) - 1);
	}

	@Override
	public Paquet choisirPioche(Joueur joueur, Partie partie) {
		if (!partie.getPioche().estVide() && !partie.getPiocheTactique().estVide()) {
			int n = this.choisir(null, "Dans quelle pioche ?",
			        this.numeroter(List.of("Carte Clan", "Carte Tactique")));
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
			int numero = this.choisir(null, "Carte à remettre sous la pioche :",
		            this.numeroter(restantes));
			choisies.add(restantes.remove(numero - 1));
		}
		return choisies;
	}

	@Override
	public List<Integer> choisirRevendications(Joueur joueur, Plateau plateau) {
		Plateau aDessiner = plateau;
		while (true) {
			String ligne = Controleur.getInstance().demander(new Demande(aDessiner,
	                joueur.getNom() + ", bornes à revendiquer (ex : 1 3, vide = aucune) :",
	                this.libellesBornes(plateau.getBornes()), true));
			aDessiner = null;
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
			this.informer("Saisie incorrecte, recommencez.");
		}
	}
}