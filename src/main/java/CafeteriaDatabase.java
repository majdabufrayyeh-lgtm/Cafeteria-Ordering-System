import java.sql.*;
import java.util.*;

/** SQLite storage for user accounts, menu items, and order records. */
public class CafeteriaDatabase implements AutoCloseable {
    private final Connection connection;
    public CafeteriaDatabase(String file) throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite:" + file);
        try (Statement st = connection.createStatement()) {
            st.executeUpdate("PRAGMA foreign_keys = ON");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS users (email TEXT PRIMARY KEY, name TEXT NOT NULL, password TEXT NOT NULL, role TEXT NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS menu_items (id INTEGER PRIMARY KEY, name TEXT NOT NULL UNIQUE, price REAL NOT NULL, stock INTEGER NOT NULL, active INTEGER NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS orders (id INTEGER PRIMARY KEY, customer_email TEXT NOT NULL, order_date TEXT NOT NULL, items TEXT NOT NULL, total REAL NOT NULL, status TEXT NOT NULL, rating INTEGER, prep_minutes INTEGER NOT NULL DEFAULT 0, created_at TEXT NOT NULL DEFAULT '2026-01-01T00:00:00Z')");
            boolean hasCreatedAt=false;
            try (ResultSet columns=st.executeQuery("PRAGMA table_info(orders)")) {
                while(columns.next())if("created_at".equalsIgnoreCase(columns.getString("name")))hasCreatedAt=true;
            }
            if(!hasCreatedAt)st.executeUpdate("ALTER TABLE orders ADD COLUMN created_at TEXT NOT NULL DEFAULT '2026-01-01T00:00:00Z'");
            addColumnIfMissing(st,"payment_status","UNPAID");
            addColumnIfMissing(st,"order_type","PICKUP");
        }
    }
    private static void addColumnIfMissing(Statement st,String column,String defaultValue) throws SQLException {
        try (ResultSet columns=st.executeQuery("PRAGMA table_info(orders)")) {
            while(columns.next())if(column.equalsIgnoreCase(columns.getString("name")))return;
        }
        st.executeUpdate("ALTER TABLE orders ADD COLUMN "+column+" TEXT NOT NULL DEFAULT '"+defaultValue+"'");
    }
    public void loadInto(CafeteriaService service) throws SQLException {
        int savedUserCount;
        try (Statement st=connection.createStatement(); ResultSet rs=st.executeQuery("SELECT COUNT(*) FROM users")) { rs.next(); savedUserCount=rs.getInt(1); }
        if(savedUserCount>0) {
            service.clearUsers();
            try (Statement st=connection.createStatement(); ResultSet rs=st.executeQuery("SELECT name,email,password,role FROM users ORDER BY email")) {
                while(rs.next()) service.restoreUser(rs.getString(1),rs.getString(2),rs.getString(3),rs.getString(4));
            }
        }
        int savedMenuCount;
        try (Statement st=connection.createStatement(); ResultSet rs=st.executeQuery("SELECT COUNT(*) FROM menu_items")) { rs.next(); savedMenuCount=rs.getInt(1); }
        if(savedMenuCount==0) return; // Preserve the service's first-run demo seed data.
        service.clearPersistedData();
        try (Statement st=connection.createStatement(); ResultSet rs=st.executeQuery("SELECT id,name,price,stock,active FROM menu_items ORDER BY id")) {
            while(rs.next()) service.restoreMenuItem(rs.getInt(1),rs.getString(2),rs.getDouble(3),rs.getInt(4),rs.getInt(5)==1);
        }
        try (Statement st=connection.createStatement(); ResultSet rs=st.executeQuery("SELECT id,customer_email,order_date,items,total,status,rating,prep_minutes,created_at,payment_status,order_type FROM orders ORDER BY id")) {
            while(rs.next()) {
                Integer rating=(Integer)rs.getObject(7);
                String created=rs.getString(9);
                java.time.Instant createdAt=created==null?java.time.LocalDate.parse(rs.getString(3)).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant():java.time.Instant.parse(created);
                service.restoreOrder(rs.getInt(1),rs.getString(2),decode(rs.getString(4)),rs.getDouble(5),rs.getString(6),rating,rs.getInt(8),java.time.LocalDate.parse(rs.getString(3)),createdAt);
                service.setOrderPayment(rs.getInt(1),rs.getString(10),rs.getString(11));
            }
        }
    }
    private static Map<Integer,Integer> decode(String encoded){Map<Integer,Integer> result=new LinkedHashMap<>();if(encoded==null||encoded.isBlank())return result;for(String part:encoded.split(",")){String[] pair=part.split(":");if(pair.length==2)result.put(Integer.parseInt(pair[0]),Integer.parseInt(pair[1]));}return result;}
    public void sync(CafeteriaService service) throws SQLException {
        connection.setAutoCommit(false);
        try {
            try (PreparedStatement ps=connection.prepareStatement("INSERT INTO users(email,name,password,role) VALUES(?,?,?,?) ON CONFLICT(email) DO UPDATE SET name=excluded.name,password=excluded.password,role=excluded.role")) {
                for (CafeteriaService.User u:service.allUsers()) { ps.setString(1,u.email);ps.setString(2,u.name);ps.setString(3,u.passwordValue());ps.setString(4,u.role);ps.addBatch(); }
                ps.executeBatch();
            }
            try (PreparedStatement ps=connection.prepareStatement("INSERT INTO menu_items(id,name,price,stock,active) VALUES(?,?,?,?,?) ON CONFLICT(id) DO UPDATE SET name=excluded.name,price=excluded.price,stock=excluded.stock,active=excluded.active")) {
                for (CafeteriaService.MenuItem m:service.allMenuItems()) { ps.setInt(1,m.id);ps.setString(2,m.name);ps.setDouble(3,m.price);ps.setInt(4,m.stock);ps.setInt(5,m.active?1:0);ps.addBatch(); }
                ps.executeBatch();
            }
            try (PreparedStatement ps=connection.prepareStatement("INSERT INTO orders(id,customer_email,order_date,items,total,status,rating,prep_minutes,created_at,payment_status,order_type) VALUES(?,?,?,?,?,?,?,?,?,?,?) ON CONFLICT(id) DO UPDATE SET status=excluded.status,rating=excluded.rating,prep_minutes=excluded.prep_minutes,total=excluded.total,items=excluded.items,created_at=excluded.created_at,payment_status=excluded.payment_status")) {
                for (CafeteriaService.Order o:service.allOrders()) { ps.setInt(1,o.id);ps.setString(2,o.customerEmail);ps.setString(3,o.date.toString());ps.setString(4,encode(o.items));ps.setDouble(5,o.total);ps.setString(6,o.status);if(o.rating==null)ps.setNull(7,Types.INTEGER);else ps.setInt(7,o.rating);ps.setInt(8,o.preparationMinutes);ps.setString(9,o.createdAt.toString());ps.setString(10,o.paymentStatus);ps.setString(11,o.type);ps.addBatch(); }
                ps.executeBatch();
            }
            connection.commit();
        } catch(SQLException ex) { connection.rollback(); throw ex; }
        finally { connection.setAutoCommit(true); }
    }
    private static String encode(Map<Integer,Integer> items){StringJoiner j=new StringJoiner(",");items.forEach((k,v)->j.add(k+":"+v));return j.toString();}
    @Override public void close() throws SQLException { connection.close(); }
}
