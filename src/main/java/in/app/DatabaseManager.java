package in.app;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private String jdbcUrl;
    private String user;
    private String password;
    private Connection connection;

    public DatabaseManager(String jdbcUrl, String user, String password) throws SQLException{
        this.jdbcUrl = jdbcUrl;
        this.user = user;
        this.password = password;
        
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");

            System.out.println("\nConnecting to MySQL");
            System.out.println("URL     : " + jdbcUrl);
            System.out.println("Username: " + user);

            connection = DriverManager.getConnection(jdbcUrl, user, password);
            System.out.println("Connected to MySQL successfully!");
        }catch(ClassNotFoundException e){
            System.err.println("MySQL Driver not found.");
        }catch(SQLException e){
            System.err.println("Failed to connect to MySQL");
            System.err.println("Cause: " + e.getMessage());
        }
    }

    //create database
    public void createDatabase() throws SQLException{
        System.out.print("\nDo you want to create a new Database? (yes/no): ");
        String choice = Utils.sc.nextLine().trim().toLowerCase();
        if(choice.equalsIgnoreCase("yes")){
            String dbName;
            do{
                System.out.print("Enter database name: ");
                dbName = Utils.sc.nextLine().trim().toLowerCase();
                if(!Utils.isValidIdentifier(dbName)){
                    System.out.println("Invalid database name! Must start with a letter/underscore, no special chars, not reserved.");
                }
            }while(!Utils.isValidIdentifier(dbName));

            String sql = "CREATE DATABASE IF NOT EXISTS " + dbName;
            try(Statement stmt = connection.createStatement()){
                stmt.executeUpdate(sql);
                System.out.println("Database " + dbName + " created successfully.");
            }
        }
    }

    //get the database
    public List<String> getDatabases() throws SQLException{
        List<String> dbs = new ArrayList<>();
        String sql = "SHOW DATABASES";
        try(Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql)
        ){
            while (rs.next()) {
                dbs.add(rs.getString(1));
            }
        }
        return dbs; 
    }

    public Connection getConnectionToDB(String dbName) throws SQLException{
        return DriverManager.getConnection(jdbcUrl + dbName, user, password);
    }

    public void close() throws SQLException{
        if(connection != null && !connection.isClosed()){
            connection.close();
            System.out.println("Connection closed.");
        }
    }
}
