import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginPage extends JFrame implements ActionListener {
    JTextField tfUser;
    JPasswordField tfPass;
    JButton btnLogin;

    LoginPage() {
        setTitle("Login - Bus Reservation System");
        setSize(350, 200);
        setLayout(new GridLayout(3, 2, 10, 10));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        add(new JLabel("Username:"));
        tfUser = new JTextField();
        add(tfUser);

        add(new JLabel("Password:"));
        tfPass = new JPasswordField();
        add(tfPass);

        btnLogin = new JButton("Login");
        btnLogin.addActionListener(this);
        add(new JLabel(""));
        add(btnLogin);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        String user = tfUser.getText();
        String pass = new String(tfPass.getPassword());

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT role FROM users WHERE username=? AND password=?");
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");
                JOptionPane.showMessageDialog(this, "✅ Login Successful as " + role);

                dispose();
                if (role.equals("admin"))
                    new AdminDashboard();
                else
                    new BookingPage();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Invalid username or password!");
            }

            con.close();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new LoginPage();
    }
}
