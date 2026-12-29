package controleur;

import java.util.Map;

import plateau.Plateau;

public class Demande {
	private final Plateau plateau;
	private final String question; 
	private final Map<String, String> choix;
	private final boolean plusieurs;
	
	public Demande (Plateau plateau, String question, Map<String, String> choix, boolean plusieurs) {
		this.plateau = plateau;
        this.question = question;
        this.choix = choix;
        this.plusieurs = plusieurs;
	}
	
	public Plateau plateau() { 
		return plateau; 
		}
	
    public String question() { 
    	return question; 
    	
    }
    public Map<String, String> choix() { 
    	return choix; 
    	}
    
    public boolean plusieurs() { 
    	return plusieurs; 
    	}
	

}
