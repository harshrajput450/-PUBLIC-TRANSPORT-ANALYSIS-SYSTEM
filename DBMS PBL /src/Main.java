import java.sql.*;
import java.util.Scanner;

public class Main {
    static final String URL = "jdbc:mysql://localhost:3306/metro_db";
    static final String USER = "root";
    static final String PASSWORD = "900629HARSHABHI";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Scanner sc = new Scanner(System.in)) {

            System.out.println("✅ Connected to Metro Database!");
            boolean exit = false;

            while (!exit) {
                System.out.println("\n--- 🚇 PUBLIC TRANSPORT ANALYSIS SYSTEM ---");
                System.out.println("1. Total Passenger Count");
                System.out.println("2. Average Load & Prediction");
                System.out.println("3. Top 5 Busiest Stations");
                System.out.println("4. Search Station Data");
                System.out.println("5. Exit");
                System.out.print("👉 Enter Choice: ");
                
                int choice = sc.nextInt();
                sc.nextLine(); // Buffer clear

                Statement stmt = conn.createStatement();

                switch (choice) {
                    case 1:
                        ResultSet rs1 = stmt.executeQuery("SELECT SUM(Passengers) AS total FROM passengers");
                        if (rs1.next()) System.out.println("\n📊 Total Passengers: " + rs1.getDouble("total"));
                        break;

                    case 2:
                        ResultSet rs2 = stmt.executeQuery("SELECT AVG(Passengers) AS avg_load FROM passengers");
                        if (rs2.next()) {
                            double avg = rs2.getDouble("avg_load");
                            System.out.println("\n📈 Average Load: " + String.format("%.2f", avg));
                            System.out.println("🔮 Predicted Next Load (15% inc): " + (int)(avg * 1.15));
                        }
                        break;

                    case 3:
                        ResultSet rs3 = stmt.executeQuery("SELECT From_Station, SUM(Passengers) as total FROM passengers GROUP BY From_Station ORDER BY total DESC LIMIT 5");
                        System.out.println("\n🔥 Top 5 Busy Stations:");
                        while (rs3.next()) {
                            System.out.println("📍 " + rs3.getString("From_Station") + " -> " + rs3.getInt("total"));
                        }
                        break;

                    case 4:
                        System.out.print("\n🔍 Enter Station Name: ");
                        String sName = sc.nextLine().trim();
                        // LOWER() use kiya hai taaki spelling ki galti na ho
                        String query = "SELECT SUM(Passengers) as total FROM passengers WHERE LOWER(From_Station) LIKE LOWER(?)";
                        PreparedStatement pstmt = conn.prepareStatement(query);
                        pstmt.setString(1, "%" + sName + "%");
                        ResultSet rs4 = pstmt.executeQuery();
                        if (rs4.next() && rs4.getObject("total") != null) {
                            System.out.println("✅ Result: '" + sName + "' had " + rs4.getInt("total") + " passengers.");
                        } else {
                            System.out.println("❌ No data found for this station.");
                        }
                        break;

                    case 5:
                        exit = true;
                        System.out.println("👋 Exiting... Bye!");
                        break;

                    default:
                        System.out.println("⚠️ Invalid Choice!");
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
}