package plateau;

import java.io.Serializable;


/**
 * Résultat d'une formation, comparable à un autre.
 */
public class Combinaison implements Comparable<Combinaison>, Serializable {
	private static final long serialVersionUID = 1L;
	/**
	 * Type de combinaison.
	 */
	private TypeCombinaison type;
	/**
	 * Somme des valeurs.
	 */
	private int somme;
	/**
	 * Ordre de complétion de la formation.
	 */
	private int ordreCompletion;
	
	/**
	 * Crée une combinaison.
	 * @param type le type
	 * @param somme la somme
	 * @param ordreCompletion l'ordre de complétion
	 */
	public Combinaison(TypeCombinaison type, int somme, int ordreCompletion) {
		this.type = type;
		this.somme = somme;
		this.ordreCompletion = ordreCompletion;
	}
	
	@Override
	public int compareTo(Combinaison autre) {
		if (this.type.ordinal() > autre.type.ordinal()) {
			return 1;
			
		}
		else if (this.type.ordinal() < autre.type.ordinal()){
			return -1;	
		}
		else {
			if (this.somme > autre.somme) {
				return 1;
			}
			else if (this.somme < autre.somme) {
				return -1;
			}
			else {
				if (this.ordreCompletion < autre.ordreCompletion) {
					return 1;
				}
				else if (this.ordreCompletion > autre.ordreCompletion){
					return -1;
				}
				else {
					return 0;
				}
			}
		}
		
	}

	/**
	 * Donne le type.
	 * @return le type
	 */
	public TypeCombinaison getType() {
		return type;
	}

	/**
	 * Donne la somme.
	 * @return la somme
	 */
	public int getSomme() {
		return somme;
	}
	/**
	 * Donne l'ordre de complétion.
	 * @return l'ordre
	 */
	public int getOrdreCompletion() {
		return ordreCompletion;
	}
}
