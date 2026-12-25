package plateau;

import java.io.Serializable;

/**
 * Types de combinaison, de la plus faible à la plus forte.
 */
public enum TypeCombinaison implements Serializable {
	/** Trois cartes quelconques. */ SOMME,/** Valeurs successives. */ SUITE,/** Même couleur. */ COULEUR,/** Même valeur. */ BRELAN,/** Valeurs successives de même couleur. */ SUITE_COULEUR

}
