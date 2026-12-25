package plateau;


import java.io.Serializable;
import java.util.List;

import cartes.*;
import joueurs.Joueur;

/**
 * Borne de la frontière, avec la formation de chaque joueur.
 */
public class Borne implements Serializable{
	
	private static final long serialVersionUID = 1L;
	/**
	 * Position sur la frontière, de 0 à 8.
	 */
	private int position; 
	/**
	 * Joueur ayant revendiqué la borne, ou null.
	 */
	private Joueur proprietaire=null;
	/**
	 * Règle de comparaison des formations.
	 */
	private RegleRevendication regle;
	/**
	 * Premier joueur.
	 */
	private Joueur joueur1;
	/**
	 * Second joueur.
	 */
	private Joueur joueur2;
	/**
	 * Formation du premier joueur.
	 */
	private Formation formation1;
	/**
	 * Formation du second joueur.
	 */
	private Formation formation2;
	/**
	 * Mode de combat appliqué, ou null.
	 */
	private ModeCombat mode;
	
	/**
	 * Crée une borne.
	 * @param position sa position
	 * @param regle la règle
	 * @param joueur1 premier joueur
	 * @param joueur2 second joueur
	 */
	public Borne(int position, RegleRevendication regle, Joueur joueur1, Joueur joueur2) {
		
		this.position = position;
		this.regle = regle;
		this.joueur1 = joueur1;
		this.joueur2 = joueur2;
		this.formation1 = new Formation();
		this.formation2 = new Formation();
		this.mode=null;
	}
	
	/**
	 * Donne l'autre joueur.
	 * @param joueur le joueur
	 * @return son adversaire
	 */
	private Joueur adversaire(Joueur joueur) {
	    if (joueur == this.joueur1) {
	        return this.joueur2;
	    }
	    if (joueur == this.joueur2) {
	        return this.joueur1;
	    }
	    throw new IllegalStateException("Ce joueur n'est pas sur cette borne.");
	}

	/**
	 * Indique si le joueur peut poser une carte.
	 * @param joueur le joueur
	 * @return true si la pose est possible
	 */
	public boolean peutPoser(Joueur joueur) {
	    return !this.estRevendiquee() && !this.formationDe(joueur).estComplete();
	}

	/**
	 * Pose une carte et note l'ordre de complétion.
	 * @param carte la carte
	 * @param joueur le joueur
	 * @throws IllegalStateException si la borne est revendiquée
	 */
	public void poser(Combattante carte, Joueur joueur) {
	    if (this.estRevendiquee()) {
	        throw new IllegalStateException("Borne déjà revendiquée.");
	    }
	    Formation f = this.formationDe(joueur);
	    f.ajouter(carte);
	    if (f.estComplete()) {
	        if (this.formationDe(this.adversaire(joueur)).estComplete()) {
	            f.setOrdreCompletion(2);
	        } else {
	            f.setOrdreCompletion(1);
	        }
	    }
	}

	/**
	 * Retire une carte de la formation d'un joueur.
	 * @param carte la carte
	 * @param joueur le joueur
	 * @throws IllegalStateException si la borne est revendiquée
	 */
	public void retirer(Combattante carte, Joueur joueur) {
	    if (this.estRevendiquee()) {
	        throw new IllegalStateException("Borne déjà revendiquée.");
	    }
	    this.formationDe(joueur).retirer(carte);
	    this.corrigerOrdres();
	}
	
	/**
	 * Met à jour les ordres de complétion.
	 */
	private void corrigerOrdres() {
	    if (!this.formation1.estComplete()) {
	        this.formation1.setOrdreCompletion(0);
	    }
	    if (!this.formation2.estComplete()) {
	        this.formation2.setOrdreCompletion(0);
	    }
	    if (this.formation1.estComplete() && !this.formation2.estComplete()) {
	        this.formation1.setOrdreCompletion(1);
	    }
	    if (this.formation2.estComplete() && !this.formation1.estComplete()) {
	        this.formation2.setOrdreCompletion(1);
	    }
	}

	/**
	 * Revendique la borne quand les deux formations sont complètes.
	 * @param joueur le demandeur
	 * @return true si la revendication réussit
	 */
	public boolean revendiquer(Joueur joueur) {
	    Formation mienne = this.formationDe(joueur);
	    Formation adverse = this.formationDe(this.adversaire(joueur));
	    if (this.estRevendiquee() || !mienne.estComplete() || !adverse.estComplete()) {
	        return false;
	    }
	    if (this.regle.gagnant(this) == joueur) {
	        this.proprietaire = joueur;
	        return true;
	    }
	    return false;
	}
	
	/**
	 * Revendique la borne si l'adversaire ne peut plus gagner.
	 * @param joueur le demandeur
	 * @param possibles cartes que l'adversaire pourrait encore poser
	 * @return true si la preuve est établie
	 */
	public boolean revendiquerAvecPreuve(Joueur joueur, List<Combattante> possibles) {
		if (this.estRevendiquee()) {
			return false;
		}
		Formation mienne = this.formationDe(joueur);
		Formation adverse = this.formationDe(this.adversaire(joueur));
		if (!mienne.estComplete() || adverse.estComplete()) {
			return false;
		}
		Combinaison maCombinaison = this.regle.evaluer(mienne);
		Formation essai = adverse.copie();
		essai.setOrdreCompletion(mienne.getOrdreCompletion() + 1);
		if (!this.peutBattre(essai, possibles, 0, maCombinaison)) {
			this.proprietaire = joueur;
	        return true;
		}
		return false;
		
	}
	
	
	/**
	 * Donne la formation d'un joueur.
	 * @param joueur le joueur
	 * @return sa formation
	 * @throws IllegalStateException si le joueur est inconnu
	 */
	public Formation formationDe(Joueur joueur) {
		if (joueur == this.joueur1) {
			return this.formation1;
		}
		else if (joueur == this.joueur2) {
			return this.formation2;
		}
		else {
			throw new IllegalStateException("ceci n'est pas un joueur");
		}	
	}
	
	/**
	 * Indique si une formation d'essai bat une combinaison.
	 * @param essai formation testée
	 * @param maCombinaison combinaison à battre
	 * @return true si elle est battue
	 */
	private boolean battu(Formation essai, Combinaison maCombinaison) {
		return this.regle.evaluer(essai).compareTo(maCombinaison) > 0;
	}

	/**
	 * Essaie récursivement de compléter la formation adverse.
	 * @param essai formation testée
	 * @param possibles cartes disponibles
	 * @param debut indice de départ
	 * @param maCombinaison combinaison à battre
	 * @return true si un complément gagne
	 */
	private boolean peutBattre(Formation essai, List<Combattante> possibles,
            int debut, Combinaison maCombinaison) {
		if (essai.estComplete()) {
			return battu(essai, maCombinaison);
		}
		for (int i = debut; i < possibles.size(); i++) {
			Combattante carte = possibles.get(i);
			// Un joueur ne peut placer qu'un seul Joker dans toutes ses formations.
			if (carte instanceof Joker && contientJoker(essai)) {
				continue;
			}
			essai.ajouter(carte);
			boolean battue = peutBattre(essai, possibles, i + 1, maCombinaison);
			essai.retirer(carte);
			if (battue) {
				return true;
			}
		}
		return false;
	}
	
	/**
	 * Indique si la formation contient un Joker.
	 * @param formation la formation
	 * @return true si oui
	 */
	private boolean contientJoker(Formation formation) {
		for (Combattante carte : formation.getCartes()) {
			if (carte instanceof Joker) return true;
		}
		return false;
	}

	/**
	 * Porte les formations à quatre cartes.
	 * @throws IllegalStateException si la borne est revendiquée
	 */
	public void passerEnCombatDeBoue() {
		if (this.estRevendiquee()) {
			throw new IllegalStateException("Borne déjà revendiquée.");
		}
		this.formation1.setTailleMax(4);
		this.formation2.setTailleMax(4);
		this.corrigerOrdres();
	}
	
	

	
	/**
	 * Donne la position.
	 * @return la position
	 */
	public int getPosition() {
		return position;
	}

	/**
	 * Donne le premier joueur.
	 * @return ce joueur
	 */
	public Joueur getJoueur1() {
		return joueur1;
	}
	
	/**
	 * Donne le second joueur.
	 * @return ce joueur
	 */
	public Joueur getJoueur2() {
		return joueur2;
	}

	/**
	 * Donne la première formation.
	 * @return la formation
	 */
	public Formation getFormation1() {
		return formation1;
	}

	/**
	 * Donne la seconde formation.
	 * @return la formation
	 */
	public Formation getFormation2() {
		return formation2;
	}
	
	/**
	 * Indique si la borne est revendiquée.
	 * @return true si elle l'est
	 */
	public boolean estRevendiquee() {
		if (proprietaire != null) {
			return true;
		}
		else {
			return false;
		}
	}
	

	/**
	 * Donne le propriétaire.
	 * @return le joueur ou null
	 */
	public Joueur getProprietaire() {
		return proprietaire;
	}

	/**
	 * Donne la règle appliquée.
	 * @return la règle
	 */
	public RegleRevendication getRegle() {
		return regle;
	}

	/**
	 * Change la règle.
	 * @param regle la nouvelle règle
	 */
	public void setRegle(RegleRevendication regle) {
		this.regle = regle;
	}
	/**
	 * Indique si un mode de combat est appliqué.
	 * @return true si oui
	 */
	public boolean aUnMode() {
	    return this.mode != null;
	}
	
	/**
	 * Applique un mode de combat.
	 * @param mode le mode
	 * @throws IllegalStateException si le mode est impossible
	 */
	public void appliquerMode(ModeCombat mode) {
	    if (this.estRevendiquee() || this.aUnMode()) {
	        throw new IllegalStateException("Mode impossible sur cette borne.");
	    }
	    this.mode = mode;
	    this.regle = mode.creerRegle();
	    if (mode.getTailleFormation() == 4) {
	        this.passerEnCombatDeBoue();
	    }
	
	}
	
	/**
	 * Donne le mode appliqué.
	 * @return le mode ou null
	 */
	public ModeCombat getMode() {
		return this.mode;
	}
}
