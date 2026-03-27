import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class VentanaProveedores extends JFrame {
    private JFrame menuPrincipal;
    private JTable tablaProveedores;
    private DefaultTableModel modelo;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField txtBuscar;

    public VentanaProveedores(JFrame menuPrincipal) {
        this.menuPrincipal = menuPrincipal;

        setTitle("Proveedores");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);

        // Panel menú lateral
        JPanel panelMenu = new JPanel();
        panelMenu.setLayout(null);
        panelMenu.setBackground(new Color(51, 55, 60)); // Gris oscuro
        panelMenu.setBounds(0, 0, 200, 600);
        add(panelMenu);

        JLabel lblApp = new JLabel("AbarrotesApp", SwingConstants.CENTER);
        lblApp.setFont(new Font("Arial", Font.BOLD, 16));
        lblApp.setForeground(Color.WHITE);
        lblApp.setBounds(20, 10, 160, 30);
        panelMenu.add(lblApp);

        Font botonFont = new Font("Arial", Font.BOLD, 13);

        JButton btnPuntoVenta = new JButton("Punto de venta");
        JButton btnInventario = new JButton("Inventario");
        JButton btnReportes = new JButton("Reportes");
        JButton btnProveedores = new JButton("Proveedores");
        JButton btnCerrarSesion = new JButton("Cerrar Sesión");

        JButton[] botones = {btnPuntoVenta, btnInventario, btnReportes, btnProveedores, btnCerrarSesion};
        int y = 60;
        for (JButton btn : botones) {
            btn.setBounds(30, y, 140, 30);
            btn.setBackground(Color.WHITE);
            btn.setFont(botonFont);
            panelMenu.add(btn);
            y += 50;
        }

        btnPuntoVenta.addActionListener(e -> {
            dispose();
            new VentanaPuntoVenta((AbarrotesApp) menuPrincipal).setVisible(true);
        });

        btnInventario.addActionListener(e -> {
            dispose();
            new VentanaInventario((AbarrotesApp) menuPrincipal).setVisible(true);
        });

        btnReportes.addActionListener(e -> {
            dispose();
            new VentanaReportes(menuPrincipal).setVisible(true);
        });

        btnCerrarSesion.setBounds(30, 510, 140, 30);
        btnCerrarSesion.addActionListener(e -> {
            dispose();
            menuPrincipal.setVisible(true);
        });

        // Campo búsqueda
        txtBuscar = new JTextField();
        txtBuscar.setBounds(220, 20, 500, 30);
        add(txtBuscar);

        // Tabla
        modelo = new DefaultTableModel();
        modelo.addColumn("ID");
        modelo.addColumn("Nombre Proveedor");
        modelo.addColumn("Nombre Contacto");
        modelo.addColumn("Teléfono");
        modelo.addColumn("Correo");
        modelo.addColumn("Dirección");

        tablaProveedores = new JTable(modelo);
        tablaProveedores.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sorter = new TableRowSorter<>(modelo);
        tablaProveedores.setRowSorter(sorter);

        JScrollPane scroll = new JScrollPane(tablaProveedores);
        scroll.setBounds(220, 70, 740, 350);
        add(scroll);

        // Botones de acción
        JButton btnAgregar = new JButton("Agregar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnEditar = new JButton("Editar");

        btnAgregar.setBounds(840, 430, 120, 30);
        btnEliminar.setBounds(840, 470, 120, 30);
        btnEditar.setBounds(840, 510, 120, 30);

        add(btnAgregar);
        add(btnEliminar);
        add(btnEditar);

        // Listeners
        btnAgregar.addActionListener(e -> agregarProveedor());
        btnEliminar.addActionListener(e -> eliminarProveedor());
        btnEditar.addActionListener(e -> editarProveedor());

        txtBuscar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filtrar();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filtrar();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filtrar();
            }
        });

        cargarProveedores();
    }

    private void cargarProveedores() {
        modelo.setRowCount(0);
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/abarrotes", "root", "2006");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM proveedoores")) {

            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("nombre_proveedor"),
                    rs.getString("nombre_contacto"),
                    rs.getString("telefono"),
                    rs.getString("correo"),
                    rs.getString("direccion")
                });
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar proveedores: " + ex.getMessage());
        }
    }

    private void agregarProveedor() {
        JTextField nombre = new JTextField();
        JTextField contacto = new JTextField();
        JTextField telefono = new JTextField();
        JTextField correo = new JTextField();
        JTextField direccion = new JTextField();

        Object[] campos = {
            "Nombre Proveedor:", nombre,
            "Nombre Contacto:", contacto,
            "Teléfono:", telefono,
            "Correo:", correo,
            "Dirección:", direccion
        };

        int opcion = JOptionPane.showConfirmDialog(this, campos, "Agregar Proveedor", JOptionPane.OK_CANCEL_OPTION);
        if (opcion == JOptionPane.OK_OPTION) {
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/abarrotes", "root", "2006")) {
                String sql = "INSERT INTO proveedoores (nombre_proveedor, nombre_contacto, telefono, correo, direccion) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, nombre.getText());
                ps.setString(2, contacto.getText());
                ps.setString(3, telefono.getText());
                ps.setString(4, correo.getText());
                ps.setString(5, direccion.getText());
                ps.executeUpdate();
                cargarProveedores();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error al agregar proveedor: " + ex.getMessage());
            }
        }
    }

    private void eliminarProveedor() {
        int fila = tablaProveedores.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un proveedor para eliminar.");
            return;
        }

        fila = tablaProveedores.convertRowIndexToModel(fila);
        int id = (int) modelo.getValueAt(fila, 0);

        int confirm = JOptionPane.showConfirmDialog(this, "¿Seguro que deseas eliminar este proveedor?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/abarrotes", "root", "2006")) {
                String sql = "DELETE FROM proveedoores WHERE id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, id);
                ps.executeUpdate();
                cargarProveedores();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar proveedor: " + ex.getMessage());
            }
        }
    }

    private void editarProveedor() {
        int fila = tablaProveedores.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un proveedor para editar.");
            return;
        }

        fila = tablaProveedores.convertRowIndexToModel(fila);
        int id = (int) modelo.getValueAt(fila, 0);
        JTextField nombre = new JTextField((String) modelo.getValueAt(fila, 1));
        JTextField contacto = new JTextField((String) modelo.getValueAt(fila, 2));
        JTextField telefono = new JTextField((String) modelo.getValueAt(fila, 3));
        JTextField correo = new JTextField((String) modelo.getValueAt(fila, 4));
        JTextField direccion = new JTextField((String) modelo.getValueAt(fila, 5));

        Object[] campos = {
            "Nombre Proveedor:", nombre,
            "Nombre Contacto:", contacto,
            "Teléfono:", telefono,
            "Correo:", correo,
            "Dirección:", direccion
        };

        int opcion = JOptionPane.showConfirmDialog(this, campos, "Editar Proveedor", JOptionPane.OK_CANCEL_OPTION);
        if (opcion == JOptionPane.OK_OPTION) {
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/abarrotes", "root", "2006")) {
                String sql = "UPDATE proveedoores SET nombre_proveedor=?, nombre_contacto=?, telefono=?, correo=?, direccion=? WHERE id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, nombre.getText());
                ps.setString(2, contacto.getText());
                ps.setString(3, telefono.getText());
                ps.setString(4, correo.getText());
                ps.setString(5, direccion.getText());
                ps.setInt(6, id);
                ps.executeUpdate();
                cargarProveedores();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error al editar proveedor: " + ex.getMessage());
            }
        }
    }

    private void filtrar() {
        String texto = txtBuscar.getText();
        if (texto.trim().length() == 0) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + texto));
        }
    }
}
