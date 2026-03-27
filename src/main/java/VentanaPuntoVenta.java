import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class VentanaPuntoVenta extends JFrame {

    private AbarrotesApp menuPrincipal;
    private JTextField campoIdProducto;
    private JTextField campoCantidad;
    private JTextField campoPago;
    private JLabel labelCambio;
    private JTable tablaProductos;
    private JTable tablaVentas;
    private JTable tablaCarrito;
    private JTextField campoBusqueda;
    private TableRowSorter<DefaultTableModel> sorter;

    private DefaultTableModel modeloTabla;
    private DefaultTableModel modeloVentas;
    private DefaultTableModel modeloCarrito;

    private List<Integer> productosAgregados = new ArrayList<>();

    public VentanaPuntoVenta(AbarrotesApp menuPrincipal) {
        this.menuPrincipal = menuPrincipal;

        setTitle("Punto de Venta - AbarrotesApp");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Menú lateral
        add(menuPrincipal.crearMenuLateral(), BorderLayout.WEST);

        // Panel superior - búsqueda
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        campoBusqueda = new JTextField();
        campoBusqueda.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        campoBusqueda.setPreferredSize(new Dimension(200, 35));
        campoBusqueda.setToolTipText("Buscar producto");
        campoBusqueda.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aplicarFiltroNombre(); }
            @Override public void removeUpdate(DocumentEvent e) { aplicarFiltroNombre(); }
            @Override public void changedUpdate(DocumentEvent e) { aplicarFiltroNombre(); }
        });

        panelSuperior.add(new JLabel("🔍"), BorderLayout.WEST);
        panelSuperior.add(campoBusqueda, BorderLayout.CENTER);
        add(panelSuperior, BorderLayout.NORTH);

        // Panel central
        JPanel panelCentral = new JPanel(new GridLayout(1, 2, 10, 10));
        panelCentral.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelCentral.setBackground(Color.WHITE);

        // Panel izquierdo
        JPanel panelIzquierdo = new JPanel();
        panelIzquierdo.setLayout(new BoxLayout(panelIzquierdo, BoxLayout.Y_AXIS));
        panelIzquierdo.setBackground(Color.WHITE);

        JPanel formulario = new JPanel(new GridLayout(3, 2, 10, 10));
        formulario.setMaximumSize(new Dimension(400, 100));

        formulario.add(new JLabel("ID Producto:"));
        campoIdProducto = new JTextField();
        formulario.add(campoIdProducto);

        formulario.add(new JLabel("Cantidad:"));
        campoCantidad = new JTextField();
        formulario.add(campoCantidad);

        JButton btnAgregar = new JButton("Agregar al carrito");
        btnAgregar.addActionListener(e -> agregarAlCarrito());
        formulario.add(btnAgregar);

        panelIzquierdo.add(formulario);
        panelIzquierdo.add(Box.createVerticalStrut(10));

        String[] columnasCarrito = {"ID", "Nombre", "Cantidad", "Precio", "Subtotal"};
        modeloCarrito = new DefaultTableModel(columnasCarrito, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaCarrito = new JTable(modeloCarrito);
        JScrollPane scrollCarrito = new JScrollPane(tablaCarrito);
        scrollCarrito.setPreferredSize(new Dimension(400, 150));
        panelIzquierdo.add(scrollCarrito);

        panelIzquierdo.add(Box.createVerticalStrut(10));
        panelIzquierdo.add(new JLabel("Pago del cliente:"));
        campoPago = new JTextField();
        campoPago.setMaximumSize(new Dimension(200, 30));
        panelIzquierdo.add(campoPago);

        labelCambio = new JLabel("Cambio: $0.00");
        panelIzquierdo.add(labelCambio);

        JButton btnPagar = new JButton("Pagar");
        btnPagar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnPagar.setBackground(Color.WHITE);
        btnPagar.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnPagar.setFocusPainted(false);
        btnPagar.addActionListener(e -> pagar());
        panelIzquierdo.add(Box.createVerticalStrut(10));
        panelIzquierdo.add(btnPagar);

        // Panel derecho
        JPanel panelDerecho = new JPanel();
        panelDerecho.setLayout(new BoxLayout(panelDerecho, BoxLayout.Y_AXIS));
        panelDerecho.setBackground(Color.WHITE);

        String[] columnas = {"ID", "Nombre", "Precio", "Stock"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaProductos = new JTable(modeloTabla);
        sorter = new TableRowSorter<>(modeloTabla);
        tablaProductos.setRowSorter(sorter);
        JScrollPane scrollTabla = new JScrollPane(tablaProductos);
        scrollTabla.setPreferredSize(new Dimension(600, 150));
        panelDerecho.add(scrollTabla);

        panelDerecho.add(Box.createVerticalStrut(20));

        String[] columnasVentas = {"ID Venta", "Producto", "Cantidad", "Subtotal", "Total", "Usuario"};
        modeloVentas = new DefaultTableModel(columnasVentas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaVentas = new JTable(modeloVentas);
        JScrollPane scrollVentas = new JScrollPane(tablaVentas);
        scrollVentas.setPreferredSize(new Dimension(600, 200));
        panelDerecho.add(scrollVentas);

        panelCentral.add(panelIzquierdo);
        panelCentral.add(panelDerecho);
        add(panelCentral, BorderLayout.CENTER);

        cargarProductosEnStock();
    }

    private void aplicarFiltroNombre() {
        if (sorter == null) return;
        String texto = campoBusqueda.getText();
        if (texto == null || texto.trim().isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(texto.trim()), 1));
        }
    }

    private void agregarAlCarrito() {
        try {
            int idProducto = Integer.parseInt(campoIdProducto.getText());
            int cantidad = Integer.parseInt(campoCantidad.getText());

            try (Connection conn = ConexionDB.getConnection()) {
                String sql = "SELECT * FROM productos WHERE id = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, idProducto);
                ResultSet rs = stmt.executeQuery();

                if (!rs.next()) {
                    JOptionPane.showMessageDialog(this, "Producto no encontrado.");
                    return;
                }

                String nombre = rs.getString("nombre");
                double precio = rs.getDouble("precio");
                int stock = rs.getInt("stock");

                if (cantidad > stock) {
                    JOptionPane.showMessageDialog(this, "No hay suficiente stock disponible.");
                    return;
                }

                double subtotal = cantidad * precio;
                modeloCarrito.addRow(new Object[]{idProducto, nombre, cantidad, precio, subtotal});

                campoIdProducto.setText("");
                campoCantidad.setText("");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void pagar() {
        try {
            double pagoCliente = Double.parseDouble(campoPago.getText());
            double total = 0.0;
            for (int i = 0; i < modeloCarrito.getRowCount(); i++) {
                total += (double) modeloCarrito.getValueAt(i, 4);
            }

            if (pagoCliente < total) {
                JOptionPane.showMessageDialog(this, "El pago no es suficiente.");
                return;
            }

            try (Connection conn = ConexionDB.getConnection()) {
                String sqlVenta = "INSERT INTO ventas (total, usuario) VALUES (?, ?)";
                PreparedStatement stmtVenta = conn.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS);
                stmtVenta.setDouble(1, total);
                stmtVenta.setString(2, "cajero");
                stmtVenta.executeUpdate();

                ResultSet rsVenta = stmtVenta.getGeneratedKeys();
                rsVenta.next();
                int idVenta = rsVenta.getInt(1);

                for (int i = 0; i < modeloCarrito.getRowCount(); i++) {
                    int idProducto = (int) modeloCarrito.getValueAt(i, 0);
                    int cantidad = (int) modeloCarrito.getValueAt(i, 2);
                    double subtotal = (double) modeloCarrito.getValueAt(i, 4);
                    String nombre = (String) modeloCarrito.getValueAt(i, 1);

                    String sqlDetalle = "INSERT INTO detalle_ventas (id_venta, id_producto, cantidad, subtotal) VALUES (?, ?, ?, ?)";
                    PreparedStatement stmtDetalle = conn.prepareStatement(sqlDetalle);
                    stmtDetalle.setInt(1, idVenta);
                    stmtDetalle.setInt(2, idProducto);
                    stmtDetalle.setInt(3, cantidad);
                    stmtDetalle.setDouble(4, subtotal);
                    stmtDetalle.executeUpdate();

                    String sqlUpdate = "UPDATE productos SET stock = stock - ? WHERE id = ?";
                    PreparedStatement stmtStock = conn.prepareStatement(sqlUpdate);
                    stmtStock.setInt(1, cantidad);
                    stmtStock.setInt(2, idProducto);
                    stmtStock.executeUpdate();

                    modeloVentas.addRow(new Object[]{
                        idVenta, nombre, cantidad, subtotal, total, "cajero"
                    });
                }

                double cambio = pagoCliente - total;
                labelCambio.setText(String.format("Cambio: $%.2f", cambio));
                JOptionPane.showMessageDialog(this, "Venta realizada con éxito.");
                modeloCarrito.setRowCount(0);
                campoPago.setText("");
                cargarProductosEnStock();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al procesar el pago: " + ex.getMessage());
        }
    }

    private void cargarProductosEnStock() {
        try (Connection conn = ConexionDB.getConnection()) {
            modeloTabla.setRowCount(0);
            String sql = "SELECT id, nombre, precio, stock FROM productos";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                modeloTabla.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getDouble("precio"),
                    rs.getInt("stock")
                });
            }

            aplicarFiltroNombre();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar productos: " + e.getMessage());
        }
    }
}