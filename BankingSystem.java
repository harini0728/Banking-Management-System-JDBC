
import java.sql.*;
import java.util.Scanner;

public class BankingSystem {

    static final String URL = "jdbc:mysql://localhost:3306/bankdb";
    static final String USER = "root";
    static final String PASS = "Mysql@2802"; 

    static Connection con;
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            // Load Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connect to DB
            con = DriverManager.getConnection(URL, USER, PASS);
            System.out.println("Connected to Database!");

            int choice;
            do {
                System.out.println("\n--- BANK MENU ---");
                System.out.println("1. Create Account");
                System.out.println("2. Deposit");
                System.out.println("3. Withdraw");
                System.out.println("4. Display Account");
                System.out.println("5. Exit");
                System.out.print("Enter choice: ");
                choice = sc.nextInt();

                switch (choice) {
                    case 1: createAccount(); break;
                    case 2: deposit(); break;
                    case 3: withdraw(); break;
                    case 4: display(); break;
                    case 5: System.out.println("Thank you!"); break;
                    default: System.out.println("Invalid choice!");
                }

            } while (choice != 5);

            con.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // Create Account
    static void createAccount() throws SQLException {
        System.out.print("Enter Account Number: ");
        int acc = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Initial Balance: ");
        double bal = sc.nextDouble();

        String query = "INSERT INTO accounts VALUES (?, ?, ?)";
        PreparedStatement ps = con.prepareStatement(query);

        ps.setInt(1, acc);
        ps.setString(2, name);
        ps.setDouble(3, bal);

        int rows = ps.executeUpdate();
        if (rows > 0)
            System.out.println("Account Created!");
    }

    // Deposit
    static void deposit() throws SQLException {
        System.out.print("Enter Account Number: ");
        int acc = sc.nextInt();

        System.out.print("Enter Amount: ");
        double amt = sc.nextDouble();

        String query = "UPDATE accounts SET balance = balance + ? WHERE acc_no = ?";
        PreparedStatement ps = con.prepareStatement(query);

        ps.setDouble(1, amt);
        ps.setInt(2, acc);

        int rows = ps.executeUpdate();
        if (rows > 0)
            System.out.println("Amount Deposited!");
        else
            System.out.println("Account not found!");
    }

    // Withdraw
    static void withdraw() throws SQLException {
        System.out.print("Enter Account Number: ");
        int acc = sc.nextInt();

        System.out.print("Enter Amount: ");
        double amt = sc.nextDouble();

        // Check balance first
        String checkQuery = "SELECT balance FROM accounts WHERE acc_no = ?";
        PreparedStatement ps1 = con.prepareStatement(checkQuery);
        ps1.setInt(1, acc);
        ResultSet rs = ps1.executeQuery();

        if (rs.next()) {
            double balance = rs.getDouble("balance");

            if (balance >= amt) {
                String updateQuery = "UPDATE accounts SET balance = balance - ? WHERE acc_no = ?";
                PreparedStatement ps2 = con.prepareStatement(updateQuery);

                ps2.setDouble(1, amt);
                ps2.setInt(2, acc);

                ps2.executeUpdate();
                System.out.println("Withdrawal Successful!");
            } else {
                System.out.println("Insufficient Balance!");
            }
        } else {
            System.out.println("Account not found!");
        }
    }

    // Display Account
    static void display() throws SQLException {
        System.out.print("Enter Account Number: ");
        int acc = sc.nextInt();

        String query = "SELECT * FROM accounts WHERE acc_no = ?";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, acc);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            System.out.println("\n--- ACCOUNT DETAILS ---");
            System.out.println("Account No: " + rs.getInt("acc_no"));
            System.out.println("Name: " + rs.getString("name"));
            System.out.println("Balance: " + rs.getDouble("balance"));
        } else {
            System.out.println("Account not found!");
        }
    }
}