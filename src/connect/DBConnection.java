package connect;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Cấu hình chuỗi kết nối JDBC tới SQL Server Express
    private static final String URL =
            "jdbc:sqlserver://localhost\\SQLEXPRESS;"
            + "databaseName=QuanLySinhVien_kien;"
            + "integratedSecurity=true;"
            + "encrypt=true;"
            + "trustServerCertificate=true;";

    // Nạp driver và trả về Connection cho các form sử dụng
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("Khong tim thay driver MSSQL JDBC", ex);
        }
        return DriverManager.getConnection(URL);
    }

    // Hàm main test nhanh kết nối CSDL độc lập
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("Ket noi thanh cong toi QuanLySinhVien_kien!");
        } catch (SQLException ex) {
            System.out.println("Loi ket noi: " + ex.getMessage());
        }
    }
}
