package com.groupSDP.data;

// -------------------------------------------------------------------------
// IMPORT
// -------------------------------------------------------------------------

/**
 * IMPORT: CSVReaderHeaderAware
 *
 * It reads a CSV file and automatically uses the first row as column headers.
 * For every subsequent row it returns a Map<String, String> where:
 *  - Key   = column header name
 *  - Value = the cell value for that row
 *
 * "HeaderAware" means you access values by column name instead of by position number.
 */
import com.opencsv.CSVReaderHeaderAware;

/**
 * IMPORT: WarehouseVariables
 *
 * The data model class. CSVLoader creates one WarehouseVariables object per CSV row and fills it using setters.
 * The completed objects are collected into a list and returned to Main.
 */
import com.groupSDP.variables.WarehouseVariables;

/**
 * IMPORT: FileReader
 *
 * A built-in Java class that opens a file on disk for reading.
 */
import java.io.FileReader;

/**
 * IMPORT: LocalDateTime
 *
 * Represents a date and time value. Used as the return type of parseDate() and as the value type set on
 * orderDate and shippingDate attributes in WarehouseVariables.
 */
import java.time.LocalDateTime;

/**
 * IMPORT: DateTimeFormatter
 *
 * Defines the pattern used to parse date strings from the CSV. The CSV stores dates as "M/d/yyyy H:mm"
 * DateTimeFormatter tells Java exactly how to interpret that format.
 */
import java.time.format.DateTimeFormatter;

/**
 * IMPORT: ArrayList
 *
 * The resizable list used to collect all WarehouseVariables objects as they are created row by row during the CSV read.
 */
import java.util.ArrayList;

/**
 * IMPORT: List
 *
 * Used as the return type of load().
 */
import java.util.List;

/**
 * IMPORT: Map
 *
 * Used as the type of each row returned by CSVReaderHeaderAware.readMap().
 * Each row is a Map<String, String> where keys are column headers and values are the cell contents for that row.
 */
import java.util.Map;

// -------------------------------------------------------------------------
// CLASS
// -------------------------------------------------------------------------

/**
 * CLASS: CSVLoader
 *
 * Reads the warehouse CSV file from disk and converts every row into a WarehouseVariables object,
 * returning them all as a list.
 *
 * All methods are "static" because CSVLoader does not need to remember anything between calls.
 * It just takes a file path, processes it and returns the result.
 *
 * Called by: Main.main()
 */
public class CSVLoader {

    // -------------------------------------------------------------------------
    // ATTRIBUTES
    // -------------------------------------------------------------------------

    /**
     * ATTRIBUTE: DATE_FORMAT
     *
     * Defines the date/time pattern used to parse date strings from the CSV.
     *
     * "M/d/yyyy H:mm" means:
     *  - M    : month without leading zero (1-12)
     *  - d    : day without leading zero (1-31)
     *  - yyyy : four-digit year
     *  - H    : hour in 24-hour format without leading zero (0-23)
     *  - mm   : minutes with leading zero (00-59)
     *
     * - "private" : only used within this class
     * - "static"  : belongs to the class, not an object
     * - "final"   : the pattern never changes, so it is declared as a constant
     *
     * Used by: parseDate() to convert raw CSV date strings into LocalDateTime
     */
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("M/d/yyyy H:mm");

    // -------------------------------------------------------------------------
    // METHODS
    // -------------------------------------------------------------------------

    /**
     * METHOD (Static): load(String filePath)
     *
     * How it works:
     *  1. Creates an empty ArrayList to collect results
     *  2. Opens the CSV file using FileReader + CSVReaderHeaderAware
     *     wrapped in try-with-resources (auto-closes the file when done)
     *  3. Loops with "while ((row = reader.readMap()) != null)"
     *       - reader.readMap() reads ONE row and returns it as Map<String, String>
     *       - Returns null when there are no more rows (end of file)
     *       - The assignment AND the null check happen in the same line
     *  4. For each row, calls mapRow() to build a WarehouseVariables object
     *       - Wrapped in its own inner try/catch so one bad row doesn't stop the entire file from loading — it just
     *         skips that row and prints a warning
     *  5. The outer try/catch handles file-level errors
     *  6. Prints the total number of records loaded
     *  7. Returns the completed list
     *
     * TWO TYPES OF ERROR HANDLING:
     *  - Outer catch (Exception) : file cannot be opened or read at all
     *    → prints error + stack trace, returns whatever was collected so far
     *  - Inner catch (Exception) : one specific row is malformed
     *    → skips that row, continues with the rest
     *
     * Called by: Main.main()
     *
     * @param filePath
     * @return list of WarehouseVariables objects, one per valid CSV row
     */
    public static List<WarehouseVariables> load(String filePath) {
        List<WarehouseVariables> records = new ArrayList<>();

        try (CSVReaderHeaderAware reader = new CSVReaderHeaderAware(new FileReader(filePath))) {
            Map<String, String> row;
            while ((row = reader.readMap()) != null) {
                try {
                    records.add(mapRow(row));
                } catch (Exception e) {
                    System.err.println("Skipping malformed row: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading CSV: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("Loaded " + records.size() + " records.");
        return records;
    }

    /**
     * METHOD: mapRow(Map<String, String> row)
     *
     * Converts one CSV row (represented as a Map) into one WarehouseVariables object.
     *
     * How it works:
     *  1. Creates a new empty WarehouseVariables object
     *  2. Calls the appropriate helper method for each column depending on type:
     *       - get()         → String values
     *       - parseInt()    → int values
     *       - parseDouble() → double values
     *       - parseDate()   → LocalDateTime
     *  3. Each helper looks up the value by the exact CSV column header name
     *  4. Fills the WarehouseVariables object using setters
     *  5. Returns the completed object
     *
     * Special case
     *      r.setProductImage(row.get("Product Image"));
     * This is the ONLY setter called with row.get() directly instead of get().
     * Unlike get(), row.get() can return null. This means productImage can be null if the column is missing,
     * since productImage is probably a URL link.
     *
     * Called by: load(), once per CSV row
     *
     * @param row  map where keys are CSV column headers and values are cell contents
     * @return fully populated WarehouseVariables object for that row
     */
    private static WarehouseVariables mapRow(Map<String, String> row) {
        WarehouseVariables r = new WarehouseVariables();

        r.setPaymentType(get(row, "Type"));
        r.setDaysShippingReal(parseInt(row, "Days for shipping (real)"));
        r.setDaysShipmentScheduled(parseInt(row, "Days for shipment (scheduled)"));
        r.setBenefitPerOrder(parseDouble(row, "Benefit per order"));
        r.setSalesPerCustomer(parseDouble(row, "Sales per customer"));
        r.setDeliveryStatus(get(row, "Delivery Status"));
        r.setLateDeliveryRisk(parseInt(row, "Late_delivery_risk"));
        r.setCategoryId(get(row, "Category Id"));
        r.setCategoryName(get(row, "Category Name"));
        r.setCustomerCity(get(row, "Customer City"));
        r.setCustomerCountry(get(row, "Customer Country"));
        r.setCustomerEmail(get(row, "Customer Email"));
        r.setCustomerFirstName(get(row, "Customer FName"));
        r.setCustomerId(get(row, "Customer Id"));
        r.setCustomerLastName(get(row, "Customer LName"));
        r.setCustomerPassword(get(row, "Customer Password"));
        r.setCustomerSegment(get(row, "Customer Segment"));
        r.setCustomerState(get(row, "Customer State"));
        r.setCustomerStreet(get(row, "Customer Street"));
        r.setCustomerZIP(get(row, "Customer Zipcode"));
        r.setDepartmentId(get(row, "Department Id"));
        r.setDepartmentName(get(row, "Department Name"));
        r.setLatitude(parseDouble(row, "Latitude"));
        r.setLongitude(parseDouble(row, "Longitude"));
        r.setMarket(get(row, "Market"));
        r.setOrderCity(get(row, "Order City"));
        r.setOrderCountry(get(row, "Order Country"));
        r.setOrderCustomerId(get(row, "Order Customer Id"));
        r.setOrderDate(parseDate(row, "order date (DateOrders)"));
        r.setOrderId(get(row, "Order Id"));
        r.setOrderItemCardprodId(get(row, "Order Item Cardprod Id"));
        r.setOrderItemDiscount(parseDouble(row, "Order Item Discount"));
        r.setOrderItemDiscountRate(parseDouble(row, "Order Item Discount Rate"));
        r.setOrderItemId(get(row, "Order Item Id"));
        r.setOrderItemProductPrice(parseDouble(row, "Order Item Product Price"));
        r.setOrderItemProfitRatio(parseDouble(row, "Order Item Profit Ratio"));
        r.setOrderItemQuantity(parseInt(row, "Order Item Quantity"));
        r.setSales(parseDouble(row, "Sales"));
        r.setOrderItemTotal(parseDouble(row, "Order Item Total"));
        r.setOrderProfitPerOrder(parseDouble(row, "Order Profit Per Order"));
        r.setOrderRegion(get(row, "Order Region"));
        r.setOrderState(get(row, "Order State"));
        r.setOrderStatus(get(row, "Order Status"));
        r.setOrderZIP(get(row, "Order Zipcode"));
        r.setProductCardId(get(row, "Product Card Id"));
        r.setProductCategoryId(get(row, "Product Category Id"));
        r.setProductDescription(get(row, "Product Description"));
        r.setProductImage(row.get("Product Image"));
        r.setProductName(get(row, "Product Name"));
        r.setProductPrice(parseDouble(row, "Product Price"));
        r.setProductStatus(parseInt(row, "Product Status"));
        r.setShippingDate(parseDate(row, "shipping date (DateOrders)"));
        r.setShippingMode(get(row, "Shipping Mode"));

        return r;
    }

    // -------------------------------------------------------------------------
    // HELPER METHODS
    // -------------------------------------------------------------------------

    /**
     * These four methods handle the safe extraction and conversion of values from the row Map.
     *
     * All of them follow a DEFENSIVE pattern: if anything goes wrong (missing column, blank value, unparseable format),
     * they return a safe default instead of throwing an exception and crashing the entire load.
     */

    /**
     * METHOD: get(Map<String, String> row, String key)
     *
     * Safely retrieves a String value from the row Map by column header name.
     *
     * - row.get(key)  : looks up the value for the given column header
     * - val != null   : if the column exists and has a value → trim() removes
     *                   any leading/trailing whitespace from the CSV cell
     * - val == null   : if the column is missing entirely → returns "" (empty string)
     *
     * @param row  current CSV row as a Map
     * @param key  exact column header name to look up
     * @return trimmed cell value or "" if missing
     */
    private static String get(Map<String, String> row, String key) {
        String val = row.get(key);
        return (val != null) ? val.trim() : "";
    }

    /**
     * METHOD: parseInt(Map<String, String> row, String key)
     *
     * Safely retrieves and converts a cell value to an int.
     *
     * Calls get() first to retrieve the raw String value, then Integer.parseInt() to convert it to an integer.
     *
     * If conversion fails, the catch block returns 0 as a safe default.
     *
     * @param row  current CSV row as a Map
     * @param key  exact column header name to look up
     * @return parsed int value or 0 if missing or unparseable
     */
    private static int parseInt(Map<String, String> row, String key) {
        try { return Integer.parseInt(get(row, key)); }
        catch (Exception e) { return 0; }
    }

    /**
     * METHOD: parseDouble(Map<String, String> row, String key)
     *
     * Safely retrieves and converts a cell value to a double.
     *
     * Calls get() first to retrieve the raw String value, then Double.parseDouble() to convert to a decimal number.
     *
     * If conversion fails, the catch block returns 0.0 as a safe default.
     *
     * @param row  current CSV row as a Map
     * @param key  exact column header name to look up
     * @return parsed double value or 0.0 if missing or unparseable
     */
    private static double parseDouble(Map<String, String> row, String key) {
        try { return Double.parseDouble(get(row, key)); }
        catch (Exception e) { return 0.0; }
    }

    /**
     * METHOD: parseDate(Map<String, String> row, String key)
     *
     * Safely retrieves and converts a cell value to a LocalDateTime.
     *
     * Calls get() first to retrieve the raw String value, then LocalDateTime.parse() with the DATE_FORMAT constant
     * to convert it to a date+time object.
     *
     * If conversion fails, the catch block returns null instead of a fake default date.
     *
     * @param row  current CSV row as a Map
     * @param key  exact column header name to look up
     * @return parsed LocalDateTime or null if missing or unparseable
     */
    private static LocalDateTime parseDate(Map<String, String> row, String key) {
        try { return LocalDateTime.parse(get(row, key), DATE_FORMAT); }
        catch (Exception e) { return null; }
    }

}
