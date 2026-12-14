package application;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;

public class Database 
{
	private static final String DB_URL = "jdbc:mysql://localhost:3306/lotto_db";
	private static final String DB_USER = "root";
	private static final String DB_PASSWORD = System.getenv("");
	
	public static Connection getDBConnection() throws SQLException 
	{
	    return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
	}
	
	public static boolean saveResult(int min, int max, int quantity, String result) throws SQLException 
	{
	    String sql = "INSERT INTO lotto_results "
	            + "(minimum_number, maximum_number, quantity, generated_numbers) "
	            + "VALUES (?, ?, ?, ?)";

	    try (Connection connection = getDBConnection();
	         PreparedStatement statement = connection.prepareStatement(sql)) 
	    {
	        statement.setInt(1, min);
	        statement.setInt(2, max);
	        statement.setInt(3, quantity);
	        statement.setString(4, result);

	        int count = statement.executeUpdate();

	        return count == 1;
	    }
	}
}
