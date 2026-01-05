package org.heriberto.app.implementations;

import org.heriberto.app.data.ConnectionJDBC;
import org.heriberto.app.models.Product;
import org.heriberto.app.repository.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductRepository implements Repository<Product> {


    @Override
    public List<Product> findAll() throws SQLException {
        List<Product> products = new ArrayList<>();
        String query = "select * from products";
        try (
                Connection connection = ConnectionJDBC.getConnection();
                Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(query)
        ) {
            while (rs.next()) {
                Product p = new Product(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getInt("price"),
                        rs.getInt("quantity"));
                products.add(p);
            }
            return products;
        }
    }

    @Override
    public Product byId(Long id) throws SQLException {
        Product product = null;
        String query = "select * from products where id=?";
        try (
                Connection connection = ConnectionJDBC.getConnection();
                PreparedStatement statement = connection.prepareStatement(query)
        ) {
            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    product = new Product(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getInt("price"),
                            rs.getInt("quantity"));
                }
            }
            return product;
        }

    }

    @Override
    public Product update(Product product) throws SQLException {
        String query;
        if (product.getId() != null && product.getId() > 0) {
            query = "update products set name=?, price=?, quantity=? where id=?";
        } else {
            query = "insert into products (name, price, quantity) values (?, ?, ?)";
        }
        try (
                Connection connection = ConnectionJDBC.getConnection();
                PreparedStatement statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)
        ) {
            statement.setString(1, product.getNombre());
            statement.setInt(2, product.getPrice());
            statement.setInt(3, product.getQuantity());
            if (product.getId() != null && product.getId() > 0) {
                statement.setLong(4, product.getId());
            }
            int affectRow = statement.executeUpdate();
            if (affectRow > 0 && (product.getId() == null || product.getId() == 0)) {
                try (ResultSet rs = statement.getGeneratedKeys()) {
                    if (rs.next()) {
                        product.setId(rs.getLong(1));
                    }
                }
            }
        }
        return product;
    }

    @Override
    public void remove(Long id) throws SQLException {
        String query = "delete from products where id=?";
        try (
                Connection connection = ConnectionJDBC.getConnection();
                PreparedStatement pStmt = connection.prepareStatement(query)
        ){
            pStmt.setLong(1, id);
            pStmt.executeUpdate();
        }
    }
}
