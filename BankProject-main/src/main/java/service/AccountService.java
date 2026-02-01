package service;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

//Base Account 
abstract class Account {
    protected String accountNumber;
    protected String holderName;
    protected double balance;

    public Account(String accountNumber, String holderName) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.balance = 0.0;
    }

    public String getAccountNumber() { return accountNumber; }
    public String getHolderName() { return holderName; }

    public synchronized double getBalance() { return balance; }

    public synchronized void deposit(double amount) throws InvalidAmountException {
        if (amount <= 0)
            throw new InvalidAmountException("Deposit amount must be positive.");
        balance += amount;
    }

    public synchronized void withdraw(double amount) throws InvalidAmountException, InsufficientBalanceException {
    	try {
            if (amount <= 0)
                throw new InvalidAmountException("Withdraw amount must be positive");
            if (amount > balance)
                throw new InsufficientBalanceException("Insufficient balance");
            balance -= amount;
        }
        catch (InvalidAmountException | InsufficientBalanceException e) {
            throw e;
        }
    }

    public void display() {
    	System.out.printf("Account: %-6s | Holder: %-10s | Type: %-12s | Balance: %.2f%n",
    	        accountNumber, holderName, this.getClass().getSimpleName(), balance);
    }
}

// Account Types 
class SavingsAccount extends Account { 
	public SavingsAccount(String a, String h){ 
		super(a,h);
} }
class SalaryAccount  extends Account { 
	public SalaryAccount(String a, String h){ 
		super(a,h);
} }
class CurrentAccount extends Account { 
	public CurrentAccount(String a, String h){ 
		super(a,h);
} }

//Thread Class
class TransactionThread extends Thread {
    private final Account account;
    private final double amount;
    private final String type;

    public TransactionThread(Account acc, double amt, String type, String threadName) {
        super(threadName);
        this.account = acc;
        this.amount = amt;
        this.type = type;
    }
    @Override
    public void run() {
        try {
            if (type.equalsIgnoreCase("DEPOSIT")) {
                account.deposit(amount);
                System.out.println("[" + getName() + "] Deposited " + amount);
            } else if (type.equalsIgnoreCase("WITHDRAW")) {
                account.withdraw(amount);
                System.out.println("[" + getName() + "] Withdrew " + amount);
            }
        } catch (Exception e) {
            System.out.println("[" + getName() + "] " + e.getMessage());
        }
    }
}

// Service Class
public class AccountService {
    private final List<Account> accounts = new ArrayList<>();

    // Create new account
    public void createAccount(int type, String holder) throws InvalidNameException{
    		if (holder == null || holder.trim().isEmpty()) {
    	        throw new InvalidNameException("Please enter a valid name.");
    	    }

    	    if (!holder.matches("[a-zA-Z ]+")) {
    	        throw new InvalidNameException("Invalid name!Only alphabets and spaces are allowed");
    	    }
        String accNo = generateAccountNumber(holder);
        Account acc = switch (type) {
            case 1 -> new SavingsAccount(accNo, holder);
            case 2 -> new SalaryAccount(accNo, holder);
            case 3 -> new CurrentAccount(accNo, holder);
            default -> throw new IllegalArgumentException("Invalid account type");
        };
        accounts.add(acc);
        System.out.println("Account Created Successfully!");
        acc.display();
    }

    //Generate unique account number
    private String generateAccountNumber(String holder) {
        String prefix = holder.substring(0, 1).toUpperCase();
        int random = ThreadLocalRandom.current().nextInt(1000, 9999);
        return prefix + random;
    }

    //Find account using Stream API
    private Account findAccount(String accNo) throws AccountNotFoundException {
        return accounts.stream()
                .filter(a -> a.getAccountNumber().equals(accNo))
                .findFirst()
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accNo));
    }
    
    public boolean isValidAccount(String accNo) {
        return accounts.stream().anyMatch(a -> a.getAccountNumber().equals(accNo));
    }

    //Deposit amount
    public void deposit(String accNo, double amt) throws Exception {
        findAccount(accNo).deposit(amt);
        System.out.println("Deposit Successful.");
    }

    //Withdraw amount
    public void withdraw(String accNo, double amt) throws Exception {
        findAccount(accNo).withdraw(amt);
        System.out.println("Withdraw Successful.");
    }

    //Transfer between two accounts
    public void transfer(String from, String to, double amt) throws Exception {
        Account a1 = findAccount(from);
        Account a2 = findAccount(to);
        a1.withdraw(amt);
        a2.deposit(amt);
        System.out.println("Transfer Successful.");
    }

    //Show current balance
    public void showBalance(String accNo) throws Exception {
        Account a = findAccount(accNo);
        System.out.println("Current Balance: " + a.getBalance());
    }

    // Thread-based concurrent transaction simulation
    public void threadTransaction(String accNo) throws Exception {
        Account a = findAccount(accNo);
        TransactionThread t1 = new TransactionThread(a, 500, "DEPOSIT", "Transaction-1");
        TransactionThread t2 = new TransactionThread(a, 300, "WITHDRAW", "Transaction-2");
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        System.out.println("Thread Transactions Completed. Final Balance: " + a.getBalance());
    }

    // Display all accounts
    public void displayAllAccounts() {
        if (accounts.isEmpty()) {
            System.out.println("No accounts to display.");
            return;
        }
        System.out.println("\n--- All Accounts ---");
        accounts.forEach(Account::display);
    }
}

// Custom Exceptions
class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String msg) {
        super(msg);
    }
}


class AccountNotFoundException extends Exception {
    public AccountNotFoundException(String msg) {
        super(msg);
    }
}

class InvalidNameException extends Exception {
    public InvalidNameException(String msg) {
        super(msg);
    }
}

class InvalidAmountException extends Exception {
    public InvalidAmountException(String msg) {
        super(msg);
    }
}
