import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AdminDashboard extends JFrame {

    private JButton viewUsersButton;
    private JButton viewBusesButton;
    private JButton viewBookingsButton;
    private JButton logoutButton;

    AdminDashboard() {

        setTitle("Admin Dashboard - Bus Reservation System");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 1, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));

        JLabel title = new JLabel("ADMIN DASHBOARD", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));

        viewUsersButton = new JButton("View Users");
        viewBusesButton = new JButton("View Buses");
        viewBookingsButton = new JButton("View Bookings");
        logoutButton = new JButton("Logout");

        panel.add(title);
        panel.add(viewUsersButton);
        panel.add(viewBusesButton);
        panel.add(viewBookingsButton);

        add(panel, BorderLayout.CENTER);
        add(logoutButton, BorderLayout.SOUTH);

        viewUsersButton.addActionListener(e -> showUsers());
        viewBusesButton.addActionListener(e -> showBuses());
        viewBookingsButton.addActionListener(e -> showBookings());

        logoutButton.addActionListener(e -> {
            dispose();
            new LoginPage();
        });

        setVisible(true);
    }

    private void showUsers() {

        StringBuilder data = new StringBuilder();

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM users")) {

            ResultSetMetaData meta = rs.getMetaData();
            int columns = meta.getColumnCount();

            while (rs.next()) {
                for (int i = 1; i <= columns; i++) {
                    data.append(meta.getColumnName(i))
                        .append(": ")
                        .append(rs.getString(i))
                        .append("    ");
                }
                data.append("\n");
            }

            showData("Users", data.toString());

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void showBuses() {

        StringBuilder data = new StringBuilder();

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM buses")) {

            ResultSetMetaData meta = rs.getMetaData();
            int columns = meta.getColumnCount();

            while (rs.next()) {
                for (int i = 1; i <= columns; i++) {
                    data.append(meta.getColumnName(i))
                        .append(": ")
                        .append(rs.getString(i))
                        .append("    ");
                }
                data.append("\n");
            }

            showData("Buses", data.toString());

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void showBookings() {

        StringBuilder data = new StringBuilder();

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM bookings")) {

            ResultSetMetaData meta = rs.getMetaData();
            int columns = meta.getColumnCount();

            while (rs.next()) {
                for (int i = 1; i <= columns; i++) {
                    data.append(meta.getColumnName(i))
                        .append(": ")
                        .append(rs.getString(i))
                        .append("    ");
                }
                data.append("\n");
            }

            showData("Bookings", data.toString());

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void showData(String title, String data) {

        JTextArea area = new JTextArea(data);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setPreferredSize(new Dimension(700, 400));

        JOptionPane.showMessageDialog(
            this,
            scrollPane,
            title,
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void showError(Exception e) {
        JOptionPane.showMessageDialog(
            this,
            "Database Error:\n" + e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}