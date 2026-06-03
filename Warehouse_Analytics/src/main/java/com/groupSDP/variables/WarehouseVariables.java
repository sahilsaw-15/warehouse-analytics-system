package com.groupSDP.variables;

// -------------------------------------------------------------------------
// IMPORT
// -------------------------------------------------------------------------

/**
 * IMPORT: LocalDateTime
 *
 * A built-in Java class that represents a date AND time together.
 * Used here for two attributes: orderDate and shippingDate,
 * which come from the CSV as date+time values in the format "M/d/yyyy H:mm".
 */
import java.time.LocalDateTime;

// -------------------------------------------------------------------------
// CLASS
// -------------------------------------------------------------------------

/**
 * CLASS: WarehouseVariables
 *
 * Its sole purpose is to hold the data for ONE row from the CSV dataset / MySQL table.
 * It is purely a container that carries 53 attributes representing every column in the warehouse dataset.
 *
 * How it fits into the project:
 *  1. CSVLoader reads each row from the CSV file
 *  2. For each row, it creates a new WarehouseVariables object and fills it using the setters
 *  3. All objects are collected into a List<WarehouseVariables>
 *  4. WarehouseRepository receives that list and uses the getters to read each value and insert it into MySQL
 *
 * After the data is in MySQL, this class is no longer used — all queries go directly against the database.
 *
 * Structure:
 *  - 53 private attributes  (one per CSV/DB column)
 *  - 53 getters             (used by WarehouseRepository to read values)
 *  - 53 setters             (used by CSVLoader to fill values)
 */
public class WarehouseVariables {

    // -------------------------------------------------------------------------
    // ATTRIBUTES
    // -------------------------------------------------------------------------

    private String paymentType;
    private int daysShippingReal;
    private int daysShipmentScheduled;
    private double benefitPerOrder;
    private double salesPerCustomer;
    private String deliveryStatus;
    private int lateDeliveryRisk;
    private String categoryId;
    private String categoryName;
    private String customerCity;
    private String customerCountry;
    private String customerEmail;
    private String customerFirstName;
    private String customerId;
    private String customerLastName;
    private String customerPassword;
    private String customerSegment;
    private String customerState;
    private String customerStreet;
    private String customerZIP;
    private String departmentId;
    private String departmentName;
    private double latitude;
    private double longitude;
    private String market;
    private String orderCity;
    private String orderCountry;
    private String orderCustomerId;
    private LocalDateTime orderDate;
    private String orderId;
    private String orderItemCardprodId;
    private double orderItemDiscount;
    private double orderItemDiscountRate;
    private String orderItemId;
    private double orderItemProductPrice;
    private double orderItemProfitRatio;
    private int orderItemQuantity;
    private double sales;
    private double orderItemTotal;
    private double orderProfitPerOrder;
    private String orderRegion;
    private String orderState;
    private String orderStatus;
    private String orderZIP;
    private String productCardId;
    private String productCategoryId;
    private String productDescription;
    private String productImage;
    private String productName;
    private double productPrice;
    private int productStatus;
    private LocalDateTime shippingDate;
    private String shippingMode;

    // -------------------------------------------------------------------------
    // GETTERS
    // -------------------------------------------------------------------------

    /**
     * GETTERS — one per attribute (53 total)
     * Who uses them:
     *  - WarehouseRepository.insertAll() calls every getter to read the value of each attribute and
     *  pass it to the PreparedStatement for MySQL insertion
     */

    public String getPaymentType()                      { return paymentType; }
    public int getDaysShippingReal()                    { return daysShippingReal; }
    public int getDaysShipmentScheduled()               { return daysShipmentScheduled; }
    public double getBenefitPerOrder()                  { return benefitPerOrder; }
    public double getSalesPerCustomer()                 { return salesPerCustomer; }
    public String getDeliveryStatus()                   { return deliveryStatus; }
    public int getLateDeliveryRisk()                    { return lateDeliveryRisk; }
    public String getCategoryId()                       { return categoryId; }
    public String getCategoryName()                     { return categoryName; }
    public String getCustomerCity()                     { return customerCity; }
    public String getCustomerCountry()                  { return customerCountry; }
    public String getCustomerEmail()                    { return customerEmail; }
    public String getCustomerFirstName()                { return customerFirstName; }
    public String getCustomerId()                       { return customerId; }
    public String getCustomerLastName()                 { return customerLastName; }
    public String getCustomerPassword()                 { return customerPassword; }
    public String getCustomerSegment()                  { return customerSegment; }
    public String getCustomerState()                    { return customerState; }
    public String getCustomerStreet()                   { return customerStreet; }
    public String getCustomerZIP()                      { return customerZIP; }
    public String getDepartmentId()                     { return departmentId; }
    public String getDepartmentName()                   { return departmentName; }
    public double getLatitude()                         { return latitude; }
    public double getLongitude()                        { return longitude; }
    public String getMarket()                           { return market; }
    public String getOrderCity()                        { return orderCity; }
    public String getOrderCountry()                     { return orderCountry; }
    public String getOrderCustomerId()                  { return orderCustomerId; }
    public LocalDateTime getOrderDate()                 { return orderDate; }
    public String getOrderId()                          { return orderId; }
    public String getOrderItemCardprodId()              { return orderItemCardprodId; }
    public double getOrderItemDiscount()                { return orderItemDiscount; }
    public double getOrderItemDiscountRate()            { return orderItemDiscountRate; }
    public String getOrderItemId()                      { return orderItemId; }
    public double getOrderItemProductPrice()            { return orderItemProductPrice; }
    public double getOrderItemProfitRatio()             { return orderItemProfitRatio; }
    public int getOrderItemQuantity()                   { return orderItemQuantity; }
    public double getSales()                            { return sales; }
    public double getOrderItemTotal()                   { return orderItemTotal; }
    public double getOrderProfitPerOrder()              { return orderProfitPerOrder; }
    public String getOrderRegion()                      { return orderRegion; }
    public String getOrderState()                       { return orderState; }
    public String getOrderStatus()                      { return orderStatus; }
    public String getOrderZIP()                         { return orderZIP; }
    public String getProductCardId()                    { return productCardId; }
    public String getProductCategoryId()                { return productCategoryId; }
    public String getProductDescription()               { return productDescription; }
    public String getProductImage()                     { return productImage; }
    public String getProductName()                      { return productName; }
    public double getProductPrice()                     { return productPrice; }
    public int getProductStatus()                       { return productStatus; }
    public LocalDateTime getShippingDate()              { return shippingDate; }
    public String getShippingMode()                     { return shippingMode; }

    // -------------------------------------------------------------------------
    // SETTERS
    // -------------------------------------------------------------------------

    /**
     * SETTERS — one per attribute (53 total)
     * Who uses them:
     *  - CSVLoader.mapRow() calls every setter to fill a WarehouseVariables object with the values parsed
     *  from one row of the CSV file
     */

    public void setPaymentType(String v)                { this.paymentType = v; }
    public void setDaysShippingReal(int v)              { this.daysShippingReal = v; }
    public void setDaysShipmentScheduled(int v)         { this.daysShipmentScheduled = v; }
    public void setBenefitPerOrder(double v)            { this.benefitPerOrder = v; }
    public void setSalesPerCustomer(double v)           { this.salesPerCustomer = v; }
    public void setDeliveryStatus(String v)             { this.deliveryStatus = v; }
    public void setLateDeliveryRisk(int v)              { this.lateDeliveryRisk = v; }
    public void setCategoryId(String v)                 { this.categoryId = v; }
    public void setCategoryName(String v)               { this.categoryName = v; }
    public void setCustomerCity(String v)               { this.customerCity = v; }
    public void setCustomerCountry(String v)            { this.customerCountry = v; }
    public void setCustomerEmail(String v)              { this.customerEmail = v; }
    public void setCustomerFirstName(String v)          { this.customerFirstName = v; }
    public void setCustomerId(String v)                 { this.customerId = v; }
    public void setCustomerLastName(String v)           { this.customerLastName = v; }
    public void setCustomerPassword(String v)           { this.customerPassword = v; }
    public void setCustomerSegment(String v)            { this.customerSegment = v; }
    public void setCustomerState(String v)              { this.customerState = v; }
    public void setCustomerStreet(String v)             { this.customerStreet = v; }
    public void setCustomerZIP(String v)                { this.customerZIP = v; }
    public void setDepartmentId(String v)               { this.departmentId = v; }
    public void setDepartmentName(String v)             { this.departmentName = v; }
    public void setLatitude(double v)                   { this.latitude = v; }
    public void setLongitude(double v)                  { this.longitude = v; }
    public void setMarket(String v)                     { this.market = v; }
    public void setOrderCity(String v)                  { this.orderCity = v; }
    public void setOrderCountry(String v)               { this.orderCountry = v; }
    public void setOrderCustomerId(String v)            { this.orderCustomerId = v; }
    public void setOrderDate(LocalDateTime v)           { this.orderDate = v; }
    public void setOrderId(String v)                    { this.orderId = v; }
    public void setOrderItemCardprodId(String v)        { this.orderItemCardprodId = v; }
    public void setOrderItemDiscount(double v)          { this.orderItemDiscount = v; }
    public void setOrderItemDiscountRate(double v)      { this.orderItemDiscountRate = v; }
    public void setOrderItemId(String v)                { this.orderItemId = v; }
    public void setOrderItemProductPrice(double v)      { this.orderItemProductPrice = v; }
    public void setOrderItemProfitRatio(double v)       { this.orderItemProfitRatio = v; }
    public void setOrderItemQuantity(int v)             { this.orderItemQuantity = v; }
    public void setSales(double v)                      { this.sales = v; }
    public void setOrderItemTotal(double v)             { this.orderItemTotal = v; }
    public void setOrderProfitPerOrder(double v)        { this.orderProfitPerOrder = v; }
    public void setOrderRegion(String v)                { this.orderRegion = v; }
    public void setOrderState(String v)                 { this.orderState = v; }
    public void setOrderStatus(String v)                { this.orderStatus = v; }
    public void setOrderZIP(String v)                   { this.orderZIP = v; }
    public void setProductCardId(String v)              { this.productCardId = v; }
    public void setProductCategoryId(String v)          { this.productCategoryId = v; }
    public void setProductDescription(String v)         { this.productDescription = v; }
    public void setProductImage(String v)               { this.productImage = v; }
    public void setProductName(String v)                { this.productName = v; }
    public void setProductPrice(double v)               { this.productPrice = v; }
    public void setProductStatus(int v)                 { this.productStatus = v; }
    public void setShippingDate(LocalDateTime v)        { this.shippingDate = v; }
    public void setShippingMode(String v)               { this.shippingMode = v; }

}
