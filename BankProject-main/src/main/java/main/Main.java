package main;
import service.AccountService;
import java.util.Scanner;

public class Main {
	public static void main(String[] args) {
        AccountService manager = new AccountService();
        Scanner sc = new Scanner(System.in);
        boolean running = true;
        while (running) {
            System.out.println("\n--- BANK MENU ---");
            System.out.println("1. Create Account");
            System.out.println("2. Perform Operations");
            System.out.println("3. Display All Accounts");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");

            try {
                int choice = Integer.parseInt(sc.nextLine().trim());
                switch (choice) {

                    //Create Account
                    case 1 -> {
                        System.out.println("\nSelect Account Type:");
                        System.out.println("1. Savings Account");
                        System.out.println("2. Salary Account");
                        System.out.println("3. Normal Account");
                        System.out.println("4. Cancel");
                        System.out.print("Choice: "); 
                        int type = Integer.parseInt(sc.nextLine().trim());
                        if (type == 4) break;
                        System.out.print("Enter Account Holder Name: ");
                        String name = sc.nextLine().trim();
                        manager.createAccount(type, name);
                    }

                    //Account Operations
                    case 2 -> {
                        System.out.print("Enter Account Number: ");
                        String accNum = sc.nextLine().trim();
                        
                        if (!manager.isValidAccount(accNum)) {
                            System.out.println("Error: Account not found: " + accNum);
                            break; 
                        }
                        boolean subMenu = true;
                        while (subMenu) {
                            System.out.println("\n--- Account Operations ---");
                            System.out.println("1. Deposit");
                            System.out.println("2. Withdraw");
                            System.out.println("3. Transfer");
                            System.out.println("4. Show Balance");
                            System.out.println("5. Thread Transaction");
                            System.out.println("6. Return to Main Menu");
                            System.out.print("Choice: ");
                            int op = Integer.parseInt(sc.nextLine().trim());
                            switch (op) {
                                case 1 -> {
                                    System.out.print("Enter Amount to Deposit: ");
                                    double amt = Double.parseDouble(sc.nextLine().trim());
                                    manager.deposit(accNum, amt);
                                }
                                case 2 -> {
                                    System.out.print("Enter Amount to Withdraw: ");
                                    double amt = Double.parseDouble(sc.nextLine().trim());
                                    manager.withdraw(accNum, amt);
                                }
                                case 3 -> {
                                    System.out.print("Enter Destination Account Number: ");
                                    String toAcc = sc.nextLine().trim();
                                    System.out.print("Enter Amount to Transfer: ");
                                    double amt = Double.parseDouble(sc.nextLine().trim());
                                    manager.transfer(accNum, toAcc, amt);
                                }
                                case 4 -> manager.showBalance(accNum);
                                case 5 -> manager.threadTransaction(accNum);
                                case 6 -> subMenu = false;
                                default -> System.out.println("Invalid option! Try again.");
                            }
                        }
                    }

                    //Display All Accounts
                    case 3 -> manager.displayAllAccounts();

                    // Exit
                    case 4 -> {
                        running = false;
                        System.out.println("Thank you for connecting with us!");
                    }

                    default -> System.out.println("Invalid choice! Try again.");
                }

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        sc.close();
    }
}
