package in.app;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class TableManager {
    private DatabaseManager dbManager;

    public TableManager(DatabaseManager dbManager){
        this.dbManager = dbManager;
    }

    public void createTable() throws SQLException{
        System.out.print("\nDo you want to create a new table? (yes/no): ");
        String choice = Utils.sc.nextLine().trim().toLowerCase();

        if(!choice.equals("yes")){
            return;
        }

        String dbName = selectDatabase();
        if(dbName == null) return;

        try(Connection conn = dbManager.getConnectionToDB(dbName)){
            String tableName = getTableName();
            String createQuery = buildCreateTableQuery(tableName);
            executeCreateTable(conn, createQuery, tableName);
        }
    }

    private String selectDatabase() throws SQLException {
        List<String> databases = dbManager.getDatabases();
        if(databases.isEmpty()){
            System.out.println("No databases found! Create one first.");
            return null;
        }

        System.out.println("Available Databases: ");
        databases.forEach( db -> 
            System.out.println("- " + db)
        );

        String dbName;
        while (true) {
            System.out.print("Enter the database name to use: ");
            dbName = Utils.sc.nextLine().trim();
            if(databases.contains(dbName)) break;
            System.out.println("Invalid database name. Please enter one from the list above.");
        }
        return dbName;
    }

    //for validating the table name
    private String getTableName(){
        String tableName;
        while (true) {
            System.out.print("Enter table name: ");
            tableName = Utils.sc.nextLine().trim();
            if(Utils.isValidIdentifier(tableName)) break;
            System.out.println("Invalid table name! Must start with a letter/underscore, no special chars, not reversed.");
            
        }
        return tableName;
    }

    private String buildCreateTableQuery(String tableName){
        System.out.print("Enter number of fields: ");
        int fieldCount = Integer.parseInt(Utils.sc.nextLine());

        StringBuilder query = new StringBuilder("CREATE TABLE IF NOT EXISTS " + tableName + "(");

        for(int i=1; i<=fieldCount; i++){
            String fieldName;
            while(true){
                System.out.print("Enter field " + i + " name: ");
                fieldName = Utils.sc.nextLine().trim();
                if(Utils.isValidIdentifier(fieldName)) break;
                System.out.println("Invalid field name! Try again");
            }

            System.out.print("Enter data type (e.g., VARCHAR, INT, DECIMAL): ");
            String type = Utils.sc.nextLine().trim().toUpperCase();

            String lengthPart = "";

            switch(type){
                case "VARCHAR": 
                                System.out.print("Enter length: ");
                                int length = Integer.parseInt(Utils.sc.nextLine());
                                lengthPart = "(" + length + ")";
                                break ;

                case "DECIMAL": 
                                System.out.print("Enter precision (total digits): ");
                                int precision = Integer.parseInt(Utils.sc.nextLine());
                                System.out.print("Enter scale (digits after decimal): ");
                                int scale = Integer.parseInt(Utils.sc.nextLine());
                                lengthPart = "(" + precision + "," + scale + ")";
                                break ;

                case "INT":
                                System.out.print("Do you want to specify display width? (y/n) ");
                                String choice = Utils.sc.nextLine().trim().toLowerCase();

                                if(choice.equals("y")){
                                    System.out.print("Enter display width: ");
                                    int displayWidth = Integer.parseInt(Utils.sc.nextLine());
                                    lengthPart = "(" + displayWidth + ")";
                                }
                                break ;

                default: 
                                System.out.println("No length or precision needed for type: " + type);
            }

            query.append(fieldName).append(" ").append(type).append(lengthPart);
            if(i != fieldCount){
                query.append(", ");
            }
        }
        query.append(")");

        return query.toString();
    }

    private void executeCreateTable(Connection conn, String query, String tableName) throws SQLException{
        try(Statement stmt = conn.createStatement()){
            stmt.executeUpdate(query);
            System.out.println("Table " + tableName + " created successfully!");
        }
    }
}
