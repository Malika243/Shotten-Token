package vue;



import plateau.Borne;
import plateau.Plateau;
import plateau.Formation;
import cartes.Combattante;
import cartes.Espion;
import cartes.Joker;
import cartes.Mercenaire;
import cartes.PorteBouclier;



/**
 * Affichage du jeu dans le terminal.
 */
public class Affichage {
	
	
	private static final boolean COULEURS = true;
    private static final int LARGEUR = 7;
	
	/**
	 * Constructeur privé : classe utilitaire non instanciable.
	 */
	private Affichage() {
		// Classe utilitaire : pas d'instance.
	}
	
	/** Centre un texte dans une colonne. */
    private static String centrer(String texte, char remplissage) {
        int vide = Math.max(0, LARGEUR - texte.length());
        String gauche = String.valueOf(remplissage).repeat(vide / 2);
        String droite = String.valueOf(remplissage).repeat(vide - vide / 2);
        return gauche + texte + droite;
    }
    private static void nom(String nom) {
        int largeurTotale = 9 * LARGEUR + 2;
        int marge = Math.max(0, (largeurTotale - nom.length() - 4) / 2);
        System.out.println(" ".repeat(marge) + "- " + nom + " -");
    }
    
    /** Donne l'étiquette d'une carte, en couleur si possible. */
    private static String carte(Combattante c) {
        if (c instanceof Joker) return centrer("JOKER", ' ');
        if (c instanceof Espion) return centrer("7??", ' ');
        if (c instanceof PorteBouclier) return centrer("123", ' ');
        if (c instanceof Mercenaire) return centrer("456", ' ');

        String texte = " " + c.getValeur() + c.getCouleur().name().charAt(0) + " ";
        if (!COULEURS) return centrer(texte, ' ');

        String fond = switch (c.getCouleur()) {
            case BLEU -> "44;97";
            case VERT -> "42;30";
            case ROUGE -> "41;97";
            case MAUVE -> "45;97";
            case JAUNE -> "103;30";
            case ORANGE -> "48;5;208;30";
        };
        return " \u001B[" + fond + "m" + texte + "\u001B[0m  ";
    }
    
    /** Affiche la carte d'un rang donné sur chaque borne. */
    private static void cartes(Plateau plateau, boolean premierJoueur, int rang) {
        StringBuilder ligne = new StringBuilder(" ");
        boolean uneCarte = false;
        for (Borne b : plateau.getBornes()) {
            Formation f = premierJoueur ? b.getFormation1() : b.getFormation2();
            if (rang < f.getCartes().size()) {
                ligne.append(carte(f.getCartes().get(rang)));
                uneCarte = true;
            } else {
                ligne.append(centrer("", ' '));
            }
        }
        if (uneCarte) System.out.println(ligne);
    }
    
    
    /** Affiche les bornes gagnées, du côté de leur propriétaire. */
    private static void bornesPrises(Plateau plateau, boolean premierJoueur) {
        StringBuilder ligne = new StringBuilder(" ");
        boolean uneBorne = false;
        for (Borne b : plateau.getBornes()) {
            boolean aLui = b.estRevendiquee()
                    && b.getProprietaire() == (premierJoueur ? b.getJoueur1() : b.getJoueur2());
            ligne.append(centrer(aLui ? "[#" + (b.getPosition() + 1) + "]" : "", ' '));
            uneBorne |= aLui;
        }
        if (uneBorne) System.out.println(ligne);
    }
    
    /** Affiche les bornes libres et les modes de combat. */
    private static void frontiere(Plateau plateau) {
        StringBuilder ligne = new StringBuilder("~");
        StringBuilder modes = new StringBuilder(" ");
        boolean unMode = false;
        for (Borne b : plateau.getBornes()) {
            String pierre = b.estRevendiquee() ? "" : "(" + (b.getPosition() + 1) + ")";
            ligne.append(centrer(pierre, '~'));
            String mode = "";
            if (b.aUnMode()) {
                mode = b.getMode().getNom().startsWith("Colin") ? "somme" : "boue";
                unMode = true;
            }
            modes.append(centrer(mode, ' '));
        }
        System.out.println(ligne.append("~"));
        if (unMode) System.out.println(modes);
    }

	/**
	 * Affiche le plateau.
	 * @param plateau le plateau
	 */
    public static void plateau(Plateau plateau) {
        Borne premiere = plateau.getBornes().get(0);
        nom(premiere.getJoueur2().getNom());
        System.out.println();
        bornesPrises(plateau, false);
        for (int rang = 3; rang >= 0; rang--) cartes(plateau, false, rang);
        frontiere(plateau);
        for (int rang = 0; rang < 4; rang++) cartes(plateau, true, rang);
        bornesPrises(plateau, true);
        System.out.println();
        nom(premiere.getJoueur1().getNom());
    }
}