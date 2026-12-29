package vue;

import controleur.Controleur;
import controleur.Demande;
import controleur.Vue;

public class VueConsole implements Vue {

	@Override
	public void afficher(Demande demande) {
		if (demande.plateau() != null) {
			Affichage.plateau(demande.plateau());
		}
		if (!demande.plusieurs()) {
			demande.choix().forEach((reponse, texte) -> System.out.println(reponse + " : " + texte));
		}
		System.out.println(demande.question());

	}

	@Override
	public void message(String texte) {
		System.out.println(texte);

	}
	
	public void ecouterClavier() {
		Thread lecteur = new Thread(() -> {
			while (Terminal.SAISIE.hasNextLine()) {
				Controleur.getInstance().repondre(Terminal.SAISIE.nextLine());
			}
		});
		lecteur.setDaemon(true);
	    lecteur.start();
	}

}
