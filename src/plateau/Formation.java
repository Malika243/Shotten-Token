package plateau;

import java.io.Serializable;

import java.util.ArrayList;
import java.util.Arrays;
import cartes.TroupeElite;
import java.util.Collections;
import java.util.List;

import cartes.Combattante;
import cartes.Couleur;

/**
 * Cartes posées par un joueur devant une borne.
 */
public class Formation implements Serializable {
	
	
	private static final long serialVersionUID = 1L;
	/**
	 * Cartes de la formation.
	 */
	private List<cartes.Combattante> cartes;
	/**
	 * Nombre de cartes attendu (3 ou 4).
	 */
	private int tailleMax;
	/**
	 * Ordre de complétion (0 si incomplète).
	 */
	private int ordreCompletion;/* qui a fini en premier */
	
	/**
	 * Crée une formation vide de trois cartes.
	 */
	public Formation() {
		this.cartes = new ArrayList<>();
		this.tailleMax = 3;
		this.ordreCompletion = 0;
	}
	
	/**
	 * Ajoute une carte.
	 * @param carte la carte
	 * @throws IllegalStateException si la formation est complète
	 */
	void ajouter(Combattante carte) {
		if (this.estComplete()) {
			throw new IllegalStateException("Formation déjà complète!!");
		}
		else {
			this.cartes.add(carte);
		}
	}
	
	/**
	 * Retire une carte.
	 * @param carte la carte
	 * @throws IllegalStateException si la carte est absente
	 */
	void retirer(Combattante carte) {
		if (this.cartes.contains(carte)) {
			this.cartes.remove(carte);	
		} 
		else {
			throw new IllegalStateException("Cette carte n'est pas dans la formation!!");
		}
		
	}
	
	/**
	 * Indique si la formation est complète.
	 * @return true si oui
	 */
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
	 *
	 * @return la somme des valeurs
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
	
	/**
	 * Donne la meilleure combinaison possible.
	 * @return la combinaison
	 * @throws IllegalStateException si la formation est incomplète
	 */
	public Combinaison evaluer() {
		if (!this.estComplete()) {
			throw new IllegalStateException("Formation incomplète : impossible d'évaluer!!");
		}
		int n = this.cartes.size();
		return this.meilleureCombinaison(0, new int[n], new Couleur[n]);
	}
	
	/**
	 * Teste récursivement les valeurs et couleurs des troupes d'élite.
	 * @param i indice de la carte traitée
	 * @param valeurs valeurs essayées
	 * @param couleurs couleurs essayées
	 * @return la meilleure combinaison
	 */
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

	/**
	 * Détermine le type et la somme.
	 * @param valeurs les valeurs
	 * @param couleurs les couleurs
	 * @return la combinaison
	 */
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
	
	/**
	 * Donne la taille attendue.
	 * @return la taille
	 */
	public int getTailleMax() {
		return tailleMax;
	}

	/**
	 * Donne les cartes.
	 * @return liste non modifiable
	 */
	public List<Combattante> getCartes() {
		return Collections.unmodifiableList(this.cartes);
	}

	/**
	 * Fixe l'ordre de complétion.
	 * @param ordreCompletion l'ordre
	 */
	void setOrdreCompletion(int ordreCompletion) {
		this.ordreCompletion = ordreCompletion;
	}

	/**
	 * Fixe la taille attendue.
	 * @param tailleMax la taille
	 */
	public void setTailleMax(int tailleMax) {
		this.tailleMax = tailleMax;
	}

	/**
	 * Donne l'ordre de complétion.
	 * @return l'ordre
	 */
	public int getOrdreCompletion() {
		return ordreCompletion;
	}
	/**
	 * Copie la formation.
	 * @return la copie
	 */
	public Formation copie() {
		Formation f = new Formation();
		f.tailleMax=this.tailleMax;
		f.cartes.addAll(this.cartes);
		f.ordreCompletion=this.ordreCompletion;
		return f;
	}
	/**
	 * Donne le nombre de cartes.
	 * @return ce nombre
	 */
	public int getNombreCartes() {
		return this.cartes.size();
	}
}
