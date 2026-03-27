import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class VentanaReportes extends JFrame {
    private JFrame ventanaLogin;

    public VentanaReportes(JFrame login) {
        this.ventanaLogin = login;
        setTitle("Reporte");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setLayout(null);

        // Panel menú lateral adaptado al diseño de la imagen
        JPanel panelMenu = new JPanel();
        panelMenu.setBackground(new Color(56, 58, 59)); // gris oscuro
        panelMenu.setBounds(0, 0, 200, getHeight());
        panelMenu.setLayout(null);
        add(panelMenu);

        JLabel lblTitulo = new JLabel("AbarrotesApp", SwingConstants.CENTER);
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setBounds(10, 20, 180, 30);
        panelMenu.add(lblTitulo);

        String[] opciones = {"Punto de venta", "Inventario", "Reportes", "Proveedores"};
        int y = 70;
        for (String texto : opciones) {
            JButton boton = new JButton(texto);
            boton.setBounds(20, y, 160, 30);
            boton.setBackground(Color.WHITE);
            boton.setForeground(Color.BLACK);
            boton.setFont(new Font("Arial", Font.BOLD, 12));
            panelMenu.add(boton);
            y += 50;
        }

        JButton btnCerrarSesion = new JButton("Cerrar Sesión");
        btnCerrarSesion.setBounds(20, 500, 160, 30);
        btnCerrarSesion.setBackground(Color.WHITE);
        btnCerrarSesion.setFont(new Font("Arial", Font.BOLD, 12));
        btnCerrarSesion.addActionListener(e -> {
            ventanaLogin.setVisible(true);
            dispose();
        });
        panelMenu.add(btnCerrarSesion);

        // Panel principal
        JPanel panelPrincipal = new JPanel();
        panelPrincipal.setBounds(200, 0, 800, 600);
        panelPrincipal.setLayout(null);
        panelPrincipal.setBackground(new Color(245, 245, 245));
        add(panelPrincipal);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBounds(20, 20, 760, 40);
        tabs.addTab("Reporte", null);
        tabs.addTab("Historial", null);
        panelPrincipal.add(tabs);

        JPanel panelResumen = new JPanel();
        panelResumen.setLayout(null);
        panelResumen.setBounds(20, 70, 760, 50);
        panelResumen.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        JLabel lblResumen = new JLabel("\uD83C\uDF10  RESUMEN GLOBAL");
        lblResumen.setBounds(10, 10, 300, 30);
        panelResumen.add(lblResumen);
        panelPrincipal.add(panelResumen);

        JPanel panelFechas = new JPanel();
        panelFechas.setLayout(null);
        panelFechas.setBounds(20, 130, 760, 50);
        panelFechas.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        panelPrincipal.add(panelFechas);

        JLabel lblFechaInicio = new JLabel("Fecha Inicial");
        lblFechaInicio.setBounds(10, 10, 100, 30);
        panelFechas.add(lblFechaInicio);

        JFormattedTextField txtFechaInicio = new JFormattedTextField("2025-07-10");
        txtFechaInicio.setBounds(100, 10, 100, 30);
        panelFechas.add(txtFechaInicio);

        JLabel iconCalendario1 = new JLabel("\uD83D\uDCC5");
        iconCalendario1.setBounds(205, 10, 30, 30);
        panelFechas.add(iconCalendario1);

        JLabel lblFechaFinal = new JLabel("Fecha Final");
        lblFechaFinal.setBounds(260, 10, 100, 30);
        panelFechas.add(lblFechaFinal);

        JFormattedTextField txtFechaFinal = new JFormattedTextField("2025-08-10");
        txtFechaFinal.setBounds(350, 10, 100, 30);
        panelFechas.add(txtFechaFinal);

        JLabel iconCalendario2 = new JLabel("\uD83D\uDCC5");
        iconCalendario2.setBounds(455, 10, 30, 30);
        panelFechas.add(iconCalendario2);

        JButton btnGenerarReporte = new JButton("Generar Reporte");
        btnGenerarReporte.setBounds(520, 10, 180, 30);
        panelFechas.add(btnGenerarReporte);

        JLabel lblTotalVentas = new JLabel("Total Vendido: $0.00");
        lblTotalVentas.setBounds(20, 540, 200, 20);
        panelPrincipal.add(lblTotalVentas);

        JLabel lblArticulosVendidos = new JLabel("Art\u00EDculos Vendidos: 0");
        lblArticulosVendidos.setBounds(240, 540, 200, 20);
        panelPrincipal.add(lblArticulosVendidos);

        JTable tablaHistorial = new JTable();
        JScrollPane scrollHistorial = new JScrollPane(tablaHistorial);
        scrollHistorial.setBounds(20, 190, 760, 340);
        panelPrincipal.add(scrollHistorial);

        btnGenerarReporte.addActionListener(e -> {
            String fechaInicio = txtFechaInicio.getText();
            String fechaFinal = txtFechaFinal.getText();
            generarReporte(fechaInicio, fechaFinal, tablaHistorial, lblTotalVentas, lblArticulosVendidos);
        });
    }

    private void generarReporte(String fechaInicio, String fechaFinal, JTable tablaHistorial, JLabel totalVentas, JLabel totalArticulos) {
        try (Connection conn = ConexionDB.getConnection()) {
            DefaultTableModel modelo = new DefaultTableModel(
                new String[]{"Fecha", "Producto", "Cantidad", "Subtotal", "Total", "Usuario"}, 0
            );
            tablaHistorial.setModel(modelo);

            String sql = """
                SELECT v.fecha, p.nombre, dv.cantidad, dv.subtotal, v.total, v.usuario
                FROM ventas v
                JOIN detalle_ventas dv ON v.id = dv.id_venta
                JOIN productos p ON dv.id_producto = p.id
                WHERE DATE(v.fecha) BETWEEN ? AND ?
                ORDER BY v.fecha DESC
            """;

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, fechaInicio);
            stmt.setString(2, fechaFinal);
            ResultSet rs = stmt.executeQuery();

            double sumaTotal = 0;
            int sumaArticulos = 0;

            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getTimestamp("fecha"),
                    rs.getString("nombre"),
                    rs.getInt("cantidad"),
                    rs.getDouble("subtotal"),
                    rs.getDouble("total"),
                    rs.getString("usuario")
                });

                sumaTotal += rs.getDouble("subtotal");
                sumaArticulos += rs.getInt("cantidad");
            }

            totalVentas.setText("Total Vendido: $" + String.format("%.2f", sumaTotal));
            totalArticulos.setText("Art\u00EDculos Vendidos: " + sumaArticulos);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al generar el reporte: " + ex.getMessage());
        }
    }
}