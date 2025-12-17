package cat.almata.jmartinez.connexio;
import java.sql.*;

public class ConnexioBD {
	public static Connection obtenirConnexio() throws Exception {
		return DriverManager.getConnection("jdbc:mysql://localhost:3306/world", "root", "");
	}
}
