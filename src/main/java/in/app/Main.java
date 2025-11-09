package in.app;

import java.io.IOException;
import java.sql.SQLException;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

import io.github.cdimascio.dotenv.Dotenv;

public class Main{
    public static void main(String[] args) throws IOException{
        //Load .env file
        Dotenv env = Dotenv.load();
        String url = env.get("JDBC_URL");
        String user = env.get("USER");
        String password = env.get("PASSWORD");

        try{
            DatabaseManager dbManager = new DatabaseManager(url, user, password);
            TableManager tableManager = new TableManager(dbManager);
            DataViewer dataViewer = new DataViewer(dbManager);

            boolean exit = false;

            while(!exit){
                Utils.printLine();
                System.out.println("<------------------------------ Database Menu --------------------------->");
                System.out.println("\t\t1) Create Database");
                System.out.println("\t\t2) Create Table");
                System.out.println("\t\t3) View Table");
                System.out.println("\t\t4) Insert Data into Table");
                System.out.println("\t\t5) Exit");
                System.out.print("\nEnter your choice: ");
                String choice = Utils.sc.nextLine().trim();

                switch (choice) {
                    case "1":
                        dbManager.createDatabase();
                        break;

                    case "2":
                        tableManager.createTable();
                        break;

                    case "3":
                        dataViewer.viewTable();
                        break;

                    case "4":
                        DataInserter inserter = new DataInserter(dbManager);
                        inserter.insertData();
                        break;

                    case "5":
                        System.out.println("Exiting program. Goodbye!");
                        exit = true;
                        break;
                
                    default:
                        System.out.println("Invalid choice! Please enter 1-5.");
                }
            }

            dbManager.close();

            AbandonedConnectionCleanupThread.checkedShutdown();
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
}