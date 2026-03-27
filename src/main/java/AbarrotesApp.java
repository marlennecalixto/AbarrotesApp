import javax.swing.*;
import java.awt.*;

public class AbarrotesApp extends JFrame {

    private JFrame ventanaLogin;
    private String tipoUsuario;

    public AbarrotesApp(JFrame login, String tipoUsuario) {
        this.ventanaLogin = login;
        this.tipoUsuario = tipoUsuario;

        abrirPuntoVenta(); // puedes cambiar a abrirInicio() si quieres mostrar solo el menú
    }

    private JButton crearBotonMenu(String texto, Runnable accion) {
        JButton btn = new JButton(texto);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(160, 30));
        btn.setBackground(Color.WHITE);
        btn.setForeground(Color.BLACK);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.addActionListener(e -> accion.run());
        return btn;
    }

    private void abrirInicio() {
        JOptionPane.showMessageDialog(null, "Estás en el menú principal.");
    }

    private void abrirPuntoVenta() {
        dispose();
        new VentanaPuntoVenta(this).setVisible(true);
    }

    private void abrirInventario() {
        dispose();
        new VentanaInventario(this).setVisible(true);
    }

    private void abrirReportes() {
        dispose();
        new VentanaReportes(this).setVisible(true);
    }

    private void abrirProveedores() {
        dispose();
        new VentanaProveedores(this).setVisible(true); 
    }

    private void cerrarSesion() {
        ventanaLogin.setVisible(true);
        dispose();
    }

    public JPanel crearMenuLateral() {
        JPanel menu = new JPanel();
        menu.setPreferredSize(new Dimension(200, getHeight()));
        menu.setBackground(new Color(55, 58, 60));
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));

        // Título
        JLabel titulo = new JLabel("AbarrotesApp");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        menu.add(Box.createVerticalStrut(20));
        menu.add(titulo);
        menu.add(Box.createVerticalStrut(20));

        // Botones
        if ("admin".equalsIgnoreCase(tipoUsuario)) {
            menu.add(crearBotonMenu("Punto de venta", this::abrirPuntoVenta));
            menu.add(Box.createVerticalStrut(10));
        }

        menu.add(crearBotonMenu("Inventario", this::abrirInventario));
        menu.add(Box.createVerticalStrut(10));
        menu.add(crearBotonMenu("Reportes", this::abrirReportes));
        menu.add(Box.createVerticalStrut(10));
        menu.add(crearBotonMenu("Proveedores", this::abrirProveedores));

        // Espaciador
        menu.add(Box.createVerticalGlue());

        // Botón cerrar sesión
        menu.add(Box.createVerticalStrut(10));
        menu.add(crearBotonMenu("Cerrar Sesión", this::cerrarSesion));
        menu.add(Box.createVerticalStrut(10));

        return menu;
    }
}
