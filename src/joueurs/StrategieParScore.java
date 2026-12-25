package joueurs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import cartes.Carte;
import cartes.Combattante;
import cartes.TroupeElite;
import partie.Partie;
import plateau.Borne;
import plateau.Plateau;

/** Stratégie qui choisit l'action légale ayant le meilleur score. */
public abstract class StrategieParScore implements StrategieJeu {

    private static final long serialVersionUID = 1L;
    /**
     * Départage au hasard les coups de même note.
     */
    private final Random random = new Random();

    /** Calcule l'intérêt de poser une carte sur une borne. */
    public abstract int scorer(Carte carte, Borne borne, Joueur joueur);

    /**
     * Valeur d'une carte ; 0 pour une carte non combattante.
     * @param carte la carte
     * @return la valeur
     */
    int valeurDe(Carte carte) {
        if (carte instanceof TroupeElite && !((TroupeElite) carte).estFixee()) {
            int maximum = 0;
            for (int valeur : ((TroupeElite) carte).valeursPossibles()) {
                maximum = Math.max(maximum, valeur);
            }
            return maximum;
        }
        if (carte instanceof Combattante) {
            return ((Combattante) carte).getValeur();
        }
        return 0;
    }

    /**
     * Compte les cartes du joueur sur une borne.
     * @param borne la borne
     * @param joueur le joueur
     * @return le nombre
     */
    int nbCartes(Borne borne, Joueur joueur) {
        return borne.formationDe(joueur).getNombreCartes();
    }

    /**
     * Compte les cartes de l'adversaire sur une borne.
     * @param borne la borne
     * @param joueur le joueur
     * @return le nombre
     */
    int nbCartesAdverses(Borne borne, Joueur joueur) {
        return borne.formationDe(borne.getJoueur1() == joueur
                ? borne.getJoueur2() : borne.getJoueur1()).getNombreCartes();
    }

    @Override
    public Action choisirAction(Joueur joueur, Partie partie) {
        List<GenerateurActions.Candidat> candidats = GenerateurActions.generer(
                joueur, partie, (carte, borne) -> scorer(carte, borne, joueur));
        if (candidats.isEmpty()) {
            return new Passer();
        }

        int meilleurScore = Integer.MIN_VALUE;
        List<GenerateurActions.Candidat> meilleurs = new ArrayList<>();
        for (GenerateurActions.Candidat candidat : candidats) {
            if (candidat.getScore() > meilleurScore) {
                meilleurScore = candidat.getScore();
                meilleurs.clear();
            }
            if (candidat.getScore() == meilleurScore) {
                meilleurs.add(candidat);
            }
        }

        Action choisie = meilleurs.get(random.nextInt(meilleurs.size())).construire();
        return choisie.estValide(partie, joueur) ? choisie : new Passer();
    }

    @Override
    public List<Carte> cartesARemettre(Joueur joueur, int nombre) {
        List<Carte> copie = new ArrayList<>(joueur.getMain());
        copie.sort(Comparator.comparingInt(this::valeurDe));
        int n = Math.min(nombre, copie.size());
        return new ArrayList<>(copie.subList(0, n));
    }

    @Override
    public List<Integer> choisirRevendications(Joueur joueur, Plateau plateau) {
        List<Integer> positions = new ArrayList<>();
        for (Borne borne : plateau.getBornes()) {
            if (!borne.estRevendiquee()) {
                positions.add(borne.getPosition());
            }
        }
        return positions;
    }
}
