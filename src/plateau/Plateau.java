package plateau;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import joueurs.Joueur;

/**
 * Frontière composée de neuf bornes.
 */
public class Plateau implements Serializable{
	
	private static final long serialVersionUID = 1L;
	/**
	 * Les neuf bornes.
	 */
	private final List<Borne> bornes = new ArrayList<>();
	/**
	 * Premier joueur.
	 */
	private Joueur joueur1;
	/**
	 * Second joueur.
	 */
	private Joueur joueur2;
	

	/**
	 * Crée le plateau.
	 * @param joueur1 premier joueur
	 * @param joueur2 second joueur
	 * @param regle règle initiale
	 */
	public Plateau(Joueur joueur1, Joueur joueur2, RegleRevendication regle) {
		for (int i=0; i<9 ; i++) {
			this.bornes.add(new Borne(i,regle, joueur1, joueur2));
		}
		this.joueur1=joueur1;
		this.joueur2=joueur2;
	}
	/**
	 * Donne une borne.
	 * @param position de 0 à 8
	 * @return la borne
	 */
	public Borne getBorne(int position) {
		if (position < 0 || position > 8) {
			throw new IllegalArgumentException("Position invalide : " + position + " (attendu 0 à 8)");
		}
		return this.bornes.get(position);
	}
	
	/**
	 * Donne les bornes d'un joueur.
	 * @param joueur le joueur
	 * @return ses bornes
	 */
	public List<Borne> bornesDe (Joueur joueur ){
		List<Borne> bornesJoueur =new ArrayList<Borne>();
		
		for (Borne b : this.bornes) {
			if (b.getProprietaire()==joueur) {
				bornesJoueur.add(b);
			}
		}
		return bornesJoueur;
	}
	
	/**
	 * Compte les bornes d'un joueur.
	 * @param joueur le joueur
	 * @return le nombre
	 */
	public int nbBornesDe (Joueur joueur) {
		return this.bornesDe(joueur).size();
	}
	
	// ici faut ajouter aJokerDe(joueur joueur) boolean
	
	/**
	 * Indique si le joueur a trois bornes adjacentes.
	 * @param joueur le joueur
	 * @return true si oui
	 */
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
	
	/**
	 * Indique si le joueur a au moins cinq bornes.
	 * @param joueur le joueur
	 * @return true si oui
	 */
	public boolean cinqBornes(Joueur joueur) {
		if (this.bornesDe(joueur).size()>= 5) {
			return true;
		}
		else {
			return false;
		}
	}
	
	/**
	 * Cherche un vainqueur de la manche.
	 * @return le vainqueur ou null
	 */
	public Joueur verifierFin() {
		if (cinqBornes(this.joueur1) || troisAdjacentes(this.joueur1)) {
			return this.joueur1;
		}
		else if  (cinqBornes(this.joueur2) || troisAdjacentes(this.joueur2)) {
			return joueur2;
		}
		return null;
	}
	
	/**
	 * Donne les bornes.
	 * @return la liste des bornes
	 */
	public List<Borne> getBornes() {
		return Collections.unmodifiableList(this.bornes);
	}

}
