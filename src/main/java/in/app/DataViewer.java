package in.app;

import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DataViewer {
    private DatabaseManager dbManager;

    public DataViewer(DatabaseManager dbManager){
        this.dbManager = dbManager;
    }

    public void viewTable() throws SQLException, IOException{
        System.out.print("Do you want to view a table? (yes/no): ");
        String choice = Utils.sc.nextLine().toLowerCase();

        if(!choice.equals("yes")) return;

        String dbName = selectDatabase();
        if (dbName == null) return;

        try(Connection dbConn = dbManager.getConnectionToDB(dbName)){
            String tableName = selectTable(dbConn);
            if(tableName == null) return;
            displayTableData(dbConn, tableName);
        }
    }

    private String selectDatabase() throws SQLException{
        List<String> databases = dbManager.getDatabases();
        if(databases.isEmpty()){
            System.out.println("No databases found!");
            return null;
        }

        System.out.println("Avaliable Databases: ");
        databases.forEach( db -> 
            System.out.println("- " + db)
        );

        String dbName;
        while(true){
            System.out.print("\nEnter database name to use: ");
            dbName = Utils.sc.nextLine().trim();
            if(databases.contains(dbName)) break;
            System.out.println("Invalid database name. Please select from the list.");
        }
        return dbName;
    }

    private String selectTable(Connection dbConn) throws SQLException, IOException {
        List<String> tables = getTable(dbConn);
        if(tables.isEmpty()){
            System.out.println("No tables found in this database!");
            return null;
        }

        System.out.println("Available Tables: ");
        tables.forEach( tb -> 
            System.out.println(tb)
        );

        String tableName;
        while(true){
            System.out.print("\nEnter table name to view: ");
            tableName = Utils.sc.nextLine().trim();
            if(tables.contains(tableName)) break;
            System.out.println("Invalid table name. Please select from the list.");
        }

        return tableName;
    }

    private void displayTableData(Connection dbConn, String tableName) throws SQLException{
        String sql = "SELECT * FROM " + tableName;

        try(Statement stmt = dbConn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)
        ){
            ResultSetMetaData rsmd = rs.getMetaData();
            int columnCount = rsmd.getColumnCount();

            Utils.printLine();
            for(int i=1; i<=columnCount; i++){
                System.out.printf("%-20s", rsmd.getColumnName(i));
            }
            System.out.println();
            Utils.printLine();

            boolean hasData = false;
            while(rs.next()){
                hasData = true;
                for(int i=1; i<=columnCount; i++){
                    System.out.printf("%-20s", rs.getString(i));
                }
                System.out.println();
            }

            if(!hasData){
                System.out.println("Table is empty!");
            }

            Utils.printLine();
        }
    }

    private List<String> getTable(Connection dbConn) throws IOException, SQLException {
        List<String> tables = new ArrayList<>();
        String sql = "SHOW TABLES";
        try(Statement stmt = dbConn.createStatement()){
            ResultSet rs = stmt.executeQuery(sql);
            while(rs.next()){
                tables.add(rs.getString(1));
            }
        }
        return tables;
    }
}
