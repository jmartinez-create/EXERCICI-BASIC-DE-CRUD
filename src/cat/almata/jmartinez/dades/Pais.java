package cat.almata.jmartinez.dades;
public class Pais {
	private String codi;
	private String nom;

	public Pais(String codi, String nom) {
		this.codi = codi;
		this.nom = nom;
	}

	public String getCodi() {
		return codi;
	}

	public String getNom() {
		return nom;
	}

	public String toString() {
		return nom;
	}
}