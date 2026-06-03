package com.groupSDP.db;

// -------------------------------------------------------------------------
// IMPORT
// -------------------------------------------------------------------------

/**
 * IMPORT: WarehouseVariables
 *
 * Brings the data model class into scope. WarehouseRepository receives a List of WarehouseVariables objects and
 * reads their values via getters to insert them into MySQL.
 */
import com.groupSDP.variables.WarehouseVariables;

/**
 * IMPORT: java.sql.*
 *
 * Wildcard import covering everything needed from the sql package:
 *  - Connection        : the live link to MySQL
 *  - PreparedStatement : a precompiled SQL with parameters
 *  - Statement         : a simple SQL with no parameters
 *  - ResultSet         : the table of results returned by a query
 *  - SQLException      : general database error
 *  - Timestamp         : converts Java's LocalDateTime into MySQL's DATETIME format
 */
import java.sql.*;

/**
 * IMPORT: List
 *
 * Used as the parameter type in insertAll() — the method receives a List<WarehouseVariables> containing
 * all rows parsed from the CSV file.
 */
import java.util.List;

// -------------------------------------------------------------------------
// CLASS
// -------------------------------------------------------------------------

/**
 * CLASS: WarehouseRepository
 *
 * Responsible for all database operations on the "warehouse_data" table.
 * It has two jobs:
 *  1. Check whether data already exists in the table (hasData)
 *  2. If there's no data, insert all records from the CSV into the table (insertAll)
 *
 * After the data is in MySQL, this class is no longer used — all queries go directly against the database.
 *
 * Unlike UserManager, this class stores the connection as an attribute rather than fetching it fresh in each method.
 * This is because both methods (hasData and insertAll) are called sequentially at startup in quick succession,
 * so holding one connection for both is efficient.
 *
 * Called by: Main.main()
 */
public class WarehouseRepository {

    // -------------------------------------------------------------------------
    // ATTRIBUTES
    // -------------------------------------------------------------------------

    /**
     * ATTRIBUTE: connection
     *
     * The live MySQL connection used by both methods in this class.
     *
     * - "private" : only accessible within this class
     * - "final"   : the same connection is used for the entire lifetime of this object
     *
     * Assigned in the constructor by calling
     * DatabaseConnection.getInstance().getConnection(), which returns
     * the single shared connection managed by the Singleton.
     */
    private final Connection connection;

    // -------------------------------------------------------------------------
    // CONSTRUCTORS
    // -------------------------------------------------------------------------

    /**
     * CONSTRUCTOR: WarehouseRepository()
     *
     * Creates a new WarehouseRepository and acquires the MySQL connection from the DatabaseConnection Singleton.
     *
     * Called by: Main.main()
     */
    public WarehouseRepository() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    // -------------------------------------------------------------------------
    // METHODS
    // -------------------------------------------------------------------------

    /**
     * METHOD: insertAll(List<WarehouseVariables> records)
     *
     * Inserts every record from the CSV file into the MySQL "warehouse_data" table.
     * This is a one-time operation that only runs when the table is empty.
     *
     * SQL
     * Uses a text block (the triple-quote """ syntax) which allows the SQL
     * string to span multiple lines without concatenation. This makes the
     * 53-column INSERT statement readable instead of one long unreadable line.
     * The SQL lists all 53 column names explicitly, followed by 53 "?"
     * placeholders in the VALUES section — one placeholder per column.
     *
     * BATCH
     * Instead of executing one INSERT per row (which would mean ~180,000
     * individual round-trips to MySQL), this method uses BATCH insertion:
     *  1. For each record, all 53 "?" placeholders are filled using setters
     *     from the WarehouseVariables object
     *  2. ps.addBatch() — adds the filled statement to a queue in memory,
     *     does NOT send it to MySQL yet
     *  3. Every 500 rows — ps.executeBatch() — sends the entire queue to
     *     MySQL in one go, then clears the queue
     *  4. After the loop — ps.executeBatch() one final time to flush any
     *     remaining rows that didn't fill a complete batch of 500
     *
     * Why batches of 500?
     * Sending all ~180,000 rows at once would consume too much memory.
     * Sending one at a time would be too slow.
     *
     * DATE FORMAT CONVERSION
     * Two columns (order_date, shipping_date) require special handling:
     *      r.getOrderDate() != null ? Timestamp.valueOf(r.getOrderDate()) : null
     * MySQL stores dates as DATETIME/TIMESTAMP, but Java uses LocalDateTime.
     * Timestamp.valueOf() converts LocalDateTime → Timestamp
     * The null check prevents a crash if the date was missing or malformed in the CSV
     * (CSVLoader returns null for unparseable dates).
     *
     * Called by: Main.main()
     *
     * @param records  full list of WarehouseVariables objects parsed from the CSV
     */
    public void insertAll(List<WarehouseVariables> records) {
        String sql = """
                INSERT INTO warehouse_data (
                    payment_type, days_shipping_real, days_shipment_scheduled,
                    benefit_per_order, sales_per_customer, delivery_status,
                    late_delivery_risk, category_id, category_name,
                    customer_city, customer_country, customer_email,
                    customer_first_name, customer_id, customer_last_name,
                    customer_password, customer_segment, customer_state,
                    customer_street, customer_zip, department_id, department_name,
                    latitude, longitude, market, order_city, order_country,
                    order_customer_id, order_date, order_id,
                    order_item_cardprod_id, order_item_discount,
                    order_item_discount_rate, order_item_id,
                    order_item_product_price, order_item_profit_ratio,
                    order_item_quantity, sales, order_item_total,
                    order_profit_per_order, order_region, order_state,
                    order_status, order_zip, product_card_id,
                    product_category_id, product_description, product_image,
                    product_name, product_price, product_status,
                    shipping_date, shipping_mode
                ) VALUES (
                    ?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,
                    ?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?
                )
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            int batchCount = 0; // tracks how many rows have been added to the batch

            // Loop through every WarehouseVariables object in the list
            for (WarehouseVariables r : records) {
                ps.setString(1,  r.getPaymentType());
                ps.setInt(2,     r.getDaysShippingReal());
                ps.setInt(3,     r.getDaysShipmentScheduled());
                ps.setDouble(4,  r.getBenefitPerOrder());
                ps.setDouble(5,  r.getSalesPerCustomer());
                ps.setString(6,  r.getDeliveryStatus());
                ps.setInt(7,     r.getLateDeliveryRisk());
                ps.setString(8,  r.getCategoryId());
                ps.setString(9,  r.getCategoryName());
                ps.setString(10, r.getCustomerCity());
                ps.setString(11, r.getCustomerCountry());
                ps.setString(12, r.getCustomerEmail());
                ps.setString(13, r.getCustomerFirstName());
                ps.setString(14, r.getCustomerId());
                ps.setString(15, r.getCustomerLastName());
                ps.setString(16, r.getCustomerPassword());
                ps.setString(17, r.getCustomerSegment());
                ps.setString(18, r.getCustomerState());
                ps.setString(19, r.getCustomerStreet());
                ps.setString(20, r.getCustomerZIP());
                ps.setString(21, r.getDepartmentId());
                ps.setString(22, r.getDepartmentName());
                ps.setDouble(23, r.getLatitude());
                ps.setDouble(24, r.getLongitude());
                ps.setString(25, r.getMarket());
                ps.setString(26, r.getOrderCity());
                ps.setString(27, r.getOrderCountry());
                ps.setString(28, r.getOrderCustomerId());
                ps.setTimestamp(29, r.getOrderDate() != null
                        ? Timestamp.valueOf(r.getOrderDate()) : null);
                ps.setString(30, r.getOrderId());
                ps.setString(31, r.getOrderItemCardprodId());
                ps.setDouble(32, r.getOrderItemDiscount());
                ps.setDouble(33, r.getOrderItemDiscountRate());
                ps.setString(34, r.getOrderItemId());
                ps.setDouble(35, r.getOrderItemProductPrice());
                ps.setDouble(36, r.getOrderItemProfitRatio());
                ps.setInt(37,    r.getOrderItemQuantity());
                ps.setDouble(38, r.getSales());
                ps.setDouble(39, r.getOrderItemTotal());
                ps.setDouble(40, r.getOrderProfitPerOrder());
                ps.setString(41, r.getOrderRegion());
                ps.setString(42, r.getOrderState());
                ps.setString(43, r.getOrderStatus());
                ps.setString(44, r.getOrderZIP());
                ps.setString(45, r.getProductCardId());
                ps.setString(46, r.getProductCategoryId());
                ps.setString(47, r.getProductDescription());
                ps.setString(48, r.getProductImage());
                ps.setString(49, r.getProductName());
                ps.setDouble(50, r.getProductPrice());
                ps.setInt(51,    r.getProductStatus());
                ps.setTimestamp(52, r.getShippingDate() != null
                        ? Timestamp.valueOf(r.getShippingDate()) : null);
                ps.setString(53, r.getShippingMode());

                // Add this fully-filled statement to the batch queue (not sent yet)
                ps.addBatch();
                batchCount++;

                // Every 500 rows send the batch to MySQL and clear the queue
                if (batchCount % 500 == 0) {
                    ps.executeBatch();
                    System.out.println("Inserted " + batchCount + " records...");
                }
            }

            // Send any remaining rows that didn't fill a complete batch of 500
            ps.executeBatch();
            System.out.println("✅ Done. Total inserted: " + records.size() + " records.");

        } catch (SQLException e) {
            System.err.println("❌ Insert failed: " + e.getMessage());
        }
    }

    /**
     * METHOD: hasData()
     *
     * Checks whether the "warehouse_data" table already contains rows. Used in Main.main() as a guard to prevent
     * re-inserting the entire CSV dataset every time the application starts.
     *
     * How it works:
     *  1. Runs "SELECT COUNT(*) FROM warehouse_data"
     *     COUNT(*) returns a single number — the total number of rows in the table
     *  2. rs.next() moves to the first (and only) row of the result
     *  3. rs.getInt(1) reads the count value from the first column
     *  4. "> 0" means at least one row exists → returns true (data is present)
     *     "= 0" means the table is empty → returns false (CSV needs to be loaded)
     *
     * Called by: Main.main()
     *
     * @return true  if the warehouse_data table has at least one row
     *         false if the table is empty or a DB error occurred
     */
    public boolean hasData() {
        String sql = "SELECT COUNT(*) FROM warehouse_data";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("❌ Count check failed: " + e.getMessage());
        }
        return false;
    }

}
