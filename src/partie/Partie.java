package partie;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import cartes.Carte;
import cartes.CarteTactique;
import cartes.Combattante;
import cartes.Extension;
import cartes.FabriqueCartes;
import cartes.Joker;
import cartes.TroupeElite;
import joueurs.Action;
import joueurs.Joueur;
import joueurs.Passer;
import plateau.Borne;
import plateau.Plateau;
import plateau.RegleStandard;

/**
 * Partie de Schotten Totten (patron Singleton : une seule partie à la fois).
 * Elle prépare les manches, fait jouer les joueurs à tour de rôle, gère les
 * revendications, les pioches et les points.
 */
public class Partie implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * Points marqués par le vainqueur d'une manche.
	 */
	private static final int POINTS_VICTOIRE = 5;
	/**
	 * Instance unique (patron Singleton).
	 */
	private static Partie instance;

	/**
	 * Les deux joueurs.
	 */
	private final Joueur[] joueurs = new Joueur[2];
	/**
	 * Indique si la variante Tactique est active.
	 */
	private boolean tactique;
	/**
	 * Extensions choisies.
	 */
	private List<Extension> extensions = new ArrayList<>();
	/**
	 * Nombre de manches prévues.
	 */
	private int nbManches;
	/**
	 * Numéro de la manche en cours.
	 */
	private int mancheCourante = 1;
	/**
	 * Indique si une manche est commencée.
	 */
	private boolean mancheEnCours;
	/**
	 * Indice du joueur dont c'est le tour.
	 */
	private int courant;
	/**
	 * Plateau de la manche.
	 */
	private Plateau plateau;
	/**
	 * Pioche des cartes Clan.
	 */
	private Paquet pioche;
	/**
	 * Pioche des cartes Tactique.
	 */
	private Paquet piocheTactique;
	/**
	 * Défausse.
	 */
	private Paquet defausse;
	/**
	 * Toutes les cartes de la manche.
	 */
	private List<Carte> toutesLesCartes = new ArrayList<>();
	/**
	 * Donne la liste des observateurs, créée si besoin.
	 * @return les observateurs
	 */
	private transient List<ObservateurPartie> observateurs;

	/**
	 * Constructeur privé (patron Singleton).
	 */
	private Partie() {
		// Constructeur privé : on passe par getInstance().
	}

	/**
	 * Donne l'unique partie, en la créant (vide) au premier appel.
	 */
	public static Partie getInstance() {
		if (instance == null) {
			instance = new Partie();
		}
		return instance;
	}

	/**
	 * Remplace la partie en cours (utilisé au chargement d'une sauvegarde).
	 */
	public static void remplacerInstance(Partie partie) {
		instance = partie;
	}

	/**
	 * Prépare une nouvelle partie.
	 *
	 * @param j1         le premier joueur
	 * @param j2         le second joueur
	 * @param tactique   vrai pour jouer avec la variante tactique
	 * @param extensions les extensions choisies (vide si aucune)
	 * @param nbManches  le nombre de manches à jouer
	 */
	public void configurer(Joueur j1, Joueur j2, boolean tactique, List<Extension> extensions, int nbManches) {
		this.joueurs[0] = j1;
		this.joueurs[1] = j2;
		this.tactique = tactique;
		this.extensions = extensions;
		this.nbManches = nbManches;
		this.mancheCourante = 1;
		this.mancheEnCours = false;
	}

	/**
	 * Donne la taille de la main selon la variante.
	 * @return 7 en variante Tactique, 6 sinon
	 */
	private int tailleMain() {
		return this.tactique ? 7 : 6;
	}

	/**
	 * Prépare une manche : nouveau plateau, pioches mélangées, mains distribuées.
	 */
	public void nouvelleManche() {
		this.plateau = new Plateau(this.joueurs[0], this.joueurs[1], new RegleStandard());
		List<Carte> clan = new ArrayList<>(FabriqueCartes.creerCartesClan());
		List<Carte> tactiques = new ArrayList<>();
		if (this.tactique) {
			tactiques.addAll(FabriqueCartes.creerCartesTactique());
		}
		for (Extension extension : this.extensions) {
			for (Carte carte : extension.getCartes()) {
				if (carte instanceof TroupeElite) {
					((TroupeElite) carte).reinitialiser();
				}
				if (carte instanceof CarteTactique) {
					if (this.tactique) {
						tactiques.add(carte);
					}
				} else {
					clan.add(carte);
				}
			}
		}
		this.pioche = new Paquet(new LinkedList<>(clan));
		this.piocheTactique = new Paquet(new LinkedList<>(tactiques));
		this.defausse = new Paquet(new LinkedList<Carte>());
		this.pioche.melanger();
		this.piocheTactique.melanger();
		this.toutesLesCartes = new ArrayList<>(clan);
		this.toutesLesCartes.addAll(tactiques);
		for (Joueur joueur : this.joueurs) {
			joueur.setMain(new ArrayList<Carte>());
			joueur.setNbTactiquesJoues(0);
			while (joueur.getMain().size() < this.tailleMain()) {
				joueur.piocher(this.pioche);
			}
		}
		this.courant = (this.mancheCourante - 1) % 2;
		this.mancheEnCours = true;
	}

	/**
	 * Revendique les bornes demandées par la stratégie du joueur : revendication
	 * normale d'abord, sinon revendication avec preuve.
	 */
	private void revendiquer(Joueur joueur) {
	    for (int position : joueur.choisirRevendications(this.plateau)) {
	        Borne borne = this.plateau.getBorne(position);
	        if (!borne.estRevendiquee()
	                && (borne.revendiquer(joueur) || borne.revendiquerAvecPreuve(joueur,
	                        this.cartesPossibles(this.getAdversaire(joueur))))) {
	            this.evenement(joueur.getNom() + " revendique la borne " + (position + 1) + ".");
	        } else if (joueur instanceof joueurs.JoueurPhysique) {
	            this.evenement("Revendication refusée pour la borne " + (position + 1) + ".");
	        }
	    }
	}

	/**
	 * Cartes qui combattent et qui peuvent encore être posées : toutes celles qui ne sont
	 * ni sur le plateau ni dans la défausse. Les troupes d'élite (Joker...) en font partie,
	 * et la main du joueur n'est pas écartée (règle sur la preuve irréfutable).
	 */
	public List<Combattante> cartesPossibles() {
		return this.cartesPossibles(null);
	}

	/**
	 * Cartes combattantes encore inconnues qui pourraient compléter la formation adverse.
	 * Un Joker non joué n'est pas possible si ce joueur a déjà un Joker sur le plateau.
	 *
	 * @param joueurAdverse joueur dont on simule la future formation, ou null pour ne pas
	 *                      appliquer la restriction propre au Joker
	 * @return les cartes encore possibles pour ce joueur
	 */
	public List<Combattante> cartesPossibles(Joueur joueurAdverse) {
		Set<Carte> visibles = new HashSet<>();
		for (Borne borne : this.plateau.getBornes()) {
			for (Combattante carte : borne.getFormation1().getCartes()) {
				visibles.add((Carte) carte);
			}
			for (Combattante carte : borne.getFormation2().getCartes()) {
				visibles.add((Carte) carte);
			}
		}
		visibles.addAll(this.defausse.getCartes());
		boolean jokerDejaPose = joueurAdverse != null && aDejaUnJoker(joueurAdverse);
		List<Combattante> possibles = new ArrayList<>();
		for (Carte carte : this.toutesLesCartes) {
			if (carte instanceof Combattante && !visibles.contains(carte)
					&& !(jokerDejaPose && carte instanceof Joker)) {
				possibles.add((Combattante) carte);
			}
		}
		return possibles;
	}

	/**
	 * Indique si le joueur a un Joker sur le plateau.
	 * @param joueur le joueur
	 * @return true si c'est le cas
	 */
	private boolean aDejaUnJoker(Joueur joueur) {
		for (Borne borne : this.plateau.getBornes()) {
			for (Combattante carte : borne.formationDe(joueur).getCartes()) {
				if (carte instanceof Joker) return true;
			}
		}
		return false;
	}

	/**
	 * Fait piocher le joueur s'il a une main incomplète.
	 * @param joueur le joueur
	 */
	private void piocher(Joueur joueur) {
		if (joueur.getMain().size() >= this.tailleMain()) {
			return;
		}
		Paquet source = joueur.choisirPioche(this);
		if (source != null && !source.estVide()) {
			joueur.piocher(source);
		}
	}

	/**
	 * Joue une manche jusqu'à sa fin : un joueur contrôle 5 bornes ou 3 bornes
	 * adjacentes, ou plus personne ne peut jouer (deux passes de suite).
	 *
	 * @return le gagnant de la manche, ou <code>null</code> si personne ne gagne
	 */
	public Joueur jouerManche() {
		int passes = 0;
		while (passes < 2) {
			Joueur joueur = this.joueurs[this.courant];
			Action action = joueur.choisirAction(this);
			action.executer(this, joueur);
			this.evenement(joueur.getNom() + " " + action + ".");
			passes = action instanceof Passer ? passes + 1 : 0;
			this.revendiquer(joueur);
			Joueur vainqueur = this.plateau.verifierFin();
			if (vainqueur != null) {
				return vainqueur;
			}
			this.piocher(joueur);
			this.courant = 1 - this.courant;
		}
		for (Joueur joueur : this.joueurs) {
			this.revendiquer(joueur);
		}
		return this.plateau.verifierFin();
	}

	/**
	 * Attribue les points de la manche : 5 points au gagnant et, au perdant, autant de
	 * points que de bornes contrôlées. Sans gagnant, chaque joueur marque ses bornes.
	 */
	public void terminerManche(Joueur gagnant) {
		if (gagnant == null) {
			for (Joueur joueur : this.joueurs) {
				joueur.setPoints(joueur.getPoints() + this.plateau.nbBornesDe(joueur));
			}
			this.evenement("Manche " + this.mancheCourante + " : personne ne gagne.");
			return;
		}
		Joueur perdant = this.getAdversaire(gagnant);
		gagnant.setPoints(gagnant.getPoints() + POINTS_VICTOIRE);
		perdant.setPoints(perdant.getPoints() + this.plateau.nbBornesDe(perdant));
		this.evenement(gagnant.getNom() + " remporte la manche " + this.mancheCourante + ".");
	}

	/**
	 * Joue (ou reprend) la partie : toutes les manches, puis des manches de départage
	 * tant que les deux joueurs ont le même nombre de points.
	 *
	 * @return le vainqueur de la partie
	 */
	public Joueur jouerPartie() {
		while (this.mancheCourante <= this.nbManches || this.joueurs[0].getPoints() == this.joueurs[1].getPoints()) {
			if (!this.mancheEnCours) {
				this.nouvelleManche();
			}
			Joueur gagnant = this.jouerManche();
			this.mancheEnCours = false;
			this.terminerManche(gagnant);
			this.mancheCourante++;
		}
		Joueur vainqueur = this.joueurs[0].getPoints() > this.joueurs[1].getPoints() ? this.joueurs[0]
				: this.joueurs[1];
		this.evenement("Fin de la partie : " + vainqueur.getNom() + " gagne avec " + vainqueur.getPoints()
				+ " points.");
		return vainqueur;
	}

	/**
	 * Abonne un observateur aux événements.
	 * @param observateur l'observateur
	 */
	public void ajouterObservateur(ObservateurPartie observateur) {
		this.observateurs().add(observateur);
	}

	/**
	 * Donne la liste des observateurs, créée si besoin.
	 * @return les observateurs
	 */
	private List<ObservateurPartie> observateurs() {
		if (this.observateurs == null) {
			this.observateurs = new ArrayList<>();
		}
		return this.observateurs;
	}

	/**
	 * Transmet un message aux observateurs.
	 * @param message le message
	 */
	private void evenement(String message) {
		for (ObservateurPartie observateur : this.observateurs()) {
			observateur.evenement(this, message);
		}
	}

	/**
	 * Donne l'adversaire d'un joueur.
	 * @param j le joueur
	 * @return son adversaire
	 */
	public Joueur getAdversaire(Joueur j) {
		return j == this.joueurs[0] ? this.joueurs[1] : this.joueurs[0];
	}

	/**
	 * Donne le plateau.
	 * @return le plateau
	 */
	public Plateau getPlateau() {
		return this.plateau;
	}

	/**
	 * Donne la pioche Clan.
	 * @return la pioche
	 */
	public Paquet getPioche() {
		return this.pioche;
	}

	/**
	 * Donne la pioche Tactique.
	 * @return la pioche
	 */
	public Paquet getPiocheTactique() {
		return this.piocheTactique;
	}

	/**
	 * Donne la défausse.
	 * @return la défausse
	 */
	public Paquet getDefausse() {
		return this.defausse;
	}

	/**
	 * Donne les joueurs.
	 * @return les deux joueurs
	 */
	public Joueur[] getJoueurs() {
		return this.joueurs;
	}
}