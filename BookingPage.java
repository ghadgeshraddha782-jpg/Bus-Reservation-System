import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class BookingPage extends JFrame {

    JTextField tfName, tfBusNo, tfSource, tfDestination, tfDate, tfSeatNo;
    JButton btnBook;

    BookingPage() {

        setTitle("Bus Ticket Booking");
        setSize(450, 400);
        setLayout(new GridLayout(7, 2, 10, 10));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        add(new JLabel("Passenger Name:"));
        tfName = new JTextField();
        add(tfName);

        add(new JLabel("Bus No:"));
        tfBusNo = new JTextField();
        add(tfBusNo);

        add(new JLabel("Source:"));
        tfSource = new JTextField();
        add(tfSource);

        add(new JLabel("Destination:"));
        tfDestination = new JTextField();
        add(tfDestination);

        add(new JLabel("Date:"));
        tfDate = new JTextField();
        add(tfDate);

        add(new JLabel("Seat No:"));
        tfSeatNo = new JTextField();
        add(tfSeatNo);

        btnBook = new JButton("Book Ticket");
        btnBook.addActionListener(e -> bookTicket());

        add(new JLabel(""));
        add(btnBook);

        setVisible(true);
    }

    private void bookTicket() {

        String name = tfName.getText();
        String busNo = tfBusNo.getText();
        String source = tfSource.getText();
        String destination = tfDestination.getText();
        String date = tfDate.getText();
        String seatNo = tfSeatNo.getText();

        if (name.isEmpty() || busNo.isEmpty() ||
            source.isEmpty() || destination.isEmpty() ||
            date.isEmpty() || seatNo.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please fill all fields!"
            );
            return;
        }

        String sql =
            "INSERT INTO bookings(name, bus_no, source, destination, date, seat_no) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, busNo);
            ps.setString(3, source);
            ps.setString(4, destination);
            ps.setString(5, date);
            ps.setString(6, seatNo);

            int result = ps.executeUpdate();

            if (result > 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "✅ Ticket Booked Successfully!"
                );

                clearFields();
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "❌ Booking Error: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void clearFields() {
        tfName.setText("");
        tfBusNo.setText("");
        tfSource.setText("");
        tfDestination.setText("");
        tfDate.setText("");
        tfSeatNo.setText("");
    }
}