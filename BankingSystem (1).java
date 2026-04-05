import java.util.Scanner;

// ─────────────────────────────────────────────
//  Account.java  (inner class for single-file use)
// ─────────────────────────────────────────────
class Account {

    // ── Private fields (encapsulation) ──────────────────────────────────────
    private String  accountNumber;
    private String  accountHolderName;
    private double  balance;
    private double  dailyWithdrawalLimit;
    private double  withdrawnToday;       // tracks how much was taken out today

    // ── Default constructor ──────────────────────────────────────────────────
    public Account() {
        this.balance        = 0.0;
        this.withdrawnToday = 0.0;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  1. createAccount()  – initialise all account details interactively
    // ════════════════════════════════════════════════════════════════════════
    public void createAccount(Scanner sc) {
        System.out.println("\n╔══════════════════════════════╗");
        System.out.println("║      Create New Account      ║");
        System.out.println("╚══════════════════════════════╝");

        System.out.print("  Enter Account Number        : ");
        this.accountNumber = sc.nextLine().trim();

        System.out.print("  Enter Account Holder Name   : ");
        this.accountHolderName = sc.nextLine().trim();

        this.balance = readPositiveDouble(sc, "  Enter Initial Deposit (₹)  : ");
        this.dailyWithdrawalLimit = readPositiveDouble(sc,
                "  Set Daily Withdrawal Limit (₹): ");

        this.withdrawnToday = 0.0;

        System.out.println("\n  ✔  Account created successfully!");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  2. deposit()  – add money to the account
    // ════════════════════════════════════════════════════════════════════════
    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("  ✘  Deposit amount must be greater than zero.");
            return;
        }
        balance += amount;
        System.out.printf("  ✔  ₹%.2f deposited successfully.%n", amount);
        System.out.printf("     Updated Balance : ₹%.2f%n", balance);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  3. withdraw()  – deduct money with balance & daily-limit validation
    // ════════════════════════════════════════════════════════════════════════
    public void withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("  ✘  Withdrawal amount must be greater than zero.");
            return;
        }
        if (amount > balance) {
            System.out.printf("  ✘  Insufficient balance. Available: ₹%.2f%n", balance);
            return;
        }
        double remainingLimit = dailyWithdrawalLimit - withdrawnToday;
        if (amount > remainingLimit) {
            System.out.printf(
                "  ✘  Exceeds daily limit. Remaining today: ₹%.2f%n", remainingLimit);
            return;
        }
        balance        -= amount;
        withdrawnToday += amount;
        System.out.printf("  ✔  ₹%.2f withdrawn successfully.%n", amount);
        System.out.printf("     Updated Balance        : ₹%.2f%n", balance);
        System.out.printf("     Remaining Daily Limit  : ₹%.2f%n",
                          dailyWithdrawalLimit - withdrawnToday);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  4. checkBalance()  – display current balance
    // ════════════════════════════════════════════════════════════════════════
    public void checkBalance() {
        System.out.println("\n  ┌─────────────────────────────────┐");
        System.out.printf ("  │  Account  : %-20s │%n", accountNumber);
        System.out.printf ("  │  Balance  : ₹%-19.2f │%n", balance);
        System.out.println("  └─────────────────────────────────┘");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  5. displayAccountInfo()  – show all account details
    // ════════════════════════════════════════════════════════════════════════
    public void displayAccountInfo() {
        System.out.println("\n  ┌────────────────────────────────────────┐");
        System.out.println("  │           ACCOUNT INFORMATION          │");
        System.out.println("  ├────────────────────────────────────────┤");
        System.out.printf ("  │  Account Number      : %-16s │%n", accountNumber);
        System.out.printf ("  │  Account Holder      : %-16s │%n", accountHolderName);
        System.out.printf ("  │  Balance             : ₹%-15.2f │%n", balance);
        System.out.printf ("  │  Daily Limit         : ₹%-15.2f │%n", dailyWithdrawalLimit);
        System.out.printf ("  │  Withdrawn Today     : ₹%-15.2f │%n", withdrawnToday);
        System.out.printf ("  │  Remaining Today     : ₹%-15.2f │%n",
                           dailyWithdrawalLimit - withdrawnToday);
        System.out.println("  └────────────────────────────────────────┘");
    }

    // ────────────────────────────────────────────────────────────────────────
    //  Resets the daily counter (call this at start of each new banking day)
    // ────────────────────────────────────────────────────────────────────────
    public void resetDailyLimit() {
        withdrawnToday = 0.0;
        System.out.println("  ✔  Daily withdrawal counter has been reset.");
    }

    // ── Getters & Setters ────────────────────────────────────────────────────
    public String getAccountNumber()      { return accountNumber; }
    public String getAccountHolderName()  { return accountHolderName; }
    public double getBalance()            { return balance; }
    public double getDailyWithdrawalLimit() { return dailyWithdrawalLimit; }
    public double getWithdrawnToday()     { return withdrawnToday; }

    public void setDailyWithdrawalLimit(double limit) {
        if (limit > 0) dailyWithdrawalLimit = limit;
    }

    // ── Helper: read a positive double with retries ──────────────────────────
    private double readPositiveDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double val = Double.parseDouble(sc.nextLine().trim());
                if (val >= 0) return val;
                System.out.println("  ✘  Value must be zero or positive. Try again.");
            } catch (NumberFormatException e) {
                System.out.println("  ✘  Invalid input. Please enter a number.");
            }
        }
    }
}


// ─────────────────────────────────────────────
//  BankingSystem.java  –  Menu-driven driver
// ─────────────────────────────────────────────
public class BankingSystem {

    private static Account account = null;   // one active account in this session
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        printBanner();
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("  Your Choice: ");

            switch (choice) {
                case 1 -> createAccount();
                case 2 -> doDeposit();
                case 3 -> doWithdraw();
                case 4 -> doCheckBalance();
                case 5 -> doDisplayInfo();
                case 6 -> doResetDailyLimit();
                case 7 -> { System.out.println(
                               "\n  Thank you for using Simple Bank. Goodbye!\n");
                            running = false; }
                default -> System.out.println(
                               "  ✘  Invalid choice. Please select 1–7.\n");
            }
        }
        sc.close();
    }

    // ── Menu helpers ─────────────────────────────────────────────────────────

    private static void printBanner() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║        SIMPLE BANKING SYSTEM  v1.0       ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    private static void printMenu() {
        System.out.println("\n┌──────────────────────────────┐");
        System.out.println("│           MAIN MENU          │");
        System.out.println("├──────────────────────────────┤");
        System.out.println("│  1. Create Account           │");
        System.out.println("│  2. Deposit                  │");
        System.out.println("│  3. Withdraw                 │");
        System.out.println("│  4. Check Balance            │");
        System.out.println("│  5. Display Account Info     │");
        System.out.println("│  6. Reset Daily Limit        │");
        System.out.println("│  7. Exit                     │");
        System.out.println("└──────────────────────────────┘");
    }

    // ── Operation handlers ───────────────────────────────────────────────────

    private static void createAccount() {
        if (account != null) {
            System.out.println(
                "  ⚠  An account already exists in this session.");
            System.out.print("     Overwrite it? (yes/no): ");
            if (!sc.nextLine().trim().equalsIgnoreCase("yes")) {
                System.out.println("  ↩  Creation cancelled.");
                return;
            }
        }
        account = new Account();
        account.createAccount(sc);
    }

    private static void doDeposit() {
        if (!accountReady()) return;
        double amount = readPositiveAmount("  Enter deposit amount (₹): ");
        if (amount > 0) account.deposit(amount);
    }

    private static void doWithdraw() {
        if (!accountReady()) return;
        double amount = readPositiveAmount("  Enter withdrawal amount (₹): ");
        if (amount > 0) account.withdraw(amount);
    }

    private static void doCheckBalance() {
        if (!accountReady()) return;
        account.checkBalance();
    }

    private static void doDisplayInfo() {
        if (!accountReady()) return;
        account.displayAccountInfo();
    }

    private static void doResetDailyLimit() {
        if (!accountReady()) return;
        account.resetDailyLimit();
    }

    // ── Guard: ensure an account exists before any operation ────────────────
    private static boolean accountReady() {
        if (account == null) {
            System.out.println("  ⚠  No account found. Please create one first (option 1).");
            return false;
        }
        return true;
    }

    // ── Input utilities ──────────────────────────────────────────────────────

    /** Read an integer; return -1 on non-numeric input. */
    private static int readInt(String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Read a positive double; keep asking until valid input is given. */
    private static double readPositiveAmount(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double val = Double.parseDouble(sc.nextLine().trim());
                if (val > 0) return val;
                System.out.println("  ✘  Amount must be greater than zero.");
            } catch (NumberFormatException e) {
                System.out.println("  ✘  Invalid input. Please enter a numeric value.");
            }
        }
    }
}
