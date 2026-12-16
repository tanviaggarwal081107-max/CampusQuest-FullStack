
package CampusQuestBackend;

import java.util.Scanner;

public class CampusQuest {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("\n================================");
        System.out.println("       WELCOME TO CAMPUSQUEST");
        System.out.println("================================");

        System.out.println("\nChoose Your Role:");
        System.out.println("1. Student");
        System.out.println("2. Teacher");
        System.out.print("Enter choice: ");

        int roleChoice = Integer.parseInt(sc.nextLine());

        String role;

        if (roleChoice == 1) {
            role = "STUDENT";
        } else if (roleChoice == 2) {
            role = "TEACHER";
        } else {
            System.out.println("Invalid role!");
            return;
        }

        System.out.println("\nWelcome, " + role + "!");

        System.out.println("\n1. Register");
        System.out.println("2. Login");
        System.out.print("Choose an option: ");

        int option = Integer.parseInt(sc.nextLine());

        if (option == 1) {
            ConsoleRegistration.selectedRole = role;
            ConsoleRegistration.main(new String[]{});
        } else if (option == 2) {
            ConsoleLogin.selectedRole = role;
            ConsoleLogin.main(new String[]{});
        } else {
            System.out.println("Invalid option!");
        }
    }
}
