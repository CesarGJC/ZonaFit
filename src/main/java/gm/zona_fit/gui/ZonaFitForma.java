package gm.zona_fit.gui;

import gm.zona_fit.modelo.Cliente;
import gm.zona_fit.servicio.ClienteServicio;
import gm.zona_fit.servicio.IClienteServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.*;

//@Component
public class ZonaFitForma extends JFrame{
    private JPanel panelPrincipal;
    private JTable clientesTabla;
    private JTextField nombreTxt;
    private JTextField apellidosTxt;
    private JTextField membresiaTxt;
    private JButton guardarButton;
    private JButton eliminarButton;
    private JButton limpiarButton;
    IClienteServicio clienteServicio;
    private DefaultTableModel tablaModeloCliente;
    private Integer idCliente;

    //@Autowired
    public ZonaFitForma(ClienteServicio clienteServicio){
        this.clienteServicio = clienteServicio;
        iniciarForma();

        guardarButton.addActionListener(e-> guardarCliente());
        clientesTabla.addComponentListener(new ComponentAdapter() {
        });
        clientesTabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                cargarClienteSeleccionado();
            }
        });
        eliminarButton.addActionListener(e -> eliminarCliente());
        limpiarButton.addActionListener(e -> limpiarFormulario());
    }

    private void eliminarCliente() {
        var renglon = clientesTabla.getSelectedRow();
        if(renglon != -1){//-1 Significa que no selecciono ningun registro
            var idCliente = Integer.parseInt(clientesTabla.getValueAt(renglon, 0).toString());
            var nombre = nombreTxt.getText();
            var apellido = apellidosTxt.getText();
            var membresia = Integer.parseInt(membresiaTxt.getText());
            var cliente = new Cliente(idCliente,nombre,apellido,membresia);
            this.clienteServicio.eliminarCliente(cliente);
            mostrarMensaje("Cliente Eliminado correctamente!");
            limpiarFormulario();
            listarClientes();
        }else
            mostrarMensaje("Debe seleccionar un Cliente a Eliminar");
    }

    private void iniciarForma(){
        setContentPane(panelPrincipal);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900,700);
        setLocationRelativeTo(null);//Centrar Ventana
    }

    private void createUIComponents() {
//        this.tablaModeloCliente = new DefaultTableModel(0,4);
// Evitamos editar directamente desde la tabla
        this.tablaModeloCliente = new DefaultTableModel(0,4){
          @Override
          public boolean isCellEditable(int row, int column) {
              return false;
          }
        };
        String[] cabeceros={"id","Nombre","Apellidos","Menbresia"};
        this.tablaModeloCliente.setColumnIdentifiers(cabeceros);
        this.clientesTabla = new JTable(tablaModeloCliente);
        //Cargar Datos a la tabla
        //Restringimos la seleccion de la tabla a un solo registro
        this.clientesTabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listarClientes();
    }

    private void listarClientes() {
        this.tablaModeloCliente.setRowCount(0);
        var clientes = this.clienteServicio.listarClientes();
        clientes.forEach(cliente -> {
            Object[] renglonCliente={
                    cliente.getId(),
                    cliente.getNombre(),
                    cliente.getApellido(),
                    cliente.getMembresia()
            };
            this.tablaModeloCliente.addRow(renglonCliente);
        });
    }

    private void guardarCliente() {
        if(nombreTxt.getText().equals("")){
            mostrarMensaje("Proporciona un Nombre");
            nombreTxt.requestFocusInWindow();
            return;
        }
        if(apellidosTxt.getText().equals("")){
            mostrarMensaje("Proporciona un Apellido");
            apellidosTxt.requestFocusInWindow();
        }
        if(membresiaTxt.getText().equals("")){
            mostrarMensaje("Proporciona un Membresia");
            membresiaTxt.requestFocusInWindow();
        }
        //Recuperamos los valores del formulario
        var nombre = nombreTxt.getText();
        var apellido = apellidosTxt.getText();
        var membresia = Integer.parseInt(membresiaTxt.getText());
        var cliente = new Cliente(this.idCliente, nombre, apellido, membresia);
        this.clienteServicio.guardarCliente(cliente);//Insertar el Cliente
        if(idCliente == null)
            mostrarMensaje("Se agrego Correctamente");
        else
            mostrarMensaje("Se Actualizo Correctamente");
        limpiarFormulario();
        listarClientes();
    }

    private void cargarClienteSeleccionado(){
        var renglon = clientesTabla.getSelectedRow();
        if(renglon != -1){//-1 Significa que no selecciono ningun registro
            var id = clientesTabla.getModel().getValueAt(renglon,0).toString();
            this.idCliente=Integer.parseInt(id);
            var nombre = clientesTabla.getModel().getValueAt(renglon,1).toString();
            this.nombreTxt.setText(nombre);
            var apellido = clientesTabla.getModel().getValueAt(renglon,2).toString();
            this.apellidosTxt.setText(apellido);
            var membresia = clientesTabla.getModel().getValueAt(renglon,3).toString();
            this.membresiaTxt.setText(membresia);
        }
    }

    private void limpiarFormulario() {
        nombreTxt.setText("");
        apellidosTxt.setText("");
        membresiaTxt.setText("");
        //Limpiar Id del Cliente seleccionado
        this.idCliente= null;
        //Deselccionamos el registro seleccionado de la tabla
        this.clientesTabla.getSelectionModel().clearSelection();
    }

    private void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

}
