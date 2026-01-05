package org.heriberto.app.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionJDBC {
    private static final String url = "jdbc:mysql://localhost:3306/java_swing";
    private static final String root = "root";
    private static final String password = "klok123";

    public static Connection getConnection()throws SQLException {
        return DriverManager.getConnection(url, root, password);
    }

}
