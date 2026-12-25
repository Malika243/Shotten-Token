package plateau;


import java.io.Serializable;
import java.util.List;

import cartes.*;
import joueurs.Joueur;

public class Borne implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private int position; 
	private Joueur proprietaire=null;
	private RegleRevendication regle;
	private Joueur joueur1;
	private Joueur joueur2;
	private Formation formation1;
	private Formation formation2;
	private ModeCombat mode;
	
	public Borne(int position, RegleRevendication regle, Joueur joueur1, Joueur joueur2) {
		
		this.position = position;
		this.regle = regle;
		this.joueur1 = joueur1;
		this.joueur2 = joueur2;
		this.formation1 = new Formation();
		this.formation2 = new Formation();
		this.mode=null;
	}
	
	private Joueur adversaire(Joueur joueur) {
	    if (joueur == this.joueur1) {
	        return this.joueur2;
	    }
	    if (joueur == this.joueur2) {
	        return this.joueur1;
	    }
	    throw new IllegalStateException("Ce joueur n'est pas sur cette borne.");
	}

	public boolean peutPoser(Joueur joueur) {
	    return !this.estRevendiquee() && !this.formationDe(joueur).estComplete();
	}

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

	public void retirer(Combattante carte, Joueur joueur) {
	    if (this.estRevendiquee()) {
	        throw new IllegalStateException("Borne déjà revendiquée.");
	    }
	    this.formationDe(joueur).retirer(carte);
	    this.corrigerOrdres();
	}
	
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
	
	private boolean battu(Formation essai, Combinaison maCombinaison) {
		return this.regle.evaluer(essai).compareTo(maCombinaison) > 0;
	}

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
	
	private boolean contientJoker(Formation formation) {
		for (Combattante carte : formation.getCartes()) {
			if (carte instanceof Joker) return true;
		}
		return false;
	}

	public void passerEnCombatDeBoue() {
		if (this.estRevendiquee()) {
			throw new IllegalStateException("Borne déjà revendiquée.");
		}
		this.formation1.setTailleMax(4);
		this.formation2.setTailleMax(4);
		this.corrigerOrdres();
	}
	
	

	
	public int getPosition() {
		return position;
	}

	public Joueur getJoueur1() {
		return joueur1;
	}
	
	public Joueur getJoueur2() {
		return joueur2;
	}

	public Formation getFormation1() {
		return formation1;
	}

	public Formation getFormation2() {
		return formation2;
	}
	
	public boolean estRevendiquee() {
		if (proprietaire != null) {
			return true;
		}
		else {
			return false;
		}
	}
	

	public Joueur getProprietaire() {
		return proprietaire;
	}

	public RegleRevendication getRegle() {
		return regle;
	}

	public void setRegle(RegleRevendication regle) {
		this.regle = regle;
	}
	public boolean aUnMode() {
	    return this.mode != null;
	}
	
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
	
	public ModeCombat getMode() {
		return this.mode;
	}
}
