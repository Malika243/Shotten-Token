package joueurs;

import partie.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import cartes.Carte;
import plateau.Plateau;

/**
 * Joueur de la partie ; ses décisions sont déléguées à sa stratégie.
 */
public abstract class Joueur implements Serializable{
	
	private static final long serialVersionUID = 1L;
	/**
	 * Nom du joueur.
	 */
	private String nom;
	/**
	 * Cartes en main.
	 */
	private List<Carte> main= new ArrayList<Carte>();
	/**
	 * Points de victoire.
	 */
	private int points;
	/**
	 * Nombre de cartes Tactique jouées.
	 */
	private int nbTactiquesJoues;
	/**
	 * Stratégie qui prend les décisions.
	 */
	private StrategieJeu strategie;
	
	/**
	 * Crée un joueur.
	 * @param nom son nom
	 * @param strategie sa stratégie
	 */
	public Joueur(String nom, StrategieJeu strategie) {
		this.nom = nom;
		this.points=0;
		this.nbTactiquesJoues =0;
		this.strategie=strategie;
	}
	
	/**
	 * Donne la stratégie.
	 * @return la stratégie
	 */
	public StrategieJeu getStrategie() {
		return strategie;
	}

	/**
	 * Change la stratégie.
	 * @param strategie la nouvelle stratégie
	 */
	public void setStrategie(StrategieJeu strategie) {
		this.strategie = strategie;
	}


	/**
	 * Donne le nom.
	 * @return le nom
	 */
	public String getNom() {
		return nom;
	}
	
	/**
	 * Ajoute une carte à la main.
	 * @param carte la carte
	 */
	public void ajouterCarte(Carte carte) {
		this.main.add(carte);
	}
	
	/**
	 * Retire une carte de la main.
	 * @param carte la carte
	 * @throws IllegalArgumentException si la carte n'est pas en main
	 */
	public void retirerCarte(Carte carte) {
		if (!main.contains(carte)) {
			throw new IllegalArgumentException("Ce joueur n'a pas cette carte dans la main");
		}
		main.remove(carte);
	}
	
	/**
	 * Demande à la stratégie l'action du tour.
	 * @param partie la partie
	 * @return l'action choisie
	 */
	public Action choisirAction(Partie partie) {
		return this.strategie.choisirAction(this, partie);
	}
	
	/**
	 * Demande à la stratégie dans quelle pioche piocher.
	 * @param partie la partie
	 * @return la pioche choisie
	 */
	public Paquet choisirPioche(Partie partie) {
		return this.strategie.choisirPioche(this, partie);
	}

	/**
	 * Prend une carte dans un paquet.
	 * @param paquet le paquet
	 */
	public void piocher(Paquet paquet) {
		this.ajouterCarte(paquet.piocher());
	}
	
	/**
	 * Choisit les cartes à remettre sous les pioches.
	 * @param nombre nombre de cartes
	 * @return les cartes choisies
	 */
	public List<Carte> choisirCartesARemettre(int nombre){
		return this.strategie.cartesARemettre(this, nombre);
	}
	
	/**
	 * Choisit les bornes à revendiquer.
	 * @param plateau le plateau
	 * @return les positions des bornes
	 */
	public List<Integer> choisirRevendications(Plateau plateau){
		return this.strategie.choisirRevendications(this, plateau);
	}

	/**
	 * Change le nom.
	 * @param nom le nouveau nom
	 */
	public void setNom(String nom) {
		this.nom = nom;
	}

	/**
	 * Donne la main.
	 * @return les cartes en main
	 */
	public List<Carte> getMain() {
		return main;
	}

	/**
	 * Remplace la main.
	 * @param main la nouvelle main
	 */
	public void setMain(List<Carte> main) {
		this.main = main;
	}

	/**
	 * Donne les points de victoire.
	 * @return les points
	 */
	public int getPoints() {
		return points;
	}

	/**
	 * Fixe les points de victoire.
	 * @param points les points
	 */
	public void setPoints(int points) {
		this.points = points;
	}

	/**
	 * Donne le nombre de Tactiques jouées.
	 * @return ce nombre
	 */
	public int getNbTactiquesJoues() {
		return nbTactiquesJoues;
	}

	/**
	 * Fixe le nombre de Tactiques jouées.
	 * @param nbTactiquesJoues ce nombre
	 */
	public void setNbTactiquesJoues(int nbTactiquesJoues) {
		this.nbTactiquesJoues = nbTactiquesJoues;
	} 
	
	/**
	 * Ajoute une Tactique au compteur.
	 */
	public void incrementerTactiquesJoues() {
	    this.nbTactiquesJoues++;
	}


}
