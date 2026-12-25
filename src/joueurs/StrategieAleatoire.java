package joueurs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import cartes.Carte;
import partie.Partie;
import plateau.Plateau;
import plateau.Borne;

/** Stratégie qui choisit au hasard parmi toutes les actions légales connues. */
public class StrategieAleatoire implements StrategieJeu {

    private static final long serialVersionUID = 1L;
    /**
     * Générateur utilisé pour les choix au hasard.
     */
    private final Random random = new Random();

    @Override
    public Action choisirAction(Joueur joueur, Partie partie) {
        List<GenerateurActions.Candidat> candidats = GenerateurActions.generer(joueur, partie,
                (carte, borne) -> 0);
        if (candidats.isEmpty()) {
            return new Passer();
        }
        Action choisie = candidats.get(random.nextInt(candidats.size())).construire();
        return choisie.estValide(partie, joueur) ? choisie : new Passer();
    }

    @Override
    public List<Carte> cartesARemettre(Joueur joueur, int nombre) {
        List<Carte> copie = new ArrayList<>(joueur.getMain());
        Collections.shuffle(copie, random);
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
