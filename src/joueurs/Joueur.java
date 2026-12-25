package joueurs;

import partie.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import cartes.Carte;
import plateau.Plateau;

public abstract class Joueur implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String nom;
	private List<Carte> main= new ArrayList<Carte>();
	private int points;
	private int nbTactiquesJoues;
	private StrategieJeu strategie;
	
	public Joueur(String nom, StrategieJeu strategie) {
		this.nom = nom;
		this.points=0;
		this.nbTactiquesJoues =0;
		this.strategie=strategie;
	}
	
	public StrategieJeu getStrategie() {
		return strategie;
	}

	public void setStrategie(StrategieJeu strategie) {
		this.strategie = strategie;
	}


	public String getNom() {
		return nom;
	}
	
	public void ajouterCarte(Carte carte) {
		this.main.add(carte);
	}
	
	public void retirerCarte(Carte carte) {
		if (!main.contains(carte)) {
			throw new IllegalArgumentException("Ce joueur n'a pas cette carte dans la main");
		}
		main.remove(carte);
	}
	
	public Action choisirAction(Partie partie) {
		return this.strategie.choisirAction(this, partie);
	}
	
	public Paquet choisirPioche(Partie partie) {
		return this.strategie.choisirPioche(this, partie);
	}

	public void piocher(Paquet paquet) {
		this.ajouterCarte(paquet.piocher());
	}
	
	public List<Carte> choisirCartesARemettre(int nombre){
		return this.strategie.cartesARemettre(this, nombre);
	}
	
	public List<Integer> choisirRevendications(Plateau plateau){
		return this.strategie.choisirRevendications(this, plateau);
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	public List<Carte> getMain() {
		return main;
	}

	public void setMain(List<Carte> main) {
		this.main = main;
	}

	public int getPoints() {
		return points;
	}

	public void setPoints(int points) {
		this.points = points;
	}

	public int getNbTactiquesJoues() {
		return nbTactiquesJoues;
	}

	public void setNbTactiquesJoues(int nbTactiquesJoues) {
		this.nbTactiquesJoues = nbTactiquesJoues;
	} 
	
	public void incrementerTactiquesJoues() {
	    this.nbTactiquesJoues++;
	}


}
