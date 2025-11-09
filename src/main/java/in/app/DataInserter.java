package in.app;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DataInserter {
    private DatabaseManager dbManager;

    public DataInserter(DatabaseManager dbManager){
        this.dbManager = dbManager;
    }

    public void insertData() throws SQLException{
        System.out.print("\nDo you want to insert the data into a table? (y/n): ");
        String choice = Utils.sc.nextLine().trim();

        if(!choice.equals("y")) return;

        //List available databases
        List<String> databases = dbManager.getDatabases();
        if(databases.isEmpty()) {
            System.out.println("No databases found. Create one first! ");
            return ;
        }

        System.out.println("Available Databases: ");
        databases.forEach( db -> 
            System.out.println("- " + db)
        );

        System.out.print("Enter the database name: ");
        String dbName = Utils.sc.nextLine().trim();

        if(!databases.contains(dbName)){
            System.out.println("Database not found!");
            return ;
        }

        // connect to the selected database
        try(Connection conn = dbManager.getConnectionToDB(dbName)){
            List<String> tables = getTables(conn);
            if(tables.isEmpty()){
                System.out.println("No tables found in " + dbName);
                return ;
            }

            System.out.println("\nAvailable Tables: ");
            tables.forEach( tb -> 
                System.out.print("- " + tb)
            );

            System.out.print("\nEnter table name: ");
            String tableName = Utils.sc.nextLine().trim();

            if(!tables.contains(tableName)) {
                System.out.println("Table not found!");
                return;
            }

            // fetch table structure
            List<String> columns = getColumnNames(conn, tableName);
            if(columns.isEmpty()){
                System.out.println("No column found in table " + tableName);
                return;
            }

            System.out.println("\nEnter values for each field: ");
            List<String> values = new ArrayList<>();

            for(String col : columns){
                System.out.print(col + ": ");
                String val = Utils.sc.nextLine().trim();
                values.add(val);
            }

            // build the insert query
            String placeholders = String.join(", ", Collections.nCopies(columns.size(), "?"));
            String sql = "INSERT INTO " + tableName + " (" + String.join(", ", columns) + ") VALUES (" + placeholders + ")";

            try(PreparedStatement pstmt = conn.prepareStatement(sql)){
                for(int i=0; i<values.size(); i++){
                    pstmt.setString(i+1, values.get(i));
                }
                int rows = pstmt.executeUpdate();
                System.out.println(rows + " row inserted successfully into " + tableName);
            }
        }
    }

    private List<String> getTables(Connection conn) throws SQLException {
        List<String> tables = new ArrayList<>();
        String sql = "SHOW TABLES";
        try(Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)
        ){
            while(rs.next()){
                tables.add(rs.getString(1));
            }
        }
        return tables;
    }

    private List<String> getColumnNames(Connection conn, String table) throws SQLException {
        List<String> cols = new ArrayList<>();
        String sql = "DESCRIBE " + table;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                cols.add(rs.getString("Field"));
            }
        }
        return cols;
    }
}
