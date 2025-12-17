package cat.almata.jmartinez.dao;

import java.sql.*;
import java.util.*;

import cat.almata.jmartinez.connexio.ConnexioBD;
import cat.almata.jmartinez.dades.Pais;

public class PaisDAO {
	public List<Pais> llistar() throws Exception {
		List<Pais> llista = new ArrayList<>();
		Connection connexio = ConnexioBD.obtenirConnexio();
		PreparedStatement preparedStatement = connexio.prepareStatement("SELECT Code, Name FROM country ORDER BY Name");
		ResultSet resultat = preparedStatement.executeQuery();
		while (resultat.next())
			llista.add(new Pais(resultat.getString(1), resultat.getString(2)));
		connexio.close();
		return llista;
	}

	public List<String> obtenirDistrictes(String codi) throws Exception {
		List<String> llistaDistrictes = new ArrayList<>();
		Connection connexio = ConnexioBD.obtenirConnexio();
		PreparedStatement preparedStatement = connexio
				.prepareStatement("SELECT DISTINCT District FROM city WHERE CountryCode=? ORDER BY District");
		preparedStatement.setString(1, codi);
		ResultSet resultat = preparedStatement.executeQuery();
		while (resultat.next())
			llistaDistrictes.add(resultat.getString(1));
		connexio.close();
		return llistaDistrictes;
	}
}