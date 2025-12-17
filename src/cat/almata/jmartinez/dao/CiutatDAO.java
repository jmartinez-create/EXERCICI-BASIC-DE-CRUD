package cat.almata.jmartinez.dao;

import java.sql.*;
import java.util.*;

import cat.almata.jmartinez.connexio.ConnexioBD;
import cat.almata.jmartinez.dades.Ciutat;

public class CiutatDAO {
	public List<Ciutat> llistar() throws Exception {
		List<Ciutat> llistaCiutats = new ArrayList<>();
		Connection connexio = ConnexioBD.obtenirConnexio();
		PreparedStatement preparedStatement = connexio.prepareStatement("SELECT * FROM city");
		ResultSet resultats = preparedStatement.executeQuery();
		while (resultats.next()) {
			llistaCiutats.add(new Ciutat(resultats.getInt(1), resultats.getString(2), resultats.getString(4),
					resultats.getInt(5), resultats.getString(3)));
		}
		connexio.close();
		return llistaCiutats;
	}

	public List<Ciutat> buscar(String text) throws Exception {
		List<Ciutat> llistaCiutats = new ArrayList<>();
		Connection connexio = ConnexioBD.obtenirConnexio();
		PreparedStatement preparedStatement = connexio.prepareStatement("SELECT * FROM city WHERE Name LIKE ?");
		preparedStatement.setString(1, "%" + text + "%");
		ResultSet resultats = preparedStatement.executeQuery();
		while (resultats.next()) {
			llistaCiutats.add(new Ciutat(resultats.getInt(1), resultats.getString(2), resultats.getString(4),
					resultats.getInt(5), resultats.getString(3)));
		}
		connexio.close();
		return llistaCiutats;
	}

	public void crear(Ciutat ciutat) throws Exception {
		Connection connexio = ConnexioBD.obtenirConnexio();
		PreparedStatement consulta = connexio
				.prepareStatement("SELECT COUNT(*) FROM city WHERE Name=? AND CountryCode=?");
		consulta.setString(1, ciutat.getNom());
		consulta.setString(2, ciutat.getCodiPais());
		ResultSet resultats = consulta.executeQuery();
		resultats.next();
		if (resultats.getInt(1) > 0)
			throw new Exception("Ja existeix una ciutat amb aquest nom en aquest país");

		if (ciutat.getPoblacio() < 10000 || ciutat.getPoblacio() > 5000000000L)
			throw new Exception("Població fora dels límits");

		PreparedStatement preparedStatement = connexio
				.prepareStatement("INSERT INTO city(Name, CountryCode, District, Population) VALUES(?,?,?,?)");
		preparedStatement.setString(1, ciutat.getNom());
		preparedStatement.setString(2, ciutat.getCodiPais());
		preparedStatement.setString(3, ciutat.getDistricte());
		preparedStatement.setInt(4, ciutat.getPoblacio());
		preparedStatement.executeUpdate();
		connexio.close();
	}

	public void eliminar(int id) throws Exception {
		Connection connexio = ConnexioBD.obtenirConnexio();
		PreparedStatement preparedStatement = connexio.prepareStatement("DELETE FROM city WHERE ID=?");
		preparedStatement.setInt(1, id);
		preparedStatement.executeUpdate();
		connexio.close();
	}

	public void modificar(Ciutat ciutat) throws Exception {
		if (ciutat.getPoblacio() < 10000 || ciutat.getPoblacio() > 5000000000L)
			throw new Exception("Població fora dels limits");
		Connection conexio = ConnexioBD.obtenirConnexio();
		PreparedStatement preparedStatement = conexio
				.prepareStatement("UPDATE city SET Name=?, CountryCode=?, District=?, Population=? WHERE ID=?");
		preparedStatement.setString(1, ciutat.getNom());
		preparedStatement.setString(2, ciutat.getCodiPais());
		preparedStatement.setString(3, ciutat.getDistricte());
		preparedStatement.setInt(4, ciutat.getPoblacio());
		preparedStatement.setInt(5, ciutat.getId());
		preparedStatement.executeUpdate();
		conexio.close();
	}

	public Ciutat obtenirPerId(int id) throws Exception {
		String sql = "SELECT * FROM city WHERE id = ?";
		Connection conexio = ConnexioBD.obtenirConnexio();
		try (PreparedStatement preparedStatement = conexio.prepareStatement(sql)) {
			preparedStatement.setInt(1, id);
			ResultSet resultats = preparedStatement.executeQuery();
			if (resultats.next()) {
				return new Ciutat(resultats.getInt("id"), resultats.getString("Name"), resultats.getString("District"),
						resultats.getInt("Population"), resultats.getString("CountryCode"));
			}
			return null;
		}
	}
}