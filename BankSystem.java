////////////////////////////////////////////////////
//        Muhammad Hashim Rahim                   //
//        Roll No: 23i-0028                       //
//        Section: G                              //
//        SDA Java Task 1                         //
////////////////////////////////////////////////////

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// ====================== Abstract Account Class ======================
abstract class Account {
    protected String accountNumber;
    protected double balance;
    protected LocalDateTime dateCreated;
    protected ArrayList<String> transactionHistory;

    // Constructor
    public Account(String accountNumber, double initialBalance) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be null or empty");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
        this.dateCreated = LocalDateTime.now();
        this.transactionHistory = new ArrayList<>();
        addTransaction("Account created with balance: " + initialBalance);
    }

    // Getters and Setters (Encapsulation)
    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }
    public LocalDateTime getDateCreated() { return dateCreated; }

   
    public abstract void checkBalance();

    // Deposit with validation
    public void makeDeposit(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid deposit amount! Amount must be positive.");
            return;
        }
        balance += amount;
        addTransaction("Deposited: " + amount + " | Balance: " + balance);
        System.out.println("Deposit successful! New balance: " + balance);
    }

    
    public abstract void makeWithdrawal(double amount);

    // Transfer money between accounts with better validation
    public boolean transferAmount(Account receiver, double amount) {
        if (receiver == null) {
            System.out.println("Transfer failed: Invalid receiver account!");
            return false;
        }
        if (amount <= 0) {
            System.out.println("Transfer failed: Invalid amount!");
            return false;
        }
        if (this.accountNumber.equals(receiver.accountNumber)) {
            System.out.println("Transfer failed: Cannot transfer to same account!");
            return false;
        }
        
      
        if (!canWithdraw(amount)) {
            System.out.println("Transfer failed: Insufficient funds or overdraft limit exceeded!");
            return false;
        }
        
        this.balance -= amount;
        receiver.balance += amount;
        addTransaction("Transferred: " + amount + " to " + receiver.accountNumber);
        receiver.addTransaction("Received: " + amount + " from " + this.accountNumber);
        System.out.println("Transfer successful!");
        return true;
    }

   
    protected abstract boolean canWithdraw(double amount);

  
    public void printStatement() {
        System.out.println("\n========== ACCOUNT STATEMENT ==========");
        System.out.println("Account Number: " + accountNumber);
        System.out.println("Account Type: " + this.getClass().getSimpleName());
        System.out.println("Date Created: " + dateCreated.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        System.out.println("Current Balance: " + balance);
        System.out.println("\n--- Transaction History ---");
        
        if (transactionHistory.isEmpty()) {
            System.out.println("No transactions found.");
        } else {
            for (String transaction : transactionHistory) {
                System.out.println(transaction);
            }
        }
        System.out.println("=====================================\n");
    }

    
    protected void addTransaction(String details) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String record = timestamp + " | " + details;
        transactionHistory.add(record);
    }

    // Default zakat calculation 
    public double calculateZakat() {
        return 0.0;
    }

    // Default deductions display 
    public abstract void displayAllDeductions();
}

// ====================== Savings Account ======================
class SavingsAccount extends Account {
    private static double interestRate = 5.0; 
    private double totalZakatDeducted = 0.0;
    private String customerName; 

    public SavingsAccount(String accountNumber, double initialBalance, String customerName) {
        super(accountNumber, initialBalance);
        this.customerName = customerName;
    }

    @Override
    public void checkBalance() {
        System.out.println("Customer Name: " + customerName + " | Account No: " + accountNumber + " | Balance: " + balance);
    }

    @Override
    protected boolean canWithdraw(double amount) {
        return amount <= balance;
    }


    @Override
    public void makeWithdrawal(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid withdrawal amount!");
            return;
        }
        if (amount > balance) {
            System.out.println("Withdrawal failed! Insufficient balance. Available balance: " + balance);
            return;
        }
        
        balance -= amount;
        addTransaction("Withdrawn: " + amount + " | Balance: " + balance);
        System.out.println("Withdrawal successful! New balance: " + balance);
    }


    @Override
    public double calculateZakat() {
        if (balance >= 20000) {
            double zakat = (balance * 2.5) / 100;
            balance -= zakat;
            totalZakatDeducted += zakat;
            addTransaction("Zakat Deducted: " + zakat + " | Balance: " + balance);
            return zakat;
        }
        return 0.0;
    }


    public double calculateInterest() {
        double interest = (balance * interestRate) / 100;
        balance += interest;
        addTransaction("Interest Added: " + interest + " (" + interestRate + "%) | Balance: " + balance);
        System.out.println("Interest added: " + interest + " at rate " + interestRate + "%");
        return interest;
    }

    // Static method to set interest rate 
    public static void setInterestRate(double rate) {
        if (rate < 0) {
            System.out.println("Interest rate cannot be negative!");
            return;
        }
        interestRate = rate;
        System.out.println("Interest rate updated to " + rate + "% for all Savings Accounts.");
    }

    public static double getInterestRate() {
        return interestRate;
    }

    @Override
    public void displayAllDeductions() {
        System.out.println("\n--- Savings Account Deductions ---");
        System.out.println("Account: " + accountNumber);
        System.out.println("Total Zakat Deducted: " + totalZakatDeducted);
        
        // Calculate current zakat if applicable
        if (balance >= 20000) {
            double currentZakat = (balance * 2.5) / 100;
            System.out.println("Current Zakat Applicable: " + currentZakat);
        } else {
            System.out.println("Current Zakat: Not applicable (balance < 20,000)");
        }
    }
}

// ====================== Checking Account ======================
class CheckingAccount extends Account {
    private static final int FREE_TRANSACTIONS = 2;
    private static final double TRANSACTION_FEE = 10.0;
    private static final double OVERDRAFT_LIMIT = -5000.0;
    
    private int transactionCount = 0;
    private double totalFees = 0.0;
    private String customerName;

    public CheckingAccount(String accountNumber, double initialBalance, String customerName) {
        super(accountNumber, initialBalance);
        this.customerName = customerName;
    }

    @Override
    public void checkBalance() {
        System.out.println("Customer Name: " + customerName + " | Account No: " + accountNumber + " | Balance: " + balance);
        if (balance < 0) {
            System.out.println("*** OVERDRAWN ACCOUNT *** Overdraft: " + Math.abs(balance));
        }
    }

    @Override
    protected boolean canWithdraw(double amount) {
        return (balance - amount) >= OVERDRAFT_LIMIT;
    }

    // Overdraft allowed up to -5000
    @Override
    public void makeWithdrawal(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid withdrawal amount!");
            return;
        }
        if ((balance - amount) < OVERDRAFT_LIMIT) {
            System.out.println("Withdrawal failed! Overdraft limit exceeded. Maximum overdraft: " + Math.abs(OVERDRAFT_LIMIT));
            return;
        }
        
        balance -= amount;
        transactionCount++;
        applyTransactionFee();
        addTransaction("Withdrawn: " + amount + " | Balance: " + balance);
        System.out.println("Withdrawal successful! New balance: " + balance);
    }

    // Override deposit to apply transaction fees
    @Override
    public void makeDeposit(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid deposit amount! Amount must be positive.");
            return;
        }
        balance += amount;
        transactionCount++;
        applyTransactionFee();
        addTransaction("Deposited: " + amount + " | Balance: " + balance);
        System.out.println("Deposit successful! New balance: " + balance);
    }

    // Apply transaction fee after free transactions are exhausted
    private void applyTransactionFee() {
        if (transactionCount > FREE_TRANSACTIONS) {
            balance -= TRANSACTION_FEE;
            totalFees += TRANSACTION_FEE;
            addTransaction("Transaction fee applied: " + TRANSACTION_FEE + " | Balance: " + balance);
            System.out.println("Transaction fee applied: " + TRANSACTION_FEE);
        } else {
            int remaining = FREE_TRANSACTIONS - transactionCount + 1;
            System.out.println("Free transactions remaining: " + remaining);
        }
    }

    @Override
    public void displayAllDeductions() {
        System.out.println("\n--- Checking Account Deductions ---");
        System.out.println("Account: " + accountNumber);
        System.out.println("Total Transaction Fees: " + totalFees);
        System.out.println("Transaction Count: " + transactionCount);
        System.out.println("Free Transactions Used: " + Math.min(transactionCount, FREE_TRANSACTIONS));
        System.out.println("Paid Transactions: " + Math.max(0, transactionCount - FREE_TRANSACTIONS));
    }

    // Reset monthly transaction count (would be called monthly in real system)
    public void resetMonthlyTransactions() {
        transactionCount = 0;
        System.out.println("Monthly transaction count reset.");
    }
}

// ====================== Customer Class ======================
class Customer {
    private String name;
    private String address;
    private String phone;
    private String accountNumber; // Unique identifier
    private SavingsAccount savingsAccount;
    private CheckingAccount checkingAccount;

    public Customer(String name, String address, String phone, String accountNumber) {
        // Input validation
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty");
        }
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be empty");
        }
        
        this.name = name.trim();
        this.address = address != null ? address.trim() : "";
        this.phone = phone != null ? phone.trim() : "";
        this.accountNumber = accountNumber.trim();
    }

    // Encapsulation - getters
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getPhone() { return phone; }
    public String getAccountNumber() { return accountNumber; }
    public SavingsAccount getSavingsAccount() { return savingsAccount; }
    public CheckingAccount getCheckingAccount() { return checkingAccount; }

    // Only one savings account allowed per customer
    public boolean openSavingsAccount(double initialBalance) {
        if (savingsAccount != null) {
            System.out.println("Customer already has a savings account!");
            return false;
        }
        if (initialBalance < 0) {
            System.out.println("Initial balance cannot be negative!");
            return false;
        }
        
        savingsAccount = new SavingsAccount(accountNumber + "-S", initialBalance, name);
        System.out.println("Savings Account created successfully!");
        System.out.println("Account Number: " + savingsAccount.getAccountNumber());
        return true;
    }

    // Only one checking account allowed per customer
    public boolean openCheckingAccount(double initialBalance) {
        if (checkingAccount != null) {
            System.out.println("Customer already has a checking account!");
            return false;
        }
        if (initialBalance < 0) {
            System.out.println("Initial balance cannot be negative!");
            return false;
        }
        
        checkingAccount = new CheckingAccount(accountNumber + "-C", initialBalance, name);
        System.out.println("Checking Account created successfully!");
        System.out.println("Account Number: " + checkingAccount.getAccountNumber());
        return true;
    }

    // Close savings account
    public boolean closeSavingsAccount() {
        if (savingsAccount == null) {
            System.out.println("No savings account to close!");
            return false;
        }
        if (savingsAccount.getBalance() != 0) {
            System.out.println("Cannot close account with non-zero balance: " + savingsAccount.getBalance());
            return false;
        }
        savingsAccount = null;
        System.out.println("Savings account closed successfully!");
        return true;
    }

    // Close checking account
    public boolean closeCheckingAccount() {
        if (checkingAccount == null) {
            System.out.println("No checking account to close!");
            return false;
        }
        if (checkingAccount.getBalance() != 0) {
            System.out.println("Cannot close account with non-zero balance: " + checkingAccount.getBalance());
            return false;
        }
        checkingAccount = null;
        System.out.println("Checking account closed successfully!");
        return true;
    }

    public void displayCustomerInfo() {
        System.out.println("\n========== CUSTOMER INFORMATION ==========");
        System.out.println("Customer Name: " + name);
        System.out.println("Address: " + address);
        System.out.println("Phone: " + phone);
        System.out.println("Unique Account Number: " + accountNumber);
        
        System.out.println("\n--- Account Details ---");
        if (savingsAccount != null) {
            System.out.println(" Savings Account: " + savingsAccount.getAccountNumber() + 
                             " (Balance: " + savingsAccount.getBalance() + ")");
        } else {
            System.out.println(" No Savings Account");
        }
        
        if (checkingAccount != null) {
            System.out.println(" Checking Account: " + checkingAccount.getAccountNumber() + 
                             " (Balance: " + checkingAccount.getBalance() + ")");
        } else {
            System.out.println(" No Checking Account");
        }
        System.out.println("=========================================\n");
    }
}

// ====================== Main Bank System ======================
public class BankSystem {
    private static Scanner scanner = new Scanner(System.in);
    private static ArrayList<Customer> customers = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("Welcome to the Bank Management System!");
        
       
        initializeTestData();
        
        while (true) {
            displayMainMenu();
            int choice = getValidIntInput("Enter your choice: ");

            switch (choice) {
                case 1: createNewCustomer(); break;
                case 2: loginToAccount(); break;
                case 3: closeAccount(); break;
                case 4: setInterestRate(); break;
                case 5: displayAllCustomers(); break;
                case 6: displayAllDeductions(); break;
                case 7: 
                    System.out.println("Thank you for using Bank Management System!");
                    return;
                default: 
                    System.out.println("Invalid choice! Please enter 1-7.");
            }
        }
    }

    private static void displayMainMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("         BANK MANAGEMENT SYSTEM");
        System.out.println("=".repeat(50));
        System.out.println("1. Open New Customer Account");
        System.out.println("2. Login to Existing Account");
        System.out.println("3. Close Account");
        System.out.println("4. Set Interest Rate (Admin)");
        System.out.println("5. Display All Customers");
        System.out.println("6. Display All Account Deductions");
        System.out.println("7. Exit");
        System.out.println("=".repeat(50));
    }

    private static void createNewCustomer() {
        System.out.println("\n--- Create New Customer ---");
        
        System.out.print("Enter Customer Name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty!");
            return;
        }
        
        System.out.print("Enter Address: ");
        String address = scanner.nextLine().trim();
        
        System.out.print("Enter Phone Number: ");
        String phone = scanner.nextLine().trim();
        
        System.out.print("Enter Unique Account Number: ");
        String accountNumber = scanner.nextLine().trim();
        
        if (accountNumber.isEmpty()) {
            System.out.println("Account number cannot be empty!");
            return;
        }
        
        
        if (findCustomer(accountNumber) != null) {
            System.out.println("Customer with this account number already exists!");
            return;
        }
        
        try {
            Customer customer = new Customer(name, address, phone, accountNumber);
            customers.add(customer);
            System.out.println("Customer created successfully!");
            customer.displayCustomerInfo();
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void loginToAccount() {
        System.out.print("Enter Account Number: ");
        String accountNumber = scanner.nextLine().trim();
        
        Customer customer = findCustomer(accountNumber);
        if (customer == null) {
            System.out.println("No customer found with account number: " + accountNumber);
            return;
        }
        
        customerMenu(customer);
    }

    private static void customerMenu(Customer customer) {
        while (true) {
            System.out.println("\n" + "=".repeat(40));
            System.out.println("Customer: " + customer.getName() + " (" + customer.getAccountNumber() + ")");
            System.out.println("=".repeat(40));
            System.out.println("1. Open Savings Account");
            System.out.println("2. Open Checking Account");
            System.out.println("3. Make Deposit");
            System.out.println("4. Make Withdrawal");
            System.out.println("5. Transfer Amount");
            System.out.println("6. Check Balance");
            System.out.println("7. Print Statement");
            System.out.println("8. Calculate Zakat (Savings)");
            System.out.println("9. Calculate Interest (Savings)");
            System.out.println("10. Show All Deductions");
            System.out.println("11. Back to Main Menu");
            System.out.println("=".repeat(40));
            
            int choice = getValidIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1: openSavingsAccount(customer); break;
                case 2: openCheckingAccount(customer); break;
                case 3: makeDeposit(customer); break;
                case 4: makeWithdrawal(customer); break;
                case 5: transferAmount(customer); break;
                case 6: checkBalance(customer); break;
                case 7: printStatement(customer); break;
                case 8: calculateZakat(customer); break;
                case 9: calculateInterest(customer); break;
                case 10: showDeductions(customer); break;
                case 11: return;
                default: System.out.println("Invalid choice! Please enter 1-11.");
            }
        }
    }

    private static void openSavingsAccount(Customer customer) {
        double initialBalance = getValidDoubleInput("Enter initial deposit amount: ");
        customer.openSavingsAccount(initialBalance);
    }

    private static void openCheckingAccount(Customer customer) {
        double initialBalance = getValidDoubleInput("Enter initial deposit amount: ");
        customer.openCheckingAccount(initialBalance);
    }

    private static void makeDeposit(Customer customer) {
        Account account = selectAccount(customer, "deposit to");
        if (account != null) {
            double amount = getValidDoubleInput("Enter deposit amount: ");
            account.makeDeposit(amount);
        }
    }

    private static void makeWithdrawal(Customer customer) {
        Account account = selectAccount(customer, "withdraw from");
        if (account != null) {
            double amount = getValidDoubleInput("Enter withdrawal amount: ");
            account.makeWithdrawal(amount);
        }
    }

    private static void transferAmount(Customer customer) {
        Account fromAccount = selectAccount(customer, "transfer from");
        if (fromAccount == null) return;
        
        System.out.print("Enter receiver's account number: ");
        String receiverAccountNumber = scanner.nextLine().trim();
        Customer receiver = findCustomer(receiverAccountNumber);
        
        if (receiver == null) {
            System.out.println("Receiver not found!");
            return;
        }
        
        Account toAccount = selectAccount(receiver, "transfer to");
        if (toAccount == null) return;
        
        double amount = getValidDoubleInput("Enter transfer amount: ");
        fromAccount.transferAmount(toAccount, amount);
    }

    private static void checkBalance(Customer customer) {
        if (customer.getSavingsAccount() != null) {
            customer.getSavingsAccount().checkBalance();
        }
        if (customer.getCheckingAccount() != null) {
            customer.getCheckingAccount().checkBalance();
        }
        if (customer.getSavingsAccount() == null && customer.getCheckingAccount() == null) {
            System.out.println("No accounts found for this customer.");
        }
    }

    private static void printStatement(Customer customer) {
        Account account = selectAccount(customer, "print statement for");
        if (account != null) {
            account.printStatement();
        }
    }

    private static void calculateZakat(Customer customer) {
        if (customer.getSavingsAccount() == null) {
            System.out.println("No savings account found! Zakat is only applicable to savings accounts.");
            return;
        }
        
        double zakat = customer.getSavingsAccount().calculateZakat();
        if (zakat > 0) {
            System.out.println("Zakat calculated and deducted: " + zakat);
        } else {
            System.out.println("No zakat applicable. Balance must be >= 20,000 PKR.");
        }
    }

    private static void calculateInterest(Customer customer) {
        if (customer.getSavingsAccount() == null) {
            System.out.println("No savings account found!");
            return;
        }
        
        double interest = customer.getSavingsAccount().calculateInterest();
        System.out.println("Interest calculated and added: " + interest);
    }

    private static void showDeductions(Customer customer) {
        System.out.println("\n--- All Deductions for Customer: " + customer.getName() + " ---");
        if (customer.getSavingsAccount() != null) {
            customer.getSavingsAccount().displayAllDeductions();
        }
        if (customer.getCheckingAccount() != null) {
            customer.getCheckingAccount().displayAllDeductions();
        }
        if (customer.getSavingsAccount() == null && customer.getCheckingAccount() == null) {
            System.out.println("No accounts found for this customer.");
        }
    }

    private static void closeAccount() {
        System.out.print("Enter customer account number: ");
        String accountNumber = scanner.nextLine().trim();
        Customer customer = findCustomer(accountNumber);
        
        if (customer == null) {
            System.out.println("Customer not found!");
            return;
        }
        
        System.out.println("Which account to close?");
        System.out.println("1. Savings Account");
        System.out.println("2. Checking Account");
        int choice = getValidIntInput("Enter choice: ");
        
        switch (choice) {
            case 1: customer.closeSavingsAccount(); break;
            case 2: customer.closeCheckingAccount(); break;
            default: System.out.println("Invalid choice!");
        }
    }

    private static void setInterestRate() {
        System.out.println("Current interest rate: " + SavingsAccount.getInterestRate() + "%");
        double rate = getValidDoubleInput("Enter new interest rate (%): ");
        SavingsAccount.setInterestRate(rate);
    }

    private static void displayAllCustomers() {
        if (customers.isEmpty()) {
            System.out.println("No customers registered in the system.");
            return;
        }
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("                ALL CUSTOMERS");
        System.out.println("=".repeat(60));
        
        for (Customer customer : customers) {
            customer.displayCustomerInfo();
        }
    }

    private static void displayAllDeductions() {
        if (customers.isEmpty()) {
            System.out.println("No customers in the system.");
            return;
        }
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("             ALL ACCOUNT DEDUCTIONS");
        System.out.println("=".repeat(60));
        
        for (Customer customer : customers) {
            System.out.println("\nCustomer: " + customer.getName() + " (" + customer.getAccountNumber() + ")");
            if (customer.getSavingsAccount() != null) {
                customer.getSavingsAccount().displayAllDeductions();
            }
            if (customer.getCheckingAccount() != null) {
                customer.getCheckingAccount().displayAllDeductions();
            }
        }
    }

   
    private static Account selectAccount(Customer customer, String action) {
        List<Account> accounts = new ArrayList<>();
        List<String> accountNames = new ArrayList<>();
        
        if (customer.getSavingsAccount() != null) {
            accounts.add(customer.getSavingsAccount());
            accountNames.add("Savings Account");
        }
        if (customer.getCheckingAccount() != null) {
            accounts.add(customer.getCheckingAccount());
            accountNames.add("Checking Account");
        }
        
        if (accounts.isEmpty()) {
            System.out.println("No accounts found for this customer.");
            return null;
        }
        
        if (accounts.size() == 1) {
            System.out.println("Using " + accountNames.get(0));
            return accounts.get(0);
        }
        
        System.out.println("Select account to " + action + ":");
        for (int i = 0; i < accounts.size(); i++) {
            System.out.println((i + 1) + ". " + accountNames.get(i));
        }
        
        int choice = getValidIntInput("Enter choice: ");
        if (choice >= 1 && choice <= accounts.size()) {
            return accounts.get(choice - 1);
        } else {
            System.out.println("Invalid choice!");
            return null;
        }
    }

   
    private static Customer findCustomer(String accountNumber) {
        for (Customer customer : customers) {
            if (customer.getAccountNumber().equals(accountNumber)) {
                return customer;
            }
        }
        return null;
    }

    // Input validation helpers
    private static int getValidIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return scanner.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid number.");
                scanner.nextLine(); // Clear invalid input
            } finally {
                scanner.nextLine(); // Consume newline
            }
        }
    }

    private static double getValidDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                double value = scanner.nextDouble();
                if (value < 0) {
                    System.out.println("Amount cannot be negative.");
                    continue;
                }
                return value;
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid number.");
                scanner.nextLine(); // Clear invalid input
            } finally {
                scanner.nextLine(); // Consume newline
            }
        }
    }

   //Test
    private static void initializeTestData() {
        try {
            Customer testCustomer = new Customer("John Doe", "123 Main St", "0300-1234567", "CUST001");
            testCustomer.openSavingsAccount(25000);
            testCustomer.openCheckingAccount(5000);
            customers.add(testCustomer);
            
            System.out.println("Test customer created: Account Number = CUST001");
        } catch (Exception e) {
            System.out.println("Error creating test data: " + e.getMessage());
        }
    }
}

