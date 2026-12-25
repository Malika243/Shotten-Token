package plateau;

import java.io.Serializable;

import joueurs.Joueur;

/**
 * Règle qui évalue les formations d'une borne (patron Stratégie).
 */
public interface RegleRevendication extends Serializable {
	
	
	/**
	 * Évalue une formation.
	 * @param formation la formation
	 * @return la combinaison
	 */
	public Combinaison evaluer(Formation formation);
	
	/**
	 * Donne le joueur dont la formation l'emporte.
	 * @param borne la borne
	 * @return le gagnant, ou null en cas d'égalité
	 */
	default Joueur gagnant(Borne borne) {
		Combinaison comb1 = this.evaluer(borne.getFormation1());
		Combinaison comb2 = this.evaluer(borne.getFormation2());
		int i = comb1.compareTo(comb2);
		if (i > 0) {
			return borne.getJoueur1();
		} else if (i < 0) {
			return borne.getJoueur2();
		} else {
			throw new IllegalStateException("Egalite parfaite impossible : ordreCompletion non renseigne ? "
					+ "(utiliser Borne.poser() et non Formation.ajouter())");
		}
	}

}
