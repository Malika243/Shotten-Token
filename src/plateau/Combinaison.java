package plateau;

import java.io.Serializable;


public class Combinaison implements Comparable<Combinaison>, Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private TypeCombinaison type;
	private int somme;
	private int ordreCompletion;
	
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

	public TypeCombinaison getType() {
		return type;
	}

	public int getSomme() {
		return somme;
	}
	public int getOrdreCompletion() {
		return ordreCompletion;
	}
}
