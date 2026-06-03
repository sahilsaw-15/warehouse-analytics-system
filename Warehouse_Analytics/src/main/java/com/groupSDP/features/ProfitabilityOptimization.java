package com.groupSDP.features;

/**
 * IMPORT: DatabaseConnection
 *
 * Brings the DatabaseConnection Singleton into scope so queryData()
 * can get the live MySQL connection to execute the profitability query.
 */
import com.groupSDP.db.DatabaseConnection;

/**
 * IMPORTS: JFreeChart library
 *
 *  - ChartFactory           : creates bar and line chart objects
 *  - ChartPanel             : wraps JFreeChart so it can be added to the UI
 *  - JFreeChart             : the chart object holding all visual settings
 *  - CategoryPlot           : the plot area — sets background and renderer
 *  - PlotOrientation        : VERTICAL constant — bars/lines go upward
 *  - BarRenderer            : renderer for bar charts — sets bar color to PRIMARY
 *  - LineAndShapeRenderer   : renderer for line charts — sets color and dots
 *  - DefaultCategoryDataset : data container for category charts
 */
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

/**
 * IMPORT: javax.swing.*
 *
 * Wildcard import covering all Swing components used in this file:
 *  - JPanel          : base class + inner containers
 *  - JLabel          : title, subtitle, filter labels, placeholder text
 *  - JComboBox       : Group By, Top N, and Metric dropdowns
 *  - JSpinner        : date picker controls for start and end date
 *  - JButton         : Apply, Bar, Line buttons
 *  - JScrollPane     : wraps the results table
 *  - JTable          : the results table
 *  - JSplitPane      : divides results into chart (top) and table (bottom)
 *  - BorderFactory   : creates compound, line, empty, titled borders
 *  - FlowLayout      : arranges filter bar components horizontally
 *  - SwingConstants  : CENTER, LEFT, RIGHT constants for alignment
 */
import javax.swing.*;

/**
 * IMPORT: DefaultTableCellRenderer
 *
 * Used to create two custom renderers:
 *  1. numRenderer — formats Double values as currency, percentages, or integers
 *  2. leftRenderer — left-aligns the group name column
 * Not covered by the javax.swing.* wildcard.
 */
import javax.swing.table.DefaultTableCellRenderer;

/**
 * IMPORT: DefaultTableModel
 * The data model behind the JTable. Not covered by the wildcard.
 */
import javax.swing.table.DefaultTableModel;

/**
 * IMPORT: TableRowSorter
 * Enables click-to-sort on table column headers. Not covered by the wildcard.
 */
import javax.swing.table.TableRowSorter;

/**
 * IMPORT: java.awt.*
 *
 * Wildcard import covering all AWT classes used:
 *  - BorderLayout  : positions title, center panel, chart/toggle components
 *  - FlowLayout    : arranges filter bar components in a row
 *  - Color         : colors for backgrounds, text, borders
 *  - Font          : font family, style, and size
 *  - Dimension     : sizes for spinners, dropdowns, chart container
 *  - Component     : base class used when reading BorderLayout components
 *  - Cursor        : hand cursor on buttons
 */
import java.awt.*;

/**
 * IMPORT: java.sql.*
 *
 * Wildcard import covering all database classes needed:
 *  - Connection        : the live link to MySQL
 *  - PreparedStatement : precompiled SQL with "?" placeholders
 *  - ResultSet         : results returned by the SELECT query
 *  - SQLException      : thrown when a database operation fails
 *  - Date              : java.sql.Date used to pass LocalDate to setDate()
 */
import java.sql.*;

/**
 * IMPORT: LocalDate
 *
 * Represents a date without time. Used to hold the start and end dates
 * after converting from the JSpinner's java.util.Date values, and as
 * parameters in queryData().
 */
import java.time.LocalDate;

/**
 * IMPORT: LinkedHashMap
 *
 * A Map implementation that preserves insertion order.
 * Used for GROUP_BY_COLUMNS (constant map) and the query result map,
 * so the order returned from MySQL is maintained in the chart and table.
 */
import java.util.LinkedHashMap;

/**
 * IMPORT: Map
 *
 * The interface type used for GROUP_BY_COLUMNS and the data map
 * returned by queryData(). No java.util.* wildcard is used here —
 * only the two specific classes needed are imported individually.
 * This avoids any potential naming conflict with java.awt.* classes.
 */
import java.util.Map;

/**
 * CLASS: ProfitabilityOptimization
 *
 * A feature panel that analyzes financial performance — profit, sales,
 * margins, and discount impact — across any grouping dimension over a
 * chosen date range, with an optional Top N limit.
 *
 * KEY DIFFERENCES from MainAnalysis:
 *  1. METRIC DROPDOWN — controls the chart Y axis independently.
 *     The table always shows ALL metrics regardless of what is selected.
 *  2. Y-AXIS LABEL — a second switch expression in updateChart()
 *     generates a properly formatted Y axis label per metric.
 *  3. FINANCIAL FOCUS — query returns 9 financial metrics per group
 *     (profit, sales, revenue, discounts, ratios) vs MainAnalysis's 3.
 *  4. TWO CELL RENDERERS — numRenderer for numeric formatting and
 *     leftRenderer to left-align the group name column specifically.
 *  5. AUTO_RESIZE_OFF — enabled (unlike SupplierPerformance where it
 *     was commented out), so all columns keep their preferred widths
 *     and horizontal scrolling is available.
 *  6. ORDERED BY total_profit DESC — highest profit groups appear first.
 *
 * "extends JPanel" : passed directly to DashboardFrame.showPanel().
 *
 * Structure:
 *  - NORTH  : title panel
 *  - CENTER : center panel
 *               - NORTH  : filter panel (date range, group by, top N, metric, apply)
 *               - CENTER : results split pane (chart top, table bottom)
 */
public class ProfitabilityOptimization extends JPanel {

    // =========================================================================
    // CONSTANTS
    // =========================================================================

    /**
     * CONSTANT: PRIMARY
     * Dark blue color — titles, chart elements, button backgrounds, table header.
     */
    private static final Color PRIMARY = new Color(30, 60, 114);

    /**
     * CONSTANT: BG
     * White background color for the main panel and containers.
     */
    private static final Color BG = Color.WHITE;

    /**
     * CONSTANT: GROUP_BY_OPTIONS
     *
     * Display labels for the Group By dropdown.
     * Covers product, customer, geographic, and shipping dimensions.
     * Note the order differs from other panels — product/department
     * categories come first as they are the most common profitability
     * analysis dimensions.
     */
    private static final String[] GROUP_BY_OPTIONS = {
            "Category Name", "Department Name", "Product Name",
            "Customer Segment", "Market", "Order Region", "Order Country", "Shipping Mode"
    };

    /**
     * CONSTANT: GROUP_BY_COLUMNS
     *
     * Maps each Group By display label to its MySQL column name.
     * LinkedHashMap preserves the insertion order matching GROUP_BY_OPTIONS.
     * Populated in a static initializer block — runs once when class loads.
     */
    private static final Map<String, String> GROUP_BY_COLUMNS = new LinkedHashMap<>();
    static {
        GROUP_BY_COLUMNS.put("Category Name",    "category_name");
        GROUP_BY_COLUMNS.put("Department Name",  "department_name");
        GROUP_BY_COLUMNS.put("Product Name",     "product_name");
        GROUP_BY_COLUMNS.put("Customer Segment", "customer_segment");
        GROUP_BY_COLUMNS.put("Market",           "market");
        GROUP_BY_COLUMNS.put("Order Region",     "order_region");
        GROUP_BY_COLUMNS.put("Order Country",    "order_country");
        GROUP_BY_COLUMNS.put("Shipping Mode",    "shipping_mode");
    }

    /**
     * CONSTANT: METRIC_OPTIONS
     *
     * The four metrics available in the Metric dropdown.
     * Controls which metric is plotted on the chart Y axis.
     * Each maps to a specific index in the double[] stored per group:
     *  - "Total Profit"        → index [3]
     *  - "Total Sales"         → index [2]
     *  - "Avg Profit Ratio %"  → index [5]
     *  - "Avg Discount Rate %" → index [6]
     *
     * The table is NOT affected by this selection — it always shows all metrics.
     */
    private static final String[] METRIC_OPTIONS = {
            "Total Profit", "Total Sales", "Avg Profit Ratio %", "Avg Discount Rate %"
    };


    // =========================================================================
    // UI COMPONENT ATTRIBUTES
    // =========================================================================

    /**
     * ATTRIBUTE: startDateSpinner / endDateSpinner
     *
     * Date picker controls formatted as "MM/dd/yyyy".
     * getValue() returns java.util.Date, which is converted to LocalDate
     * in applyFilters() before being passed to queryData().
     */
    private JSpinner startDateSpinner;
    private JSpinner endDateSpinner;

    /**
     * ATTRIBUTE: groupByBox
     * Dropdown populated with GROUP_BY_OPTIONS.
     * Selected value translated to column name via GROUP_BY_COLUMNS.
     */
    private JComboBox<String> groupByBox;

    /**
     * ATTRIBUTE: topNBox
     * Dropdown for limiting results to Top 5, Top 10, Top 25, or All.
     */
    private JComboBox<String> topNBox;

    /**
     * ATTRIBUTE: metricBox
     * Dropdown for selecting which metric to show on the chart Y axis.
     * Does not affect the table — all 9 metrics are always shown there.
     */
    private JComboBox<String> metricBox;

    /**
     * ATTRIBUTE: errorLabel
     * Displays inline error messages in the filter bar.
     * Initialized with " " to reserve layout space.
     */
    private JLabel errorLabel;

    /**
     * ATTRIBUTE: chartContainer
     * Holds the chart (CENTER) and toggle buttons (NORTH).
     * Only CENTER is replaced on chart updates.
     */
    private JPanel chartContainer;

    /**
     * ATTRIBUTE: tableScrollPane
     * Scrollable container for the results table.
     */
    private JScrollPane tableScrollPane;

    /**
     * ATTRIBUTE: showBarChart
     * Tracks current chart type: true = bar, false = line. Defaults to true.
     */
    private boolean showBarChart = true;


    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * CONSTRUCTOR: ProfitabilityOptimization()
     *
     * Creates the panel and immediately builds its UI.
     * Called by DashboardFrame → "Profitability Optimization" sidebar button.
     */
    public ProfitabilityOptimization() {
        setLayout(new BorderLayout(0, 10));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(buildTitlePanel(),  BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
    }


    // =========================================================================
    // TITLE PANEL
    // =========================================================================

    /**
     * METHOD (Private): buildTitlePanel()
     *
     *  - WEST  : "Profitability Optimization" — bold, large, dark blue
     *  - SOUTH : "Analyze profit, margin and discount impact by group" — plain, grey
     *
     * @return The fully built title panel
     */
    private JPanel buildTitlePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);

        JLabel title = new JLabel("Profitability Optimization");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(PRIMARY);
        panel.add(title, BorderLayout.WEST);

        JLabel subtitle = new JLabel("Analyze profit, margin and discount impact by group");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitle.setForeground(Color.GRAY);
        panel.add(subtitle, BorderLayout.SOUTH);

        return panel;
    }


    // =========================================================================
    // CENTER PANEL
    // =========================================================================

    /**
     * METHOD (Private): buildCenterPanel()
     *
     * Assembles filter bar (NORTH) and results split pane (CENTER).
     *
     * @return The fully built center panel
     */
    private JPanel buildCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BG);
        panel.add(buildFilterPanel(),  BorderLayout.NORTH);
        panel.add(buildResultsPanel(), BorderLayout.CENTER);
        return panel;
    }


    // =========================================================================
    // FILTER PANEL
    // =========================================================================

    /**
     * METHOD (Private): buildFilterPanel()
     *
     * Builds the filter bar with five controls — one more than MainAnalysis
     * due to the additional Metric dropdown.
     *
     * Identical to MainAnalysis for date spinners, Group By, and Top N.
     * The extra Metric dropdown allows the user to choose which financial
     * metric drives the chart Y axis, without affecting the table.
     *
     * Components left to right:
     * "Start Date:" + startDateSpinner | "End Date:" + endDateSpinner
     * "Group By:" + groupByBox | "Show:" + topNBox
     * "Metric:" + metricBox | Apply | errorLabel
     *
     * @return The fully built filter panel
     */
    private JPanel buildFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));

        SpinnerDateModel startModel = new SpinnerDateModel();
        SpinnerDateModel endModel   = new SpinnerDateModel();
        startDateSpinner = new JSpinner(startModel);
        endDateSpinner   = new JSpinner(endModel);

        JSpinner.DateEditor startEditor = new JSpinner.DateEditor(startDateSpinner, "MM/dd/yyyy");
        JSpinner.DateEditor endEditor   = new JSpinner.DateEditor(endDateSpinner,   "MM/dd/yyyy");
        startDateSpinner.setEditor(startEditor);
        endDateSpinner.setEditor(endEditor);
        startDateSpinner.setPreferredSize(new Dimension(110, 28));
        endDateSpinner.setPreferredSize(new Dimension(110, 28));

        groupByBox = new JComboBox<>(GROUP_BY_OPTIONS);
        groupByBox.setPreferredSize(new Dimension(160, 28));

        topNBox = new JComboBox<>(new String[]{"Top 5", "Top 10", "Top 25", "All"});
        topNBox.setPreferredSize(new Dimension(90, 28));

        metricBox = new JComboBox<>(METRIC_OPTIONS);
        metricBox.setPreferredSize(new Dimension(160, 28));

        JButton applyBtn = new JButton("Apply");
        styleButton(applyBtn, PRIMARY);
        applyBtn.addActionListener(e -> applyFilters());

        errorLabel = new JLabel(" ");
        errorLabel.setForeground(new Color(200, 50, 50));
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        panel.add(new JLabel("Start Date:")); panel.add(startDateSpinner);
        panel.add(new JLabel("End Date:"));   panel.add(endDateSpinner);
        panel.add(new JLabel("Group By:"));   panel.add(groupByBox);
        panel.add(new JLabel("Show:"));       panel.add(topNBox);
        panel.add(new JLabel("Metric:"));     panel.add(metricBox);
        panel.add(applyBtn);
        panel.add(errorLabel);

        return panel;
    }


    // =========================================================================
    // RESULTS PANEL
    // =========================================================================

    /**
     * METHOD (Private): buildResultsPanel()
     *
     * Builds the JSplitPane with chart container (top) and table (bottom).
     * Both start with italic grey placeholder labels.
     *
     * @return The fully built JSplitPane
     */
    private JSplitPane buildResultsPanel() {
        chartContainer = new JPanel(new BorderLayout());
        chartContainer.setBackground(BG);
        chartContainer.setPreferredSize(new Dimension(0, 350));
        JLabel ph1 = new JLabel("Apply filters to view the chart.", SwingConstants.CENTER);
        ph1.setForeground(Color.GRAY);
        ph1.setFont(new Font("Arial", Font.ITALIC, 14));
        chartContainer.add(ph1, BorderLayout.CENTER);

        tableScrollPane = new JScrollPane();
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Results"));
        tableScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        tableScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        JLabel ph2 = new JLabel("Apply filters to view results.", SwingConstants.CENTER);
        ph2.setForeground(Color.GRAY);
        ph2.setFont(new Font("Arial", Font.ITALIC, 14));
        tableScrollPane.setViewportView(ph2);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, chartContainer, tableScrollPane);
        split.setDividerLocation(350);
        split.setResizeWeight(0.55);
        split.setBorder(null);
        return split;
    }


    // =========================================================================
    // APPLY FILTERS
    // =========================================================================

    /**
     * METHOD (Private): applyFilters()
     *
     * Reads filter controls, validates the date range, queries MySQL,
     * and updates chart and table.
     *
     * Same date conversion logic as MainAnalysis:
     * JSpinner → java.util.Date → Instant → ZonedDateTime → LocalDate.
     *
     * Also reads the selected metric from metricBox and passes it to
     * both updateChart() and updateChartToggle() — unlike MainAnalysis
     * where no metric selection exists.
     *
     * Called by: Apply button ActionListener in buildFilterPanel()
     */
    private void applyFilters() {
        errorLabel.setText(" ");

        java.util.Date startUtil = (java.util.Date) startDateSpinner.getValue();
        java.util.Date endUtil   = (java.util.Date) endDateSpinner.getValue();
        LocalDate startDate = startUtil.toInstant()
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        LocalDate endDate   = endUtil.toInstant()
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate();

        if (startDate.isAfter(endDate)) {
            errorLabel.setText("⚠  Start date cannot be after end date.");
            return;
        }

        String groupByLabel  = (String) groupByBox.getSelectedItem();
        String groupByColumn = GROUP_BY_COLUMNS.get(groupByLabel);
        String topNSelection = (String) topNBox.getSelectedItem();
        int    limit         = parseTopN(topNSelection);
        String metric        = (String) metricBox.getSelectedItem();

        Map<String, double[]> data = queryData(groupByColumn, startDate, endDate, limit);

        if (data.isEmpty()) {
            errorLabel.setText("⚠  No results found for the selected filters.");
            clearResults();
            return;
        }

        updateChart(data, groupByLabel, metric);
        updateTable(data, groupByLabel);
        updateChartToggle(data, groupByLabel, metric);
    }


    // =========================================================================
    // QUERY DATA
    // =========================================================================

    /**
     * METHOD (Private): queryData(String column, LocalDate start, LocalDate end, int limit)
     *
     * Executes the profitability SQL query and returns results as a LinkedHashMap.
     *
     * DATA ARRAY LAYOUT — 9 metrics per group (documented in the source):
     *  [0] total_orders                 — COUNT(*)
     *  [1] total_units                  — SUM(order_item_quantity)
     *  [2] total_sales                  — SUM(sales)
     *  [3] total_profit                 — SUM(benefit_per_order)
     *  [4] avg_profit_per_order         — AVG(order_profit_per_order)
     *  [5] avg_profit_ratio (%)         — AVG(order_item_profit_ratio) × 100
     *  [6] avg_discount_rate (%)        — AVG(order_item_discount_rate) × 100
     *  [7] total_discount               — SUM(order_item_discount)
     *  [8] total_revenue_before_discount— SUM(order_item_total)
     *
     * ORDER BY total_profit DESC — highest profit groups appear first.
     * This means rank 1 in the table is always the most profitable group.
     *
     * LIMIT CLAUSE — same pattern as MainAnalysis:
     *  limit > 0 → "LIMIT N" appended
     *  limit = 0 → no clause (All selected)
     *
     * Same TEXT BLOCK and .formatted() pattern as MainAnalysis.
     * Same date parameter binding via Date.valueOf(LocalDate).
     *
     * @param column  The MySQL column name to group by
     * @param start   The start date of the filter range
     * @param end     The end date of the filter range
     * @param limit   Max number of results (0 = no limit)
     * @return A LinkedHashMap of group name → double[9] metrics, ordered by profit DESC
     */
    private Map<String, double[]> queryData(String column, LocalDate start,
                                            LocalDate end, int limit) {
        Map<String, double[]> result = new LinkedHashMap<>();
        String limitClause = (limit > 0) ? "LIMIT " + limit : "";

        String sql = """
                SELECT %s AS grp,
                       COUNT(*) AS total_orders,
                       SUM(order_item_quantity) AS total_units,
                       SUM(sales) AS total_sales,
                       SUM(benefit_per_order) AS total_profit,
                       AVG(order_profit_per_order) AS avg_profit_per_order,
                       AVG(order_item_profit_ratio) * 100 AS avg_profit_ratio,
                       AVG(order_item_discount_rate) * 100 AS avg_discount_rate,
                       SUM(order_item_discount) AS total_discount,
                       SUM(order_item_total) AS total_revenue_before_discount
                FROM warehouse_data
                WHERE order_status != 'CANCELED'
                  AND order_date BETWEEN ? AND ?
                  AND %s IS NOT NULL AND %s != ''
                GROUP BY grp
                ORDER BY total_profit DESC
                %s
                """.formatted(column, column, column, limitClause);

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(start));
            ps.setDate(2, Date.valueOf(end));

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                result.put(rs.getString("grp"), new double[]{
                        rs.getDouble("total_orders"),                 // [0]
                        rs.getDouble("total_units"),                  // [1]
                        rs.getDouble("total_sales"),                  // [2]
                        rs.getDouble("total_profit"),                 // [3]
                        rs.getDouble("avg_profit_per_order"),         // [4]
                        rs.getDouble("avg_profit_ratio"),             // [5]
                        rs.getDouble("avg_discount_rate"),            // [6]
                        rs.getDouble("total_discount"),               // [7]
                        rs.getDouble("total_revenue_before_discount") // [8]
                });
            }
        } catch (SQLException e) {
            System.err.println("❌ Profitability query error: " + e.getMessage());
        }
        return result;
    }


    // =========================================================================
    // UPDATE CHART
    // =========================================================================

    /**
     * METHOD (Private): updateChart(Map<String, double[]> data, String groupLabel, String metric)
     *
     * Builds a single-series JFreeChart for the selected metric.
     *
     * UNIQUE TO THIS PANEL — TWO SWITCH EXPRESSIONS:
     *
     * Switch 1 — VALUE SELECTION:
     * Translates the selected metric label to the correct array index:
     *  "Total Profit"        → [3]
     *  "Total Sales"         → [2]
     *  "Avg Profit Ratio %"  → [5]
     *  "Avg Discount Rate %" → [6]
     *
     * Switch 2 — Y-AXIS LABEL:
     * Generates a descriptive Y axis label that includes the unit:
     *  "Total Profit"        → "Total Profit ($)"
     *  "Total Sales"         → "Total Sales ($)"
     *  "Avg Profit Ratio %"  → "Avg Profit Ratio (%)"
     *  "Avg Discount Rate %" → "Avg Discount Rate (%)"
     * This avoids raw metric names like "Total Profit" on the Y axis
     * and replaces them with properly formatted labels including units.
     *
     * Using a separate yAxisLabel variable keeps the chart title clean
     * (e.g. "Total Profit by Category Name") while the Y axis shows
     * the unit ("Total Profit ($)").
     *
     * Smart CENTER replacement — same pattern as all other panels.
     *
     * @param data        The query results map
     * @param groupLabel  The display label for the X axis and chart title
     * @param metric      The selected metric from metricBox
     */
    private void updateChart(Map<String, double[]> data, String groupLabel, String metric) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, double[]> entry : data.entrySet()) {
            double value = switch (metric) {
                case "Total Profit"        -> entry.getValue()[3];
                case "Total Sales"         -> entry.getValue()[2];
                case "Avg Profit Ratio %"  -> entry.getValue()[5];
                case "Avg Discount Rate %" -> entry.getValue()[6];
                default                    -> entry.getValue()[3];
            };
            dataset.addValue(value, metric, entry.getKey());
        }

        // Separate Y axis label with units — cleaner than using raw metric name
        String yAxisLabel = switch (metric) {
            case "Total Profit"        -> "Total Profit ($)";
            case "Total Sales"         -> "Total Sales ($)";
            case "Avg Profit Ratio %"  -> "Avg Profit Ratio (%)";
            case "Avg Discount Rate %" -> "Avg Discount Rate (%)";
            default                    -> metric;
        };

        JFreeChart chart;
        if (showBarChart) {
            chart = ChartFactory.createBarChart(
                    metric + " by " + groupLabel,
                    groupLabel, yAxisLabel,
                    dataset, PlotOrientation.VERTICAL, false, true, false);
            CategoryPlot plot = chart.getCategoryPlot();
            ((BarRenderer) plot.getRenderer()).setSeriesPaint(0, PRIMARY);
            plot.setBackgroundPaint(Color.WHITE);
        } else {
            chart = ChartFactory.createLineChart(
                    metric + " by " + groupLabel,
                    groupLabel, yAxisLabel,
                    dataset, PlotOrientation.VERTICAL, false, true, false);
            CategoryPlot plot = chart.getCategoryPlot();
            LineAndShapeRenderer r = (LineAndShapeRenderer) plot.getRenderer();
            r.setSeriesPaint(0, PRIMARY);
            r.setSeriesShapesVisible(0, true);
            plot.setBackgroundPaint(Color.WHITE);
        }

        chart.setBackgroundPaint(Color.WHITE);
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setMouseWheelEnabled(true);

        // Replace only CENTER — leave NORTH toggle panel intact
        BorderLayout layout = (BorderLayout) chartContainer.getLayout();
        Component center = layout.getLayoutComponent(BorderLayout.CENTER);
        if (center != null) chartContainer.remove(center);
        chartContainer.add(chartPanel, BorderLayout.CENTER);
        chartContainer.revalidate();
        chartContainer.repaint();
    }


    // =========================================================================
    // CHART TOGGLE
    // =========================================================================

    /**
     * METHOD (Private): updateChartToggle(Map<String, double[]> data,
     *                   String groupLabel, String metric)
     *
     * Adds (or refreshes) the Bar/Line toggle buttons above the chart.
     * Same pattern as all other panels — removes old NORTH first,
     * active type in PRIMARY, inactive in GRAY.
     *
     * Takes metric as a parameter (unlike MainAnalysis which passes
     * showBarChart as a boolean) because updateChart() here requires
     * the metric string to know which value to plot.
     *
     * @param data        Passed through to updateChart()
     * @param groupLabel  Passed through to updateChart()
     * @param metric      Passed through to updateChart()
     */
    private void updateChartToggle(Map<String, double[]> data, String groupLabel, String metric) {
        BorderLayout layout = (BorderLayout) chartContainer.getLayout();
        Component north = layout.getLayoutComponent(BorderLayout.NORTH);
        if (north != null) chartContainer.remove(north);

        JPanel togglePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
        togglePanel.setBackground(BG);

        JButton barBtn  = new JButton("Bar");
        JButton lineBtn = new JButton("Line");
        styleButton(barBtn,  showBarChart ? PRIMARY : Color.GRAY);
        styleButton(lineBtn, showBarChart ? Color.GRAY : PRIMARY);

        barBtn.addActionListener(e -> {
            showBarChart = true;
            updateChart(data, groupLabel, metric);
            styleButton(barBtn, PRIMARY); styleButton(lineBtn, Color.GRAY);
        });
        lineBtn.addActionListener(e -> {
            showBarChart = false;
            updateChart(data, groupLabel, metric);
            styleButton(barBtn, Color.GRAY); styleButton(lineBtn, PRIMARY);
        });

        togglePanel.add(barBtn);
        togglePanel.add(lineBtn);
        chartContainer.add(togglePanel, BorderLayout.NORTH);
        chartContainer.revalidate();
        chartContainer.repaint();
    }


    // =========================================================================
    // UPDATE TABLE
    // =========================================================================

    /**
     * METHOD (Private): updateTable(Map<String, double[]> data, String groupLabel)
     *
     * Builds the results table showing ALL 9 financial metrics plus Rank
     * and % of Total Profit — 12 columns total.
     *
     * COLUMNS:
     *  Col 0  : Rank
     *  Col 1  : Group name (uses groupLabel as column header)
     *  Col 2  : Total Orders
     *  Col 3  : Total Units
     *  Col 4  : Revenue Before Disc.
     *  Col 5  : Total Sales ($)
     *  Col 6  : Total Profit ($)
     *  Col 7  : Avg Profit/Order
     *  Col 8  : Avg Profit Ratio %
     *  Col 9  : Avg Discount Rate %
     *  Col 10 : Total Discount ($)
     *  Col 11 : % of Total Profit
     *
     * COLUMN TYPES:
     *  Col 0 → Integer (rank, sorts numerically)
     *  Col 1 → String  (group name)
     *  All others → Double (numeric metrics)
     *
     * % OF TOTAL PROFIT:
     * Calculated using a stream to sum all profit values first:
     *   data.values().stream().mapToDouble(v -> v[3]).sum()
     * Then each row's profit divided by grandTotalProfit × 100.
     * Guards against division by zero with "grandTotalProfit != 0 ? ... : 0.0"
     *
     * TWO CELL RENDERERS:
     *
     * 1. numRenderer — formats Double values using a SWITCH EXPRESSION
     *    with COMMA-SEPARATED CASES (a modern Java feature):
     *     case 2, 3      → "1234" (no decimals — orders and units are counts)
     *     case 4,5,6,7,10→ "$1234.56" (dollar amounts)
     *     case 8, 9, 11  → "23.4%" (percentages)
     *     default        → "1234.56" (fallback two-decimal format)
     *    Applied to columns 2 through 11.
     *
     * 2. leftRenderer — left-aligns the group name column (col 1).
     *    numRenderer right-aligns everything, but a text column like the
     *    group name looks better left-aligned. A separate renderer is
     *    created and applied only to column 1.
     *
     * AUTO_RESIZE_OFF:
     *  Active here (unlike SupplierPerformance where it was commented out).
     *  With 12 columns, automatic column resizing would make each column
     *  too narrow to read. Fixed preferred widths + horizontal scroll is better.
     *
     * @param data        The query results map
     * @param groupLabel  The display label used as the second column header
     */
    private void updateTable(Map<String, double[]> data, String groupLabel) {
        String[] cols = {
                "Rank", groupLabel,
                "Total Orders", "Total Units",
                "Revenue Before Disc.", "Total Sales ($)", "Total Profit ($)",
                "Avg Profit/Order", "Avg Profit Ratio %", "Avg Discount Rate %",
                "Total Discount ($)", "% of Total Profit"
        };

        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                if (c == 0) return Integer.class;
                if (c == 1) return String.class;
                return Double.class;
            }
        };

        // Sum all profit values for % of Total Profit calculation
        double grandTotalProfit = data.values().stream()
                .mapToDouble(v -> v[3]).sum();

        int rank = 1;
        for (Map.Entry<String, double[]> entry : data.entrySet()) {
            double[] v   = entry.getValue();
            double   pct = grandTotalProfit != 0 ? (v[3] * 100.0 / grandTotalProfit) : 0.0;
            model.addRow(new Object[]{
                    rank++,
                    entry.getKey(), // group name
                    v[0],           // total orders     [0]
                    v[1],           // total units       [1]
                    v[8],           // revenue before disc [8]
                    v[2],           // total sales       [2]
                    v[3],           // total profit      [3]
                    v[4],           // avg profit/order  [4]
                    v[5],           // avg profit ratio % [5]
                    v[6],           // avg discount rate % [6]
                    v[7],           // total discount    [7]
                    pct             // % of total profit (calculated)
            });
        }

        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.getTableHeader().setBackground(PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF); // fixed widths + horizontal scroll
        table.setRowSorter(new TableRowSorter<>(model));

        // Numeric renderer with comma-separated switch cases per column type
        DefaultTableCellRenderer numRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                                                           boolean sel, boolean focus, int row, int col) {
                if (value instanceof Double d) {
                    value = switch (col) {
                        case 2, 3        -> String.format("%.0f",   d); // orders, units (counts)
                        case 4, 5, 6,
                             7, 10       -> String.format("$%.2f",  d); // dollar amounts
                        case 8, 9, 11    -> String.format("%.1f%%", d); // percentages
                        default          -> String.format("%.2f",   d); // fallback
                    };
                }
                setHorizontalAlignment(SwingConstants.RIGHT);
                return super.getTableCellRendererComponent(t, value, sel, focus, row, col);
            }
        };

        // Left-align the group name column specifically
        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer();
        leftRenderer.setHorizontalAlignment(SwingConstants.LEFT);
        table.getColumnModel().getColumn(1).setCellRenderer(leftRenderer);

        // Apply numeric renderer to all other data columns
        for (int c = 2; c < cols.length; c++)
            table.getColumnModel().getColumn(c).setCellRenderer(numRenderer);

        // Set preferred column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(45);  // Rank
        table.getColumnModel().getColumn(1).setPreferredWidth(145); // Group name
        int[] widths = {100, 95, 160, 115, 115, 115, 120, 145, 150, 125};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i + 2).setPreferredWidth(widths[i]);

        tableScrollPane.setViewportView(table);
        tableScrollPane.revalidate();
        tableScrollPane.repaint();
    }


    // =========================================================================
    // PRIVATE HELPER METHODS
    // =========================================================================

    /**
     * METHOD (Private Helper): clearResults()
     *
     * Resets chart and table to "No results to display." placeholders.
     * Called when the query returns no rows.
     */
    private void clearResults() {
        chartContainer.removeAll();
        JLabel ph = new JLabel("No results to display.", SwingConstants.CENTER);
        ph.setForeground(Color.GRAY);
        chartContainer.add(ph, BorderLayout.CENTER);
        chartContainer.revalidate();
        chartContainer.repaint();

        JLabel ph2 = new JLabel("No results to display.", SwingConstants.CENTER);
        ph2.setForeground(Color.GRAY);
        tableScrollPane.setViewportView(ph2);
        tableScrollPane.revalidate();
    }

    /**
     * METHOD (Private Helper): parseTopN(String selection)
     *
     * Converts the Top N dropdown selection to an integer limit value.
     *  "Top 5"  → 5
     *  "Top 10" → 10
     *  "Top 25" → 25
     *  "All"    → 0 (no LIMIT clause added)
     *
     * @param selection  The string selected in the topNBox dropdown
     * @return The integer limit, or 0 for no limit
     */
    private int parseTopN(String selection) {
        return switch (selection) {
            case "Top 5"  -> 5;
            case "Top 10" -> 10;
            case "Top 25" -> 25;
            default       -> 0;
        };
    }

    /**
     * METHOD (Private Helper): styleButton(JButton btn, Color color)
     *
     * Applies consistent styling to Apply, Bar, and Line buttons.
     *
     * @param btn    The button to style
     * @param color  The background color (PRIMARY for active, GRAY for inactive)
     */
    private void styleButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}
