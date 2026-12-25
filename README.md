Schotten Totten — Jeu de cartes en Java
Projet Java implémentant une version jouable de Schotten Totten avec une interface en ligne de commande. Deux joueurs s'affrontent pour contrôler les bornes du plateau en construisant les meilleures formations de cartes.
Sommaire
- Fonctionnalités
- Règles et déroulement
- Joueurs virtuels
- Cartes tactiques et extension Guerriers
- Architecture du projet
- Prérequis
- Lancer le projet avec Eclipse
- Compiler et lancer depuis un terminal
- Sauvegarde et reprise
- Ajouter une extension
- Git et fichiers à ne pas versionner
Fonctionnalités
- Partie à deux joueurs, avec possibilité de choisir pour chacun un joueur humain ou un joueur virtuel.
- Interface en ligne de commande interactive.
- Variante standard et variante tactique.
- Neuf bornes à conquérir et gestion des formations de cartes.
- Revendication des bornes, y compris la revendication avec preuve lorsque les règles le permettent.
- Trois stratégies de joueurs virtuels : aléatoire, offensive et défensive.
- Cartes Clan, cartes Tactique, effets des ruses et modes de combat présents dans le jeu.
- Extension personnalisée Guerriers, qui ajoute deux cartes Mercenaire.
- Sauvegarde d'une partie en cours et possibilité de la reprendre au lancement suivant.
Règles et déroulement
Le plateau comporte neuf bornes. Chaque joueur pose des cartes de son côté afin de former des groupes de trois cartes et de revendiquer les bornes.

Une manche se termine lorsqu'un joueur remplit l'une des conditions de victoire du plateau :
- contrôler au moins cinq bornes ;
- ou contrôler trois bornes consécutives.
Le nombre de manches est choisi au démarrage (entre 1 et 9). Une manche gagnée rapporte cinq points au vainqueur ; le perdant marque également un nombre de points correspondant aux bornes qu'il contrôle. Si une manche se termine sans vainqueur, chaque joueur marque les points correspondant à ses bornes. En cas d'égalité à la fin du nombre de manches prévu, des manches supplémentaires départagent les joueurs.

Au début d'une partie, le programme demande successivement :
1. si le premier joueur est humain ou virtuel ;
2. si le second joueur est humain ou virtuel ;
3. si la variante tactique est activée ;
4. si l'extension Guerriers est ajoutée ;
5. le nombre de manches à jouer.
Lorsqu'un joueur est virtuel, il faut choisir l'une des stratégies proposées : aléatoire, offensive ou défensive.
Joueurs virtuels
Les trois stratégies disponibles sont :
Stratégie	Principe
Aléatoire	Choisit au hasard parmi les actions légales générées.
Offensive	Favorise les poses sur les bornes où le joueur a déjà commencé sa formation, en tenant également compte de la valeur de la carte.
Défensive	Favorise les poses sur les bornes où l'adversaire a déjà commencé sa formation, en tenant également compte de la valeur de la carte.
Les stratégies offensive et défensive reposent sur une évaluation par score. Il s'agit d'heuristiques de décision : elles donnent une orientation au bot, sans garantir le meilleur coup possible dans toutes les situations.
Cartes tactiques et extension Guerriers
La variante tactique ajoute une pioche de cartes Tactique et modifie la taille de la main initiale. Elle comprend notamment :
- les troupes d'élite : Joker, Espion et Porte-Bouclier ;
- les ruses : Banshee, Stratège, Traître et Chasseur de Tête ;
- les modes de combat : Colin-Maillard et Combat de Boue.
L'extension Guerriers ajoute deux cartes Mercenaire. Mercenaire est une troupe d'élite dont la valeur peut être choisie parmi 4, 5 ou 6 lors de la revendication.

Les cartes Tactique, dont Mercenaire, nécessitent l'activation de la variante tactique. Si Guerriers est sélectionnée alors que la variante tactique est désactivée, le menu propose d'activer cette variante ; si le joueur refuse, l'extension n'est pas ajoutée à la partie.
À propos des extensions personnalisées : Extension définit le contrat d'une extension et ExtensionPerso permet de regrouper des cartes. Les cartes ajoutées à la pioche sont réparties selon leur type (CarteClan ou CarteTactique). Une nouvelle carte qui réutilise une famille déjà gérée (par exemple TroupeElite ou ModeCombat) peut réutiliser le comportement correspondant. En revanche, une nouvelle ruse avec un effet inédit doit aussi être prise en charge dans la génération des actions des bots et dans la stratégie humaine, afin que ses cibles et son effet puissent être sélectionnés correctement.

Architecture du projet
Les sources Java se trouvent dans le dossier src/.
Package	Rôle principal
cartes	Modèle des cartes Clan et Tactique, familles de cartes, fabrique et extensions.
joueurs	Joueurs humains et virtuels, stratégies, actions et génération des actions possibles.
partie	État de la partie, manches, tours, pioches, défausse et notification des événements.
plateau	Plateau, bornes, formations, combinaisons et règles de revendication.
vue	Interface en ligne de commande et affichage du plateau.
Sauvegarder	Sérialisation et désérialisation d'une partie.
Quelques principes de conception utilisés dans le projet :
- Strategy : StrategieJeu permet de changer le comportement d'un joueur sans modifier la classe Joueur.
- Observer : ObservateurPartie permet de recevoir les événements émis par une partie.
- Singleton : Partie.getInstance() fournit l'instance courante de la partie.
Prérequis
- JDK 9 ou supérieur (le code utilise notamment List.of, introduit en Java 9).
- Eclipse avec le support Java (recommandé pour ouvrir le projet fourni).
- Aucune bibliothèque externe n'est nécessaire pour compiler les sources du projet.
Lancer le projet avec Eclipse
Le projet contient les fichiers de configuration Eclipse .project et .classpath.
1. Extraire le dossier du projet depuis l'archive.
2. Ouvrir Eclipse et choisir le workspace souhaité.
3. Aller dans File → Import… → General → Existing Projects into Workspace.
4. Sélectionner comme répertoire racine le dossier qui contient .project et .classpath.
5. Cliquer sur Finish.
6. Dans l'explorateur de projets, ouvrir src/vue/Terminal.java.
7. Faire clic droit sur Terminal.java, puis Run As → Java Application.
La classe principale à lancer est :
vue.Terminal
Compiler et lancer depuis un terminal
Les commandes suivantes doivent être exécutées depuis la racine du projet, c'est-à-dire le dossier qui contient src/.
Linux / macOS / Git Bash
mkdir -p bin
javac -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp bin vue.Terminal
Windows PowerShell
New-Item -ItemType Directory -Force bin | Out-Null
$sources = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d bin $sources
java -cp bin vue.Terminal
Après la compilation, le programme démarre sur le menu de configuration de la partie.
Sauvegarde et reprise
Pendant un tour humain, saisir -1 à l'invite du numéro de carte permet d'enregistrer la partie dans le fichier sauvegarde.ser. Le programme demande ensuite si le joueur souhaite continuer immédiatement.

Au prochain lancement, si sauvegarde.ser est présent dans le répertoire de travail, le menu propose de reprendre la partie sauvegardée.

Ce fichier contient l'état d'une partie et dépend de l'environnement local : il ne doit généralement pas être envoyé sur GitHub.
Ajouter une extension
Une extension doit implémenter Extension ou s'appuyer sur ExtensionPerso.

Exemple de principe :
public class MonExtension extends ExtensionPerso {

    private static final long serialVersionUID = 1L;

    public MonExtension() {
        super("Mon extension");
        // Ajouter ici les instances des cartes de l'extension.
        // this.ajouterCarte(new MaCarte());
    }
}
Il faut ensuite ajouter cette extension à la liste passée à Partie.configurer(...) dans le menu de création de partie (vue.Terminal). Si une carte est une carte Tactique, la variante tactique doit être active pour qu'elle soit intégrée à la pioche Tactique.

Pour une nouvelle ruse ou une nouvelle mécanique, vérifier également la prise en charge dans GenerateurActions et StrategieHumaine.
Git et fichiers à ne pas versionner
Le dépôt doit contenir les sources et les fichiers de configuration nécessaires au projet, mais pas les fichiers générés ni les sauvegardes personnelles.

Un fichier .gitignore adapté peut contenir :
/bin/
*.class
/sauvegarde.ser
Conserver notamment src/, .project, .classpath et README.md dans le dépôt.
Projet réalisé en Java. Les règles et fonctionnalités décrites correspondent à l'implémentation présente dans les sources du dépôt.
