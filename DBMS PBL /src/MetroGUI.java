import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MetroGUI extends JFrame {
    static final String URL = "jdbc:mysql://localhost:3306/metro_db";
    static final String USER = "root";
    static final String PASSWORD = "900629HARSHABHI";

    DefaultTableModel model;
    JTable table;
    JTextField searchField;

    public MetroGUI() {
        // Window Settings
        setTitle("🚇 Metro Analysis System Pro");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(30, 30, 30)); // Dark Theme

        // --- TOP PANEL (Header) ---
        JPanel header = new JPanel();
        header.setBackground(new Color(45, 45, 45));
        JLabel title = new JLabel("METRO PASSENGER ANALYSIS");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        header.add(title);

        // --- SIDE PANEL (Buttons) ---
        JPanel sidePanel = new JPanel();
        sidePanel.setLayout(new GridLayout(6, 1, 10, 10));
        sidePanel.setBackground(new Color(30, 30, 30));
        sidePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton btn1 = createStyledButton("📊 Total Count");
        JButton btn2 = createStyledButton("📈 Load & Predict");
        JButton btn3 = createStyledButton("🔥 Top 5 Stations");
        
        searchField = new JTextField();
        searchField.setToolTipText("Enter Station Name");
        JButton btn4 = createStyledButton("🔍 Search Station");

        sidePanel.add(btn1);
        sidePanel.add(btn2);
        sidePanel.add(btn3);
        sidePanel.add(new JLabel("<html><font color='white'>Station Name:</font></html>"));
        sidePanel.add(searchField);
        sidePanel.add(btn4);

        // --- CENTER PANEL (Results Table) ---
        model = new DefaultTableModel();
        model.addColumn("Metric / Station");
        model.addColumn("Result / Passenger Count");
        
        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(table);

        // --- LOGIC / ACTIONS ---
        btn1.addActionListener(e -> runQuery("SELECT 'Total Passengers', SUM(Passengers) FROM passengers"));
        
        btn2.addActionListener(e -> runQuery("SELECT 'Average Load', ROUND(AVG(Passengers),2) FROM passengers UNION SELECT 'Next Prediction (15%)', ROUND(AVG(Passengers)*1.15,0) FROM passengers"));
        
        btn3.addActionListener(e -> runQuery("SELECT From_Station, SUM(Passengers) FROM passengers GROUP BY From_Station ORDER BY SUM(Passengers) DESC LIMIT 5"));

        btn4.addActionListener(e -> {
            String name = searchField.getText().trim();
            if(!name.isEmpty()) {
                runQuery("SELECT From_Station, SUM(Passengers) FROM passengers WHERE LOWER(From_Station) LIKE LOWER('%"+name+"%') GROUP BY From_Station");
            }
        });

        // Add to Frame
        add(header, BorderLayout.NORTH);
        add(sidePanel, BorderLayout.WEST);
        add(scrollPane, BorderLayout.CENTER);

        setVisible(true);
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(0, 122, 204));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        return btn;
    }

    private void runQuery(String sql) {
        model.setRowCount(0);
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{rs.getString(1), rs.getString(2)});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {}
        new MetroGUI();
    }
}