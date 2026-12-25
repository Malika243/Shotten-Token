package cartes;

/**
 * Extension « Guerriers » : deux Mercenaires ajoutés à la pioche Tactique.
 */
public class ExtensionGuerriers extends ExtensionPerso {

	private static final long serialVersionUID = 1L;

	public ExtensionGuerriers() {
		super("Guerriers");
		this.ajouterCarte(new Mercenaire());
		this.ajouterCarte(new Mercenaire());
	}
}
