import java.sql.*;
import java.util.Scanner;

public class ProductCRUD {
    // Database connection details
    private static final String URL = "jdbc:mysql://localhost:3306/company";  // your DB name
    private static final String USER = "root";  // your MySQL username
    private static final String PASSWORD = "12345";  // your MySQL password

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            // Step 1: Load and register the JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Step 2: Establish connection
            Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Connected to database successfully.\n");

            int choice;
            do {
                // Menu
                System.out.println("===== PRODUCT MANAGEMENT MENU =====");
                System.out.println("1. Insert Product");
                System.out.println("2. Display All Products");
                System.out.println("3. Update Product");
                System.out.println("4. Delete Product");
                System.out.println("5. Exit");
                System.out.print("Enter your choice: ");
                choice = sc.nextInt();
                sc.nextLine(); // consume newline

                switch (choice) {
                    case 1 -> insertProduct(con, sc);
                    case 2 -> displayProducts(con);
                    case 3 -> updateProduct(con, sc);
                    case 4 -> deleteProduct(con, sc);
                    case 5 -> System.out.println("Exiting...");
                    default -> System.out.println("Invalid choice. Try again!");
                }
            } while (choice != 5);

            con.close();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            sc.close();
        }
    }

    // CREATE operation
    private static void insertProduct(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Product ID: ");
        int id = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter Product Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Price: ");
        double price = sc.nextDouble();
        System.out.print("Enter Quantity: ");
        int qty = sc.nextInt();

        String query = "INSERT INTO Product (ProductID, ProductName, Price, Quantity) VALUES (?, ?, ?, ?)";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, id);
        ps.setString(2, name);
        ps.setDouble(3, price);
        ps.setInt(4, qty);

        int rows = ps.executeUpdate();
        System.out.println(rows + " product inserted successfully.\n");
        ps.close();
    }

    // READ operation
    private static void displayProducts(Connection con) throws SQLException {
        String query = "SELECT * FROM Product";
        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery(query);

        System.out.println("\n---- Product List ----");
        while (rs.next()) {
            System.out.println("ID: " + rs.getInt("ProductID") +
                    ", Name: " + rs.getString("ProductName") +
                    ", Price: " + rs.getDouble("Price") +
                    ", Quantity: " + rs.getInt("Quantity"));
        }
        System.out.println("----------------------\n");

        rs.close();
        stmt.close();
    }

    // UPDATE operation (with transaction)
    private static void updateProduct(Connection con, Scanner sc) throws SQLException {
        con.setAutoCommit(false); // Begin transaction
        try {
            System.out.print("Enter Product ID to update: ");
            int id = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter new Product Name: ");
            String name = sc.nextLine();
            System.out.print("Enter new Price: ");
            double price = sc.nextDouble();
            System.out.print("Enter new Quantity: ");
            int qty = sc.nextInt();

            String query = "UPDATE Product SET ProductName=?, Price=?, Quantity=? WHERE ProductID=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setInt(3, qty);
            ps.setInt(4, id);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                con.commit();
                System.out.println("Product updated successfully.\n");
            } else {
                con.rollback();
                System.out.println("No product found. Transaction rolled back.\n");
            }

            ps.close();
            con.setAutoCommit(true); // End transaction
        } catch (Exception e) {
            con.rollback();
            System.out.println("Update failed. Transaction rolled back: " + e.getMessage());
            con.setAutoCommit(true);
        }
    }

    // DELETE operation (with transaction)
    private static void deleteProduct(Connection con, Scanner sc) throws SQLException {
        con.setAutoCommit(false); // Begin transaction
        try {
            System.out.print("Enter Product ID to delete: ");
            int id = sc.nextInt();

            String query = "DELETE FROM Product WHERE ProductID=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, id);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                con.commit();
                System.out.println("Product deleted successfully.\n");
            } else {
                con.rollback();
                System.out.println("No product found. Transaction rolled back.\n");
            }

            ps.close();
            con.setAutoCommit(true); // End transaction
        } catch (Exception e) {
            con.rollback();
            System.out.println("Delete failed. Transaction rolled back: " + e.getMessage());
            con.setAutoCommit(true);
        }
    }
}
