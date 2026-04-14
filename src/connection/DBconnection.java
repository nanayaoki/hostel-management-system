package connection;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBconnection {

    public static Connection getConnection() {

        try {
            String url = "jdbc:mysql://localhost:3306/hostel_db";
            String username = "root";
            String password = "Adpawar@02";

            Connection conn = DriverManager.getConnection(url, username, password);

            return conn;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
