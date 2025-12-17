package cat.almata.jmartinez.dades;
public class Ciutat {
	private int id;
	private String nom;
	private String districte;
	private int poblacio;
	private String codiPais;

	public Ciutat(int id, String nom, String districte, int poblacio, String codiPais) {
		this.id = id;
		this.nom = nom;
		this.districte = districte;
		this.poblacio = poblacio;
		this.codiPais = codiPais;
	}

	public int getId() {
		return id;
	}

	public String getNom() {
		return nom;
	}

	public String getDistricte() {
		return districte;
	}

	public int getPoblacio() {
		return poblacio;
	}

	public String getCodiPais() {
		return codiPais;
	}
}