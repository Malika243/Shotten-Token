package plateau;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import joueurs.Joueur;

public class Plateau implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final List<Borne> bornes = new ArrayList<>();
	private Joueur joueur1;
	private Joueur joueur2;
	

	public Plateau(Joueur joueur1, Joueur joueur2, RegleRevendication regle) {
		for (int i=0; i<9 ; i++) {
			this.bornes.add(new Borne(i,regle, joueur1, joueur2));
		}
		this.joueur1=joueur1;
		this.joueur2=joueur2;
	}
	public Borne getBorne(int position) {
		if (position < 0 || position > 8) {
			throw new IllegalArgumentException("Position invalide : " + position + " (attendu 0 à 8)");
		}
		return this.bornes.get(position);
	}
	
	public List<Borne> bornesDe (Joueur joueur ){
		List<Borne> bornesJoueur =new ArrayList<Borne>();
		
		for (Borne b : this.bornes) {
			if (b.getProprietaire()==joueur) {
				bornesJoueur.add(b);
			}
		}
		return bornesJoueur;
	}
	
	public int nbBornesDe (Joueur joueur) {
		return this.bornesDe(joueur).size();
	}
	
	// ici faut ajouter aJokerDe(joueur joueur) boolean
	
	public boolean troisAdjacentes(Joueur joueur) {
	    for (int i = 0; i <= 6; i++) {
	        if (this.bornes.get(i).getProprietaire() == joueur
	            && this.bornes.get(i + 1).getProprietaire() == joueur
	            && this.bornes.get(i + 2).getProprietaire() == joueur) {
	            return true;
	        }
	    }
	    return false;
	}
	
	public boolean cinqBornes(Joueur joueur) {
		if (this.bornesDe(joueur).size()>= 5) {
			return true;
		}
		else {
			return false;
		}
	}
	
	public Joueur verifierFin() {
		if (cinqBornes(this.joueur1) || troisAdjacentes(this.joueur1)) {
			return this.joueur1;
		}
		else if  (cinqBornes(this.joueur2) || troisAdjacentes(this.joueur2)) {
			return joueur2;
		}
		return null;
	}
	
	public List<Borne> getBornes() {
		return Collections.unmodifiableList(this.bornes);
	}

}
