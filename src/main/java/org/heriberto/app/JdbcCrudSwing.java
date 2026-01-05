package org.heriberto.app;

import org.heriberto.app.implementations.ProductRepository;
import org.heriberto.app.models.Product;
import org.heriberto.app.repository.Repository;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcCrudSwing extends JFrame {
    private static long id;
    static int row;
    Container container;
    private JTextField nameField = new JTextField();
    private JTextField priceField = new JTextField();
    private JTextField quantityField = new JTextField();
    private ProductTableModel tableModel = new ProductTableModel();

    private Repository<Product> productRepository;


    public JdbcCrudSwing(String title) throws HeadlessException, SQLException {
        super(title);

        container = getContentPane();
        container.setLayout(new BorderLayout(20, 10));

        productRepository = new ProductRepository();
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 20, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JButton buttonSave = new JButton("Guardar");

        formPanel.add(new JLabel("Nombre:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Precio: "));
        formPanel.add(priceField);

        formPanel.add(new JLabel("Cantidad: "));
        formPanel.add(quantityField);

        formPanel.add(new JLabel());
        formPanel.add(buttonSave);
        buttonSave.addActionListener(action -> {
            String name = nameField.getText();
            int price = 0;
            int quantity = 0;
            try {
                price = Integer.parseInt(priceField.getText());

            } catch (NumberFormatException exception) {
            }
            try {
                quantity = Integer.parseInt(quantityField.getText());

            } catch (NumberFormatException exception) {
            }

            List<String> errors = new ArrayList<>();
            if (name.isBlank()) {
                errors.add("Debe ingresar el nombre...");
            }
            if (price == 0) {
                errors.add("El precio es requerido y numérico");
            }
            if (quantity == 0) {
                errors.add("La cantidad no debe ser cero y tiene que ser numérica");
            }

            if (errors.size() > 0) {
                JOptionPane.showMessageDialog(null, errors.toArray(), "Error en la validación", JOptionPane.ERROR_MESSAGE);
            } else {
                Product prod = new Product(id==0?null:id, name, price, quantity);
                Product productDB;
                try {
                    productDB = productRepository.update(prod);
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }

                if (id == 0) {
                    Object[] product = new Object[]{productDB.getId(), name, price, quantity, "Eliminar"};
                    tableModel.getRows().add(product);
                    tableModel.fireTableDataChanged();
                    System.out.println(product[0]);
                    System.out.println(product[1]);
                    System.out.println(product[2]);
                } else if (id > 0) {
                    tableModel.setValueAt(id, row, 0);
                    tableModel.setValueAt(name, row, 1);
                    tableModel.setValueAt(price, row, 2);
                    tableModel.setValueAt(quantity, row, 3);

                }

                reset();
            }
        });

        JPanel tablePanel = new JPanel(new FlowLayout());
        JTable jTable = new JTable();
        jTable.setModel(this.tableModel);
        jTable.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                row = jTable.rowAtPoint(e.getPoint());
                int column = jTable.columnAtPoint(e.getPoint());

                if (row > -1 && column == 4) {
                    int option = JOptionPane.showConfirmDialog(null, "Estas seguro de que deseas eliminar el registro " +
                            tableModel.getValueAt(row, 1).toString() +
                            " ?", "Cuidado. Eliminar Item", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
                    if (option == JOptionPane.OK_OPTION) {
                        try {
                            productRepository.remove((long) tableModel.getValueAt(row, 0));
                        } catch (SQLException ex) {
                            throw new RuntimeException(ex);
                        }
                        tableModel.getRows().remove(row);
                        tableModel.fireTableDataChanged();

                    }
                    reset();

                } else if (row > -1 && column > -1) {
                    id = (long) tableModel.getValueAt(row, 0);
                    nameField.setText(tableModel.getValueAt(row, 1).toString());
                    priceField.setText(tableModel.getValueAt(row, 2).toString());
                    quantityField.setText(tableModel.getValueAt(row, 3).toString());
                }
            }

        });

        JScrollPane scrollPane = new JScrollPane(jTable);
        tablePanel.add(scrollPane);
        container.add(tablePanel, BorderLayout.SOUTH);
        container.add(formPanel, BorderLayout.NORTH);

        container.add(formPanel, BorderLayout.WEST);
        pack();
        setVisible(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

    }

    private void reset() {
        id = 0;
        row = -1;
        nameField.setText("");
        priceField.setText("");
        quantityField.setText("");
    }

    public static void main(String[] args) throws SQLException {
        new JdbcCrudSwing("Swing: GUI con MySQL");
    }

    private class ProductTableModel extends AbstractTableModel {

        private String[] columns = new String[]{"id", "Nombre", "Precio", "Cantidad", "Eliminar"};
        private List<Object[]> rows = new ArrayList<>();

        public ProductTableModel() throws SQLException {
            Repository<Product> productRepository = new ProductRepository();
            List<Product> products = productRepository.findAll();
            for (Product product : products) {
                Object[] row = {product.getId(), product.getNombre(), product.getPrice(), product.getQuantity(), "Eliminar"};
                rows.add(row);

            }

        }

        public List<Object[]> getRows() {
            return rows;
        }

        @Override
        public int getRowCount() {
            return this.rows.size();
        }

        @Override
        public int getColumnCount() {
            return this.columns.length;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            return rows.get(rowIndex)[columnIndex];
        }

        @Override
        public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
            rows.get(rowIndex)[columnIndex] = aValue;
            fireTableCellUpdated(rowIndex, columnIndex);
        }

        @Override
        public String getColumnName(int column) {
            return this.columns[column];
        }
    }
}