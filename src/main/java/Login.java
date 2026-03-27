import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class Login extends JFrame {

    private JTextField campoUsuario;
    private JPasswordField campoPassword;

    public Login() {
        setTitle("Login - AbarrotesApp");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panelIzquierdo = new JPanel();
        panelIzquierdo.setBackground(Color.DARK_GRAY);
        panelIzquierdo.setPreferredSize(new Dimension(400, 500));
        panelIzquierdo.setLayout(null);

        JLabel titulo = new JLabel("Inicio de sesión");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setBounds(110, 50, 200, 30);
        panelIzquierdo.add(titulo);

        JLabel subtitulo = new JLabel("AbarrotesApp");
        subtitulo.setForeground(Color.LIGHT_GRAY);
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitulo.setBounds(150, 90, 150, 20);
        panelIzquierdo.add(subtitulo);

        JLabel usuarioLbl = new JLabel("ID USUARIO");
        usuarioLbl.setForeground(Color.WHITE);
        usuarioLbl.setBounds(50, 140, 100, 20);
        panelIzquierdo.add(usuarioLbl);

        campoUsuario = new JTextField();
        campoUsuario.setBounds(50, 165, 300, 30);
        panelIzquierdo.add(campoUsuario);

        JLabel passLbl = new JLabel("CONTRASEÑA");
        passLbl.setForeground(Color.WHITE);
        passLbl.setBounds(50, 210, 100, 20);
        panelIzquierdo.add(passLbl);

        campoPassword = new JPasswordField();
        campoPassword.setBounds(50, 235, 300, 30);
        panelIzquierdo.add(campoPassword);

        JButton btnEntrar = new JButton("Ingresar");
        btnEntrar.setBounds(125, 290, 150, 40);
        btnEntrar.setBackground(Color.WHITE);
        btnEntrar.setFocusPainted(false);
        panelIzquierdo.add(btnEntrar);

        btnEntrar.addActionListener(e -> iniciarSesion());

        JPanel panelDerecho = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ImageIcon img = new ImageIcon("fondoo.jpg"); 
                g.drawImage(img.getImage(), 0, 0, getWidth(), getHeight(), this);
            }
        };
        panelDerecho.setPreferredSize(new Dimension(400, 500));
        panelDerecho.setLayout(null);

        JLabel logo = new JLabel(new ImageIcon("icono_carrito.png")); 
        logo.setBounds(125, 100, 150, 150);
        panelDerecho.add(logo);

       

        add(panelIzquierdo, BorderLayout.WEST);
        add(panelDerecho, BorderLayout.CENTER);
    }

    private void iniciarSesion() {
        String usuario = campoUsuario.getText();
        String pass = new String(campoPassword.getPassword());

        try (Connection conn = ConexionDB.getConnection()) {
            String sql = "SELECT tipo FROM usuarios WHERE nombre_usuario=? AND password=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, usuario);
            stmt.setString(2, pass);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String tipoUsuario = rs.getString("tipo");
                JOptionPane.showMessageDialog(this, "Bienvenido, " + usuario);
                dispose();
                new AbarrotesApp(this, tipoUsuario).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Credenciales incorrectas", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de conexión: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login().setVisible(true));
    }
}
