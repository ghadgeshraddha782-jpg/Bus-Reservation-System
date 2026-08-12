import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import java.io.FileOutputStream;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class BusReservationSystem extends JFrame implements ActionListener {
    JTextField tfUsername, tfPassword, tfName, tfBusNo, tfSource, tfDestination, tfDate, tfSeatNo;
    JButton btnLogin, btnBook, btnGeneratePDF, btnBack;
    JPanel loginPanel, bookingPanel;
    String role = "";

    Connection con;

    BusReservationSystem() {
        setTitle("🚌 Bus Reservation System");
        setSize(520, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new CardLayout());

        // 🔹 Database connection
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/bus_reservation", "root", "root@123");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "DB Connection Error: " + e.getMessage());
        }

        // 🔹 Login Panel
        loginPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        loginPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        loginPanel.add(new JLabel("Username:"));
        tfUsername = new JTextField();
        loginPanel.add(tfUsername);

        loginPanel.add(new JLabel("Password:"));
        tfPassword = new JTextField();
        loginPanel.add(tfPassword);

        btnLogin = new JButton("Login");
        btnLogin.addActionListener(this);
        loginPanel.add(new JLabel());
        loginPanel.add(btnLogin);

        add(loginPanel);

        // 🔹 Booking Panel
        bookingPanel = new JPanel(new GridLayout(9, 2, 10, 10));
        bookingPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        bookingPanel.add(new JLabel("Passenger Name:"));
        tfName = new JTextField();
        bookingPanel.add(tfName);

        bookingPanel.add(new JLabel("Bus No:"));
        tfBusNo = new JTextField();
        bookingPanel.add(tfBusNo);

        bookingPanel.add(new JLabel("Source:"));
        tfSource = new JTextField();
        bookingPanel.add(tfSource);

        bookingPanel.add(new JLabel("Destination:"));
        tfDestination = new JTextField();
        bookingPanel.add(tfDestination);

        bookingPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        tfDate = new JTextField();
        bookingPanel.add(tfDate);

        bookingPanel.add(new JLabel("Seat No:"));
        tfSeatNo = new JTextField();
        bookingPanel.add(tfSeatNo);

        btnBook = new JButton("Book Ticket");
        btnBook.addActionListener(this);
        bookingPanel.add(btnBook);

        btnGeneratePDF = new JButton("Generate PDF Ticket");
        btnGeneratePDF.addActionListener(this);
        bookingPanel.add(btnGeneratePDF);

        btnBack = new JButton("🔙 Back to Login Page");
        btnBack.addActionListener(this);
        bookingPanel.add(btnBack);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        // 🔹 LOGIN BUTTON
        if (e.getSource() == btnLogin) {
            String username = tfUsername.getText().trim();
            String password = tfPassword.getText().trim();

            try {
                PreparedStatement psCheck = con.prepareStatement("SELECT role, password FROM users WHERE username=?");
                psCheck.setString(1, username);
                ResultSet rs = psCheck.executeQuery();

                if (rs.next()) {
                    String dbPass = rs.getString("password");
                    role = rs.getString("role");

                    if (dbPass.equals(password)) {
                        JOptionPane.showMessageDialog(this, "✅ Login Successful as " + role);
                        getContentPane().removeAll();
                        if (role.equals("admin")) showAdminPanel();
                        else add(bookingPanel);
                        revalidate(); repaint();
                    } else {
                        JOptionPane.showMessageDialog(this, "❌ Wrong Password!");
                    }
                } else {
                    // Auto Register New User
                    PreparedStatement psInsert = con.prepareStatement(
                        "INSERT INTO users(username, password, role) VALUES (?, ?, 'passenger')");
                    psInsert.setString(1, username);
                    psInsert.setString(2, password);
                    psInsert.executeUpdate();
                    psInsert.close();

                    JOptionPane.showMessageDialog(this, "🆕 New user created! Logged in as passenger.");
                    role = "passenger";
                    getContentPane().removeAll();
                    add(bookingPanel);
                    revalidate(); repaint();
                }

                rs.close();
                psCheck.close();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }

        // 🔹 BOOK TICKET BUTTON
        if (e.getSource() == btnBook) {
            try {
                double price = (Math.random() * 800) + 200; // random price 200–1000
                price = Math.round(price * 100.0) / 100.0;

                String query = "INSERT INTO bookings(name, bus_no, source, destination, date, seat_no, price) VALUES (?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setString(1, tfName.getText());
                ps.setString(2, tfBusNo.getText());
                ps.setString(3, tfSource.getText());
                ps.setString(4, tfDestination.getText());
                ps.setString(5, tfDate.getText());
                ps.setString(6, tfSeatNo.getText());
                ps.setDouble(7, price);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "✅ Ticket booked successfully! Price: ₹" + price);
                ps.close();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }

        // 🔹 GENERATE PDF BUTTON
        if (e.getSource() == btnGeneratePDF) {
            double price = (Math.random() * 800) + 200;
            price = Math.round(price * 100.0) / 100.0;
            generatePDF(tfName.getText(), tfBusNo.getText(), tfSource.getText(), tfDestination.getText(),
                    tfDate.getText(), tfSeatNo.getText(), price);
        }

        // 🔹 BACK BUTTON
        if (e.getSource() == btnBack) {
            getContentPane().removeAll();
            add(loginPanel);
            revalidate();
            repaint();
        }
    }

    // 🔹 ADMIN PANEL
    void showAdminPanel() {
        JPanel adminPanel = new JPanel(new BorderLayout());
        String[] columns = { "ID", "Passenger", "Bus No", "Source", "Destination", "Date", "Seat No", "Price" };
    
        try {
            Statement st = con.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            ResultSet rs = st.executeQuery("SELECT * FROM bookings");
    
            rs.last();
            int rowCount = rs.getRow();
            rs.beforeFirst();
    
            String[][] data = new String[rowCount][8];
            int i = 0;
            while (rs.next()) {
                data[i][0] = rs.getString("id");
                data[i][1] = rs.getString("name");
                data[i][2] = rs.getString("bus_no");
                data[i][3] = rs.getString("source");
                data[i][4] = rs.getString("destination");
                data[i][5] = rs.getString("date");
                data[i][6] = rs.getString("seat_no");
                data[i][7] = "₹" + rs.getString("price");
                i++;
            }
    
            JTable table = new JTable(data, columns);
            adminPanel.add(new JScrollPane(table), BorderLayout.CENTER);
    
            JButton refresh = new JButton("🔄 Refresh");
            refresh.addActionListener(ev -> {
                getContentPane().removeAll();
                showAdminPanel();
                revalidate();
                repaint();
            });
    
            adminPanel.add(refresh, BorderLayout.SOUTH);
            add(adminPanel);
    
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading admin data: " + e.getMessage());
        }
    }
    
    // 🔹 PDF GENERATION
    void generatePDF(String name, String busNo, String source, String destination, String date, String seatNo, double price) {
        try {
            String fileName = "Ticket_" + name + "_" + busNo + "_" + seatNo + ".pdf";
            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream(fileName));
            doc.open();
    
            com.itextpdf.text.Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
            com.itextpdf.text.Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 14);
            com.itextpdf.text.Font italicFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 12);
    
            doc.add(new Paragraph("🚌 Bus Reservation Ticket\n\n", titleFont));
            doc.add(new Paragraph("Passenger Name: " + name, normalFont));
            doc.add(new Paragraph("Bus No: " + busNo, normalFont));
            doc.add(new Paragraph("Source: " + source, normalFont));
            doc.add(new Paragraph("Destination: " + destination, normalFont));
            doc.add(new Paragraph("Date: " + date, normalFont));
            doc.add(new Paragraph("Seat No: " + seatNo, normalFont));
            doc.add(new Paragraph("Price: ₹" + price + "\n\n", normalFont));
            doc.add(new Paragraph("Thank you for traveling with us! 🙏", italicFont));
    
            doc.close();
            JOptionPane.showMessageDialog(this, "🎟 Ticket saved as PDF: " + fileName);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "PDF Error: " + e.getMessage());
        }
    }
    

    public static void main(String[] args) {
        new BusReservationSystem();
    }
}
