package Sauvegarder;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import partie.Partie;

public class GestionSauvegarde {
	public static void sauvegarder(Partie p, String fichier) throws IOException {
		try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fichier))) {
			out.writeObject(p);
		}
	}

	public static Partie charger(String fichier) throws IOException, ClassNotFoundException {
		try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(fichier))) {
			Partie p = (Partie) in.readObject();
			Partie.remplacerInstance(p);
			return p;
		}
	}
}