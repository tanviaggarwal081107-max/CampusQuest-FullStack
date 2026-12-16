package CampusQuestBackend.main;

import CampusQuestBackend.menu.LoginMenu;
import CampusQuestBackend.menu.RegistrationMenu;
import CampusQuestBackend.util.ConsoleInput;
import java.util.Scanner;

public class CampusQuest {
    public static void main(String[] args) {
        ConsoleInput input = new ConsoleInput(new Scanner(System.in));

        System.out.println("\n================================");
        System.out.println("       WELCOME TO CAMPUSQUEST");
        System.out.println("================================");

        System.out.println("\nChoose Your Role:");
        System.out.println("1. Student");
        System.out.println("2. Teacher");

        int roleChoice = input.readInt("Enter choice: ");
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

        int option = input.readInt("Choose an option: ");
        if (option == 1) {
            new RegistrationMenu(role, input).run();
        } else if (option == 2) {
            new LoginMenu(role, input).run();
        } else {
            System.out.println("Invalid option!");
        }
    }
}
