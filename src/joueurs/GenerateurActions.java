package joueurs;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import cartes.Banshee;
import cartes.Carte;
import cartes.CarteClan;
import cartes.CarteTactique;
import cartes.ChasseurDeTete;
import cartes.Combattante;
import cartes.ModeCombat;
import cartes.Stratege;
import cartes.Traitre;
import cartes.TroupeElite;
import partie.Partie;
import plateau.Borne;

/** Construit les actions légales de pose et les actions tactiques connues du jeu. */
final class GenerateurActions {

    /** Score attribué à une pose par la stratégie appelante. */
    interface ScorerPose {
        /**
         * Note la pose d'une carte sur une borne.
         * @param carte la carte
         * @param borne la borne
         * @return la note
         */
        int scorer(Carte carte, Borne borne);
    }

    /** Action différée : la cible d'une ruse n'est fixée qu'au moment du choix final. */
    static final class Candidat {
        /**
         * Note du coup.
         */
        private final int score;
        /**
         * Fournit l'action quand le coup est choisi.
         */
        private final Supplier<Action> constructeur;

        /**
         * Coup légal envisagé par un joueur virtuel.
         * @param score note du coup
         * @param constructeur fabrique de l'action
         */
        Candidat(int score, Supplier<Action> constructeur) {
            this.score = score;
            this.constructeur = constructeur;
        }

        /**
         * Donne la note du coup.
         * @return la note
         */
        int getScore() {
            return score;
        }

        /**
         * Construit l'action et prépare sa cible.
         * @return l'action
         */
        Action construire() {
            return constructeur.get();
        }
    }

    /**
     * Constructeur privé : classe utilitaire non instanciable.
     */
    private GenerateurActions() {
    }

    /**
     * Liste les coups légaux du joueur avec leur note.
     * @param joueur le joueur
     * @param partie la partie
     * @param scorerPose fonction de notation d'une pose
     * @return les coups candidats
     */
    static List<Candidat> generer(Joueur joueur, Partie partie, ScorerPose scorerPose) {
        List<Candidat> candidats = new ArrayList<>();
        List<Borne> bornes = partie.getPlateau().getBornes();
        Joueur adversaire = partie.getAdversaire(joueur);

        // Les cartes Clan et les troupes d'élite se posent avec PoserCarte.
        for (Carte carte : joueur.getMain()) {
            if (!(carte instanceof Combattante)) {
                continue;
            }
            for (Borne borne : bornes) {
                Action action = new PoserCarte(carte, borne.getPosition());
                if (action.estValide(partie, joueur)) {
                    final Carte carteFinale = carte;
                    final Borne borneFinale = borne;
                    candidats.add(new Candidat(scorerPose.scorer(carte, borne),
                            () -> new PoserCarte(carteFinale, borneFinale.getPosition())));
                }
            }
        }

        for (Carte carte : joueur.getMain()) {
            if (!(carte instanceof CarteTactique) || carte instanceof TroupeElite) {
                continue;
            }

            if (carte instanceof ModeCombat) {
                ModeCombat mode = (ModeCombat) carte;
                for (Borne borne : bornes) {
                    mode.cibler(borne);
                    Action action = new JouerTactique(mode);
                    if (action.estValide(partie, joueur)) {
                        final Borne cible = borne;
                        int score = 8 + 3 * borne.formationDe(joueur).getNombreCartes()
                                + 2 * borne.formationDe(adversaire).getNombreCartes();
                        candidats.add(new Candidat(score, () -> {
                            mode.cibler(cible);
                            return new JouerTactique(mode);
                        }));
                    }
                }
            } else if (carte instanceof Banshee) {
                Banshee banshee = (Banshee) carte;
                for (Borne source : bornes) {
                    for (Combattante cible : source.formationDe(adversaire).getCartes()) {
                        banshee.cibler(source, cible);
                        Action action = new JouerTactique(banshee);
                        if (action.estValide(partie, joueur)) {
                            final Borne sourceFinale = source;
                            final Combattante carteFinale = cible;
                            int valeur = valeur(cible);
                            int score = 8 + 2 * valeur
                                    + 2 * source.formationDe(adversaire).getNombreCartes();
                            candidats.add(new Candidat(score, () -> {
                                banshee.cibler(sourceFinale, carteFinale);
                                return new JouerTactique(banshee);
                            }));
                        }
                    }
                }
            } else if (carte instanceof Stratege) {
                Stratege stratege = (Stratege) carte;
                for (Borne source : bornes) {
                    for (Combattante cible : new ArrayList<>(source.formationDe(joueur).getCartes())) {
                        for (Borne destination : bornes) {
                            if (destination == source) {
                                continue;
                            }
                            stratege.cibler(source, cible, destination);
                            Action action = new JouerTactique(stratege);
                            if (action.estValide(partie, joueur)) {
                                final Borne sourceFinale = source;
                                final Borne destinationFinale = destination;
                                final Combattante carteFinale = cible;
                                int delta = 0;
                                if (cible instanceof Carte) {
                                    delta = scorerPose.scorer((Carte) cible, destination)
                                            - scorerPose.scorer((Carte) cible, source);
                                }
                                candidats.add(new Candidat(6 + delta, () -> {
                                    stratege.cibler(sourceFinale, carteFinale, destinationFinale);
                                    return new JouerTactique(stratege);
                                }));
                            }
                        }
                    }
                }
            } else if (carte instanceof Traitre) {
                Traitre traitre = (Traitre) carte;
                for (Borne source : bornes) {
                    for (Combattante cible : source.formationDe(adversaire).getCartes()) {
                        if (!(cible instanceof CarteClan)) {
                            continue;
                        }
                        for (Borne destination : bornes) {
                            traitre.cibler(source, cible, destination);
                            Action action = new JouerTactique(traitre);
                            if (action.estValide(partie, joueur)) {
                                final Borne sourceFinale = source;
                                final Borne destinationFinale = destination;
                                final Combattante carteFinale = cible;
                                int delta = cible instanceof Carte
                                        ? scorerPose.scorer((Carte) cible, destination) : 0;
                                candidats.add(new Candidat(10 + valeur(cible) + delta, () -> {
                                    traitre.cibler(sourceFinale, carteFinale, destinationFinale);
                                    return new JouerTactique(traitre);
                                }));
                            }
                        }
                    }
                }
            } else if (carte instanceof ChasseurDeTete) {
                ChasseurDeTete chasseur = (ChasseurDeTete) carte;
                Action action = new JouerTactique(chasseur);
                if (action.estValide(partie, joueur)) {
                    candidats.add(new Candidat(18, () -> new JouerTactique(chasseur)));
                }
            }
        }
        return candidats;
    }

    /**
     * Valeur d'une carte ; maximale pour une troupe d'élite non fixée.
     * @param carte la carte
     * @return la valeur
     */
    private static int valeur(Combattante carte) {
        if (carte instanceof TroupeElite && !((TroupeElite) carte).estFixee()) {
            int maximum = 0;
            for (int v : ((TroupeElite) carte).valeursPossibles()) {
                maximum = Math.max(maximum, v);
            }
            return maximum;
        }
        return carte.getValeur();
    }
}
