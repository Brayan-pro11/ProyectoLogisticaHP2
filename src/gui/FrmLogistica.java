package gui;

import models.*;
import services.GestorEnvios;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.awt.Image;

public class FrmLogistica extends JFrame {
    private JTextField txtNumero, txtCliente, txtPeso, txtDistancia;
    private JComboBox<String> cmbTipoEnvio;
    private JTable tblEnvios;
    private DefaultTableModel modeloTabla;

    private GestorEnvios gestor;

    public FrmLogistica() {
        setTitle("Operador Logístico");
        setSize(750, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        gestor = new GestorEnvios();

        setLayout(new BorderLayout()); 

        JPanel pnlSuperior = new JPanel();
        pnlSuperior.setLayout(new BoxLayout(pnlSuperior, BoxLayout.Y_AXIS));

        JPanel pnlIconos = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        ImageIcon iconoPlus = new ImageIcon(getClass().getResource("/images/plus.png"));
        Image imagenPlus = iconoPlus.getImage().getScaledInstance(85, 85, Image.SCALE_SMOOTH);
        JButton btnAgregarIcono = new JButton(new ImageIcon(imagenPlus));

        ImageIcon iconoMinus = new ImageIcon(getClass().getResource("/images/minus.png"));
        Image imagenMinus = iconoMinus.getImage().getScaledInstance(85, 85, Image.SCALE_SMOOTH);
        JButton btnEliminarIcono = new JButton(new ImageIcon(imagenMinus));

        pnlIconos.add(btnAgregarIcono);
        pnlIconos.add(btnEliminarIcono);

        JPanel pnlFormulario = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNumero = new JTextField(15);
        txtCliente = new JTextField(15);
        txtPeso = new JTextField(15);
        txtDistancia = new JTextField(15);
        cmbTipoEnvio = new JComboBox<>(new String[]{"Terrestre", "Aéreo", "Maritimo"});

        gbc.gridx = 0; gbc.gridy = 0; pnlFormulario.add(new JLabel("Número"), gbc);
        gbc.gridx = 1; pnlFormulario.add(txtNumero, gbc);
        gbc.gridx = 2; gbc.insets = new Insets(5, 40, 5, 10); pnlFormulario.add(new JLabel("Tipo"), gbc);
        gbc.gridx = 3; gbc.insets = new Insets(5, 10, 5, 10); pnlFormulario.add(cmbTipoEnvio, gbc);

        gbc.gridx = 0; gbc.gridy = 1; pnlFormulario.add(new JLabel("Cliente"), gbc);
        gbc.gridx = 1; pnlFormulario.add(txtCliente, gbc);
        gbc.gridx = 2; gbc.insets = new Insets(5, 40, 5, 10); pnlFormulario.add(new JLabel("Distancia en Km"), gbc);
        gbc.gridx = 3; gbc.insets = new Insets(5, 10, 5, 10); pnlFormulario.add(txtDistancia, gbc);

        gbc.gridx = 0; gbc.gridy = 2; pnlFormulario.add(new JLabel("Peso"), gbc);
        gbc.gridx = 1; pnlFormulario.add(txtPeso, gbc);

        JPanel pnlFormularioBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnGuardar = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");
        pnlFormularioBotones.add(btnGuardar);
        pnlFormularioBotones.add(btnCancelar);

        gbc.gridx = 2; gbc.gridy = 2; gbc.gridwidth = 2; pnlFormulario.add(pnlFormularioBotones, gbc);

        pnlSuperior.add(pnlIconos);
        pnlSuperior.add(pnlFormulario);

        modeloTabla = new DefaultTableModel(new Object[]{"Tipo", "Código", "Cliente", "Peso", "Distancia", "Costo"}, 0);
        tblEnvios = new JTable(modeloTabla);
        tblEnvios.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll = new JScrollPane(tblEnvios);

        btnGuardar.addActionListener(e -> guardarEnvio());
        btnAgregarIcono.addActionListener(e -> guardarEnvio());
        btnEliminarIcono.addActionListener(e -> eliminarEnvio());

        add(pnlSuperior, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        cargarYActualizarTabla();
    }

    private void cargarYActualizarTabla() {
        modeloTabla.setRowCount(0);
        for (Envio envio : gestor.getEnvios()) {
            modeloTabla.addRow(new Object[]{
                envio.getTipo(),
                envio.getCodigo(),
                envio.getCliente(),
                envio.getPeso(),
                envio.getDistancia(),
                String.format("%.2f", envio.calcularTarifa())
            });
        }
    }
    
    private void guardarEnvio() {
        String codigoTexto = txtNumero.getText().trim();
        if (!codigoTexto.chars().allMatch(Character::isDigit)) {
            JOptionPane.showMessageDialog(this, "El código debe ser un número entero positivo.");
            return;
        }

        int codigo = Integer.parseInt(codigoTexto);
        String cliente = txtCliente.getText().trim();

        double peso, distancia;
        try {
            peso = Double.parseDouble(txtPeso.getText().trim().replace(",", "."));
            distancia = Double.parseDouble(txtDistancia.getText().trim().replace(",", "."));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Peso y distancia deben ser números válidos.");
            return;
        }

        String tipo = (String) cmbTipoEnvio.getSelectedItem();
        Envio envio = switch (tipo) {
            case "Terrestre" -> new Terrestre(codigo, cliente, peso, distancia);
            case "Aéreo" -> new Aereo(codigo, cliente, peso, distancia);
            case "Maritimo" -> new Maritimo(codigo, cliente, peso, distancia);
            default -> null;
        };

        if (envio != null) {
            gestor.agregarEnvio(envio);
            modeloTabla.addRow(new Object[]{
                envio.getTipo(),
                envio.getCodigo(),
                envio.getCliente(),
                envio.getPeso(),
                envio.getDistancia(),
                String.format("%.2f", envio.calcularTarifa())
            });
        }

        txtNumero.setText("");
        txtCliente.setText("");
        txtPeso.setText("");
        txtDistancia.setText("");
    }

    private void eliminarEnvio() {
        int fila = tblEnvios.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una fila para eliminar.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar el envío seleccionado?");
        if (confirm == JOptionPane.YES_OPTION) {
            gestor.eliminarEnvio(fila);
            modeloTabla.removeRow(fila);
        }
    }
}