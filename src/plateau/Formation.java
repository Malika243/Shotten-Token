package plateau;

import java.io.Serializable;

import java.util.ArrayList;
import java.util.Arrays;
import cartes.TroupeElite;
import java.util.Collections;
import java.util.List;

import cartes.Combattante;
import cartes.Couleur;

public class Formation implements Serializable {
	
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private List<cartes.Combattante> cartes;
	private int tailleMax;
	private int ordreCompletion;/* qui a fini en premier */
	
	public Formation() {
		this.cartes = new ArrayList<>();
		this.tailleMax = 3;
		this.ordreCompletion = 0;
	}
	
	void ajouter(Combattante carte) {
		if (this.estComplete()) {
			throw new IllegalStateException("Formation déjà complète!!");
		}
		else {
			this.cartes.add(carte);
		}
	}
	
	void retirer(Combattante carte) {
		if (this.cartes.contains(carte)) {
			this.cartes.remove(carte);	
		} 
		else {
			throw new IllegalStateException("Cette carte n'est pas dans la formation!!");
		}
		
	}
	
	public boolean estComplete() {
		
		if (this.cartes.size() == this.tailleMax) {
			return true;
		}
		else {
			return false;
		}
	}
	
	/**
	 * Somme des valeurs. Une troupe d'élite pas encore fixée compte pour sa valeur maximale.
	 */
	public int getSomme() {
		int somme = 0;
		for (Combattante c : this.cartes) {
			if (c instanceof TroupeElite && !((TroupeElite) c).estFixee()) {
				somme += Collections.max(((TroupeElite) c).valeursPossibles());
			} else {
				somme += c.getValeur();
			}
		}
		return somme;
	}
	
	public Combinaison evaluer() {
		if (!this.estComplete()) {
			throw new IllegalStateException("Formation incomplète : impossible d'évaluer!!");
		}
		int n = this.cartes.size();
		return this.meilleureCombinaison(0, new int[n], new Couleur[n]);
	}
	
	private Combinaison meilleureCombinaison(int i, int[] valeurs, Couleur[] couleurs) {
		if (i == this.cartes.size()) {
			return this.calculer(valeurs, couleurs);
		}
		Combattante carte = this.cartes.get(i);
		if (carte instanceof TroupeElite && !((TroupeElite) carte).estFixee()) {
			Combinaison meilleure = null;
			for (int v : ((TroupeElite) carte).valeursPossibles()) {
				for (Couleur c : Couleur.values()) {
					valeurs[i] = v;
					couleurs[i] = c;
					Combinaison essai = this.meilleureCombinaison(i + 1, valeurs, couleurs);
					if (meilleure == null || essai.compareTo(meilleure) > 0) {
						meilleure = essai;
					}
				}
			}
			return meilleure;
		}
		valeurs[i] = carte.getValeur();
		couleurs[i] = carte.getCouleur();
		return this.meilleureCombinaison(i + 1, valeurs, couleurs);
	}

	private Combinaison calculer(int[] valeurs, Couleur[] couleurs) {
		boolean memeCouleur = true;
		boolean memeValeur = true;
		int somme = 0;
		for (int i = 0; i < valeurs.length; i++) {
			somme += valeurs[i];
			memeCouleur = memeCouleur && couleurs[i] == couleurs[0];
			memeValeur = memeValeur && valeurs[i] == valeurs[0];
		}
		int[] tri = valeurs.clone();
		Arrays.sort(tri);
		boolean suite = true;
		for (int i = 1; i < tri.length; i++) {
			suite = suite && tri[i] == tri[i - 1] + 1;
		}
		TypeCombinaison type;
		if (suite && memeCouleur) {
			type = TypeCombinaison.SUITE_COULEUR;
		} else if (memeValeur) {
			type = TypeCombinaison.BRELAN;
		} else if (memeCouleur) {
			type = TypeCombinaison.COULEUR;
		} else if (suite) {
			type = TypeCombinaison.SUITE;
		} else {
			type = TypeCombinaison.SOMME;
		}
		return new Combinaison(type, somme, this.ordreCompletion);
	}
	
	public int getTailleMax() {
		return tailleMax;
	}

	public List<Combattante> getCartes() {
		return Collections.unmodifiableList(this.cartes);
	}

	void setOrdreCompletion(int ordreCompletion) {
		this.ordreCompletion = ordreCompletion;
	}

	public void setTailleMax(int tailleMax) {
		this.tailleMax = tailleMax;
	}

	public int getOrdreCompletion() {
		return ordreCompletion;
	}
	public Formation copie() {
		Formation f = new Formation();
		f.tailleMax=this.tailleMax;
		f.cartes.addAll(this.cartes);
		f.ordreCompletion=this.ordreCompletion;
		return f;
	}
	public int getNombreCartes() {
		return this.cartes.size();
	}
}
