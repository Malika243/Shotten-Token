package Sauvegarder;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import partie.Partie;

/**
 * Sauvegarde et chargement d'une partie par sérialisation Java.
 */
public class GestionSauvegarde {
	/**
	 * Enregistre la partie dans un fichier.
	 * @param p la partie à sauvegarder
	 * @param fichier chemin du fichier
	 * @throws IOException si l'écriture échoue
	 */
	public static void sauvegarder(Partie p, String fichier) throws IOException {
		try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fichier))) {
			out.writeObject(p);
		}
	}

	/**
	 * Recharge une partie enregistrée.
	 * @param fichier chemin du fichier
	 * @return la partie relue
	 * @throws IOException si la lecture échoue
	 * @throws ClassNotFoundException si une classe est introuvable
	 */
	public static Partie charger(String fichier) throws IOException, ClassNotFoundException {
		try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(fichier))) {
			Partie p = (Partie) in.readObject();
			Partie.remplacerInstance(p);
			return p;
		}
	}
}