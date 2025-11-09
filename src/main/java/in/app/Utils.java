package in.app;

import java.util.Scanner;

public class Utils {
    public static Scanner sc = new Scanner(System.in);

    public static void printLine(){
        System.out.println("--------------------------------------------------------------------------");
    }

    public static void printRow(Object... values){
        for(Object val : values){
            System.out.printf("%-20s", val);
        }
        System.out.println();
    }

    public static boolean isValidIdentifier(String name){
        if(name == null || name.isEmpty() || name.length() > 54){
            return false;
        }

        if(!Character.isLetter(name.charAt(0)) && name.charAt(0) != '_'){
            return false;
        }

        String[] reserved = {"SELECT", "TABLE", "INSERT", "UPDATE", "DELETE", "CREATE", "DATABASE"};
        for(String word : reserved){
            if(name.equalsIgnoreCase(word)) return false;
        }

        return true;
    }
}
