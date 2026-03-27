import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class VentanaInventario extends JFrame {

    private JPanel panelProductos;
    private JTextField campoBuscar;
    private AbarrotesApp menuPrincipal; // Referencia al menú principal

    public VentanaInventario(AbarrotesApp menuPrincipal) {
        this(); // Llama al constructor base
        this.menuPrincipal = menuPrincipal;
    }

    public VentanaInventario() {
        setTitle("Inventario - AbarrotesApp");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panel izquierdo (menú lateral)
        JPanel menu = new JPanel();
        menu.setPreferredSize(new Dimension(200, getHeight()));
        menu.setBackground(new Color(60, 63, 65));
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("AbarrotesApp", JLabel.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titulo.setForeground(Color.WHITE);
        titulo.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        menu.add(titulo);

        menu.add(crearBotonMenu("Punto de venta", () -> {
            dispose();
            if (menuPrincipal != null) {
                new VentanaPuntoVenta(menuPrincipal).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Referencia a menú principal no establecida.");
            }
        }));

        menu.add(Box.createVerticalStrut(10));
        menu.add(crearBotonMenu("Inventario", () -> JOptionPane.showMessageDialog(this, "Ya estás en Inventario.")));
        menu.add(Box.createVerticalStrut(10));
        menu.add(crearBotonMenu("Reportes", () -> JOptionPane.showMessageDialog(this, "Ir a reportes.")));
        menu.add(Box.createVerticalStrut(10));
        menu.add(crearBotonMenu("Proveedores", () -> JOptionPane.showMessageDialog(this, "Ir a proveedores.")));
        menu.add(Box.createVerticalGlue());

        JButton cerrarSesion = new JButton("Cerrar Sesión");
        cerrarSesion.setMaximumSize(new Dimension(180, 35));
        cerrarSesion.setAlignmentX(Component.CENTER_ALIGNMENT);
        cerrarSesion.setBackground(Color.WHITE);
        cerrarSesion.addActionListener(e -> {
            dispose();
            JOptionPane.showMessageDialog(this, "Sesión cerrada");
        });
        menu.add(cerrarSesion);
        menu.add(Box.createVerticalStrut(20));

        add(menu, BorderLayout.WEST);

        // Panel superior (buscador)
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        campoBuscar = new JTextField();
        campoBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        campoBuscar.setPreferredSize(new Dimension(200, 35));
        campoBuscar.setToolTipText("Buscar producto");

        campoBuscar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                cargarProductos();
            }
        });

        panelSuperior.add(new JLabel("🔍"), BorderLayout.WEST);
        panelSuperior.add(campoBuscar, BorderLayout.CENTER);
        add(panelSuperior, BorderLayout.NORTH);

        // Panel derecho (acciones)
        JPanel panelDerecho = new JPanel();
        panelDerecho.setPreferredSize(new Dimension(200, getHeight()));
        panelDerecho.setBackground(new Color(50, 50, 50));
        panelDerecho.setLayout(new BoxLayout(panelDerecho, BoxLayout.Y_AXIS));

        panelDerecho.add(Box.createVerticalStrut(100));
        panelDerecho.add(crearBotonAccion("Agregar Producto", e -> agregarProducto()));
        panelDerecho.add(Box.createVerticalStrut(20));
        panelDerecho.add(crearBotonAccion("Eliminar Producto", e -> eliminarProducto()));
        panelDerecho.add(Box.createVerticalStrut(20));
        panelDerecho.add(crearBotonAccion("Editar Producto", e -> editarProducto()));
        add(panelDerecho, BorderLayout.EAST);

        // Panel central (productos)
        panelProductos = new JPanel(new GridLayout(0, 3, 20, 20));
        panelProductos.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelProductos.setBackground(new Color(240, 240, 240));

        JScrollPane scroll = new JScrollPane(panelProductos);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);

        cargarProductos();
    }

    private void cargarProductos() {
        panelProductos.removeAll();
        try (Connection conn = ConexionDB.getConnection()) {
            String sql = "SELECT * FROM productos WHERE nombre LIKE ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, "%" + campoBuscar.getText().trim() + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                double precio = rs.getDouble("precio");
                int stock = rs.getInt("stock");

                JPanel card = new JPanel();
                card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(200, 200, 200)),
                        BorderFactory.createEmptyBorder(10, 10, 10, 10)));
                card.setBackground(Color.WHITE);

                JLabel nombreLbl = new JLabel("" + nombre);
                nombreLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));

                JLabel precioLbl = new JLabel("Precio: $" + precio);
                precioLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));

                JLabel stockLbl = new JLabel("Existencia: " + stock + " unidades");
                stockLbl.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                stockLbl.setForeground(new Color(100, 100, 100));

                card.add(nombreLbl);
                card.add(precioLbl);
                card.add(stockLbl);

                panelProductos.add(card);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar productos: " + e.getMessage());
        }
        panelProductos.revalidate();
        panelProductos.repaint();
    }

    private JButton crearBotonMenu(String texto, Runnable accion) {
        JButton btn = new JButton(texto);
        btn.setMaximumSize(new Dimension(180, 35));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setBackground(Color.WHITE);
        btn.addActionListener(e -> accion.run());
        return btn;
    }

    private JButton crearBotonAccion(String texto, ActionListener accion) {
        JButton btn = new JButton(texto);
        btn.setMaximumSize(new Dimension(160, 40));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.addActionListener(accion);
        return btn;
    }

    private void agregarProducto() {
        JTextField nombre = new JTextField();
        JTextField precio = new JTextField();
        JTextField stock = new JTextField();

        Object[] mensaje = {
                "Nombre:", nombre,
                "Precio:", precio,
                "Stock:", stock
        };

        int opcion = JOptionPane.showConfirmDialog(this, mensaje, "Agregar Producto", JOptionPane.OK_CANCEL_OPTION);
        if (opcion == JOptionPane.OK_OPTION) {
            try (Connection conn = ConexionDB.getConnection()) {
                String sql = "INSERT INTO productos(nombre, precio, stock) VALUES (?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, nombre.getText());
                stmt.setDouble(2, Double.parseDouble(precio.getText()));
                stmt.setInt(3, Integer.parseInt(stock.getText()));
                stmt.executeUpdate();
                cargarProductos();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al agregar producto: " + ex.getMessage());
            }
        }
    }

    private void eliminarProducto() {
        String idStr = JOptionPane.showInputDialog(this, "Ingrese el ID del producto:");
        if (idStr == null) return;

        try {
            int id = Integer.parseInt(idStr);
            try (Connection conn = ConexionDB.getConnection()) {
                String sqlSelect = "SELECT stock FROM productos WHERE id=?";
                PreparedStatement stmtSelect = conn.prepareStatement(sqlSelect);
                stmtSelect.setInt(1, id);
                ResultSet rs = stmtSelect.executeQuery();

                if (rs.next()) {
                    int stockActual = rs.getInt("stock");

                    String unidadesStr = JOptionPane.showInputDialog(this, "Unidades a eliminar (Stock actual: " + stockActual + "):");
                    if (unidadesStr == null) return;

                    int unidadesEliminar = Integer.parseInt(unidadesStr);

                    if (unidadesEliminar <= 0) {
                        JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor a 0.");
                        return;
                    }

                    if (unidadesEliminar > stockActual) {
                        JOptionPane.showMessageDialog(this, "No puedes eliminar más unidades de las que hay en stock.");
                        return;
                    }

                    int nuevoStock = stockActual - unidadesEliminar;

                    String sqlUpdate = "UPDATE productos SET stock=? WHERE id=?";
                    PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
                    stmtUpdate.setInt(1, nuevoStock);
                    stmtUpdate.setInt(2, id);
                    stmtUpdate.executeUpdate();

                    JOptionPane.showMessageDialog(this, "Stock actualizado correctamente.");
                    cargarProductos();

                } else {
                    JOptionPane.showMessageDialog(this, "No se encontró producto con ese ID.");
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void editarProducto() {
        String idStr = JOptionPane.showInputDialog(this, "Ingrese el ID del producto a editar:");
        if (idStr == null) return;

        try {
            int id = Integer.parseInt(idStr);
            try (Connection conn = ConexionDB.getConnection()) {
                String sql = "SELECT * FROM productos WHERE id=?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, id);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    JTextField nombre = new JTextField(rs.getString("nombre"));
                    JTextField precio = new JTextField(String.valueOf(rs.getDouble("precio")));
                    JTextField stock = new JTextField(String.valueOf(rs.getInt("stock")));

                    Object[] mensaje = {
                            "Nombre:", nombre,
                            "Precio:", precio,
                            "Stock:", stock
                    };

                    int opcion = JOptionPane.showConfirmDialog(this, mensaje, "Editar Producto", JOptionPane.OK_CANCEL_OPTION);
                    if (opcion == JOptionPane.OK_OPTION) {
                        String updateSql = "UPDATE productos SET nombre=?, precio=?, stock=? WHERE id=?";
                        PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                        updateStmt.setString(1, nombre.getText());
                        updateStmt.setDouble(2, Double.parseDouble(precio.getText()));
                        updateStmt.setInt(3, Integer.parseInt(stock.getText()));
                        updateStmt.setInt(4, id);
                        updateStmt.executeUpdate();
                        cargarProductos();
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Producto no encontrado.");
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al editar: " + ex.getMessage());
        }
    }
}
