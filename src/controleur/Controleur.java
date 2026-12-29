package controleur;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class Controleur {
	
	private static Controleur instance ;
	private final BlockingQueue<String> reponses = new LinkedBlockingQueue<>();// final permet de ne pas la changer par une autre pas de ne pas la modifier 
	private final List<Vue> vues = new ArrayList<>();
	
	private Controleur() {
		
	}
	
	public static Controleur getInstance() {
		if (instance == null) {
			instance = new Controleur();
		}
		return instance;
	}
	
	public void ajouterVue(Vue vue) {
		vues.add(vue);
	}
	
	public void repondre (String reponse) {
		reponses.add(reponse);
	}
	
	public void message(String texte) {
		for (Vue vue : vues) {
			vue.message(texte);
		}
	}
	
	public String demander (Demande demande) {
		if (vues.isEmpty()) {
	        throw new IllegalStateException("Aucune vue : appelez ajouterVue avant de jouer");
	    }
		reponses.clear();
		
		for (Vue vue : vues) {
			vue.afficher(demande);
		}
		try {
			return reponses.take().trim();// take() attend
		} catch(InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Partie interrompue", e);
		}
	}
	

}
