package com.groupSDP.features;

/**
 * IMPORT: DatabaseConnection
 *
 * Brings the DatabaseConnection Singleton into scope so queryData()
 * can get the live MySQL connection to execute queries.
 */
import com.groupSDP.db.DatabaseConnection;

/**
 * IMPORTS: JFreeChart library
 *
 *  - ChartFactory           : creates bar and line chart objects
 *  - ChartPanel             : wraps a JFreeChart so it can be added to the UI
 *  - JFreeChart             : the chart object holding all visual settings
 *  - CategoryPlot           : the plot area — used to set background color
 *  - PlotOrientation        : VERTICAL constant — bars/lines go upward
 *  - LineAndShapeRenderer   : renderer for line charts — enables dots at points
 *                             Note: BarRenderer is NOT imported here because
 *                             the bar chart color is not customized in this panel —
 *                             JFreeChart uses its default color palette for bars
 *  - DefaultCategoryDataset : data container for category charts —
 *                             stores (value, series, category) triplets
 */
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

/**
 * IMPORT: javax.swing.*
 *
 * Wildcard import covering all Swing components used in this file:
 *  - JPanel          : base class + inner containers
 *  - JLabel          : title, subtitle, filter labels, placeholder text
 *  - JComboBox       : Year, Group By, and Value dropdowns
 *  - JButton         : Apply, Bar, Line buttons
 *  - JScrollPane     : wraps the results table
 *  - JTable          : the results table
 *  - JSplitPane      : divides results into chart (top) and table (bottom)
 *  - BorderFactory   : creates compound, line, empty, titled borders
 *  - FlowLayout      : arranges filter bar components horizontally
 *  - SwingConstants  : CENTER and RIGHT constants for alignment
 */
import javax.swing.*;

/**
 * IMPORT: DefaultTableCellRenderer
 *
 * Used to create a custom cell renderer that formats Double values
 * as currency ("$1234.56") or integers ("1234") depending on the
 * selected metric. Lives in javax.swing.table — not covered by wildcard.
 */
import javax.swing.table.DefaultTableCellRenderer;

/**
 * IMPORT: DefaultTableModel
 *
 * The data model behind the JTable.
 * Lives in javax.swing.table — not covered by the javax.swing.* wildcard.
 */
import javax.swing.table.DefaultTableModel;

/**
 * IMPORT: TableRowSorter
 *
 * Enables click-to-sort on table column headers.
 * Lives in javax.swing.table — not covered by the wildcard.
 */
import javax.swing.table.TableRowSorter;

/**
 * IMPORT: java.awt.*
 *
 * Wildcard import covering all AWT classes used:
 *  - BorderLayout  : positions title (NORTH) and center panel (CENTER)
 *  - FlowLayout    : arranges filter bar components in a row
 *  - Color         : colors for backgrounds, text, borders
 *  - Font          : font family, style, and size
 *  - Dimension     : sizes for dropdowns, chart container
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
 */
import java.sql.*;

/**
 * IMPORT: java.util.*
 *
 * Wildcard import covering all Java utility classes used:
 *  - LinkedHashMap   : preserves insertion order — used for GROUP_BY_COLUMNS
 *                      and the nested data map
 *  - LinkedHashSet   : a Set that preserves insertion order — used to collect
 *                      unique group names in query order
 *  - ArrayList       : resizable list used for groupNames
 *  - Arrays          : provides Arrays.sort() used to sort months by total
 *  - Map             : interface type for the data maps
 *  - Set             : interface type for groupSet
 */
import java.util.*;

import java.util.List;

/**
 * CLASS: DemandForecast
 *
 * A feature panel that shows monthly demand data broken down by any
 * grouping dimension (customer, product, market, etc.) for a selected year.
 *
 * KEY DIFFERENCE from MainAnalysis:
 * The data structure here is a NESTED MAP:
 *   Map<Integer, Map<String, Double>>
 *   → month number (1–12) → group name → metric value
 *
 * This allows the chart to display MULTIPLE SERIES simultaneously —
 * one series per group — each plotted across all 12 months.
 * MainAnalysis only shows a single series (Total Sales).
 *
 * "extends JPanel" : this IS a panel — passed directly to
 * DashboardFrame.showPanel() and displayed in the content area.
 *
 * Structure:
 *  - NORTH  : title panel
 *  - CENTER : center panel
 *               - NORTH  : filter panel (year, group by, value, apply)
 *               - CENTER : results split pane (chart top, table bottom)
 */
public class DemandForecast extends JPanel {

    // =========================================================================
    // CONSTANTS
    // =========================================================================

    /**
     * CONSTANT: PRIMARY
     * Dark blue color — titles, button backgrounds, table header.
     */
    private static final Color PRIMARY = new Color(30, 60, 114);

    /**
     * CONSTANT: BG
     * White background color for the main panel and containers.
     */
    private static final Color BG = Color.WHITE;

    /**
     * CONSTANT: MONTHS
     *
     * Short month name labels used as X axis categories in the chart
     * and as cell values in the Month column of the table.
     * Index 0 = "Jan" (month 1), Index 11 = "Dec" (month 12).
     * Used with MONTHS[m - 1] to convert a 1-based month number to a label.
     */
    private static final String[] MONTHS = {
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    /**
     * CONSTANT: GROUP_BY_OPTIONS
     * Display labels for the Group By dropdown.
     * Each maps to a MySQL column name via GROUP_BY_COLUMNS.
     */
    private static final String[] GROUP_BY_OPTIONS = {
            "Customer ID", "Customer Segment", "Market", "Order Region",
            "Order Country", "Department Name", "Category Name", "Product Name"
    };

    /**
     * CONSTANT: GROUP_BY_COLUMNS
     *
     * Maps each Group By display label to its MySQL column name.
     * LinkedHashMap preserves the insertion order matching GROUP_BY_OPTIONS.
     * Populated in a static initializer block — runs once when the class loads.
     */
    private static final Map<String, String> GROUP_BY_COLUMNS = new LinkedHashMap<>();
    static {
        GROUP_BY_COLUMNS.put("Customer ID",      "customer_id");
        GROUP_BY_COLUMNS.put("Customer Segment", "customer_segment");
        GROUP_BY_COLUMNS.put("Market",           "market");
        GROUP_BY_COLUMNS.put("Order Region",     "order_region");
        GROUP_BY_COLUMNS.put("Order Country",    "order_country");
        GROUP_BY_COLUMNS.put("Department Name",  "department_name");
        GROUP_BY_COLUMNS.put("Category Name",    "category_name");
        GROUP_BY_COLUMNS.put("Product Name",     "product_name");
    }

    /**
     * CONSTANT: VALUE_OPTIONS
     *
     * The three metric options available in the Value dropdown.
     * Each maps to a different SQL aggregate expression in queryData():
     *  - "Item Quantity"  → SUM(order_item_quantity)
     *  - "Order Quantity" → COUNT(*)
     *  - "Sales"          → SUM(sales)
     */
    private static final String[] VALUE_OPTIONS = {
            "Item Quantity", "Order Quantity", "Sales"
    };


    // =========================================================================
    // UI COMPONENT ATTRIBUTES
    // =========================================================================

    /**
     * ATTRIBUTE: yearBox
     * Dropdown populated with the last 20 years, most recent first.
     * Generated dynamically in buildFilterPanel() using the current year.
     */
    private JComboBox<String> yearBox;

    /**
     * ATTRIBUTE: groupByBox
     * Dropdown populated with GROUP_BY_OPTIONS.
     * The selected value is translated to a column name via GROUP_BY_COLUMNS.
     */
    private JComboBox<String> groupByBox;

    /**
     * ATTRIBUTE: valueBox
     * Dropdown populated with VALUE_OPTIONS.
     * The selected value determines which SQL aggregate is used in the query.
     */
    private JComboBox<String> valueBox;

    /**
     * ATTRIBUTE: errorLabel
     * Displays inline error messages in the filter bar.
     * Initialized with " " to reserve space before any error appears.
     */
    private JLabel errorLabel;

    /**
     * ATTRIBUTE: chartContainer
     * Holds the chart (CENTER) and toggle buttons (NORTH).
     * Only the CENTER is replaced on chart updates — NORTH is preserved.
     */
    private JPanel chartContainer;

    /**
     * ATTRIBUTE: tableScrollPane
     * Scrollable container for the results table.
     * Viewport replaced with a new JTable on each Apply press.
     */
    private JScrollPane tableScrollPane;

    /**
     * ATTRIBUTE: showBarChart
     * Tracks current chart type: true = bar, false = line.
     * Defaults to true — bar chart shown first.
     * Used by updateChartToggle() to style toggle buttons correctly.
     */
    private boolean showBarChart = true;


    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * CONSTRUCTOR: DemandForecast()
     *
     * Creates the panel and immediately builds its UI.
     * Same structure as all other feature panels.
     *
     * Called by: DashboardFrame → "Demand Forecast" sidebar button ActionListener
     */
    public DemandForecast() {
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
     *  - WEST  : "Demand Forecast" — bold, large, dark blue
     *  - SOUTH : "Monthly demand analysis by group and year" — plain, grey
     *
     * @return The fully built title panel
     */
    private JPanel buildTitlePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);

        JLabel title = new JLabel("Demand Forecast");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(PRIMARY);
        panel.add(title, BorderLayout.WEST);

        JLabel subtitle = new JLabel("Monthly demand analysis by group and year");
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
     * Builds the filter bar with three dropdowns and an Apply button.
     *
     * YEAR DROPDOWN — dynamically generated:
     *  java.time.Year.now().getValue() gets the current year as an integer.
     *  A String array of 20 years is built counting backwards from the
     *  current year (e.g. 2026, 2025, 2024 ... 2007).
     *  This means the dropdown always reflects the actual current year
     *  without needing to hardcode any values.
     *
     * Components left to right:
     *  "Year:" + yearBox
     *  "Group By:" + groupByBox
     *  "Value:" + valueBox
     *  Apply button
     *  errorLabel
     *
     * @return The fully built filter panel
     */
    private JPanel buildFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));

        // Generate years dynamically: current year down to 20 years ago
        int currentYear = java.time.Year.now().getValue();
        String[] years = new String[20];
        for (int i = 0; i < 20; i++) years[i] = String.valueOf(currentYear - i);
        yearBox = new JComboBox<>(years);
        yearBox.setPreferredSize(new Dimension(90, 28));

        groupByBox = new JComboBox<>(GROUP_BY_OPTIONS);
        groupByBox.setPreferredSize(new Dimension(160, 28));

        valueBox = new JComboBox<>(VALUE_OPTIONS);
        valueBox.setPreferredSize(new Dimension(145, 28));

        JButton applyBtn = new JButton("Apply");
        styleButton(applyBtn, PRIMARY);
        applyBtn.addActionListener(e -> applyFilters());

        errorLabel = new JLabel(" ");
        errorLabel.setForeground(new Color(200, 50, 50));
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        panel.add(new JLabel("Year:"));     panel.add(yearBox);
        panel.add(new JLabel("Group By:")); panel.add(groupByBox);
        panel.add(new JLabel("Value:"));    panel.add(valueBox);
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
     * setPreferredSize(0, 350) on chartContainer: height 350px, width 0
     * (0 means "take whatever width is available" — BorderLayout fills it).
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
     * Reads filters, calls queryData(), and updates chart and table.
     *
     * DATA STRUCTURE:
     * Unlike MainAnalysis which uses Map<String, double[]>, this panel uses
     * a NESTED MAP:
     *   Map<Integer, Map<String, Double>>
     *   outer key = month number (1–12)
     *   inner key = group name (e.g. "Europe", "Consumer")
     *   value     = the metric value for that group in that month
     *
     * This structure is needed because the chart shows multiple series
     * (one per group) each spanning 12 months — so every combination of
     * month + group needs its own value stored.
     *
     * queryData() is VOID — it fills the data map and groupNames list
     * that are passed to it as parameters. This is different from
     * MainAnalysis where queryData() returns a map.
     *
     * groupNames.isEmpty() is used to check for no results —
     * if no groups were found in the query, nothing can be displayed.
     *
     * Called by: Apply button ActionListener in buildFilterPanel()
     */
    private void applyFilters() {
        errorLabel.setText(" ");

        int    year          = Integer.parseInt((String) yearBox.getSelectedItem());
        String groupByLabel  = (String) groupByBox.getSelectedItem();
        String groupByColumn = GROUP_BY_COLUMNS.get(groupByLabel);
        String valueLabel    = (String) valueBox.getSelectedItem();

        // Nested map: month (1-12) → group name → metric value
        Map<Integer, Map<String, Double>> data = new LinkedHashMap<>();
        List<String> groupNames = new ArrayList<>();

        queryData(year, groupByColumn, valueLabel, data, groupNames);

        if (groupNames.isEmpty()) {
            errorLabel.setText("⚠  No results found for the selected filters.");
            clearResults();
            return;
        }

        updateChart(data, groupNames, groupByLabel, valueLabel);
        updateChartToggle(data, groupNames, groupByLabel, valueLabel);
        updateTable(data, groupNames, valueLabel);
    }


    // =========================================================================
    // QUERY DATA
    // =========================================================================

    /**
     * METHOD (Private, Void): queryData(int year, String groupByColumn,
     *                          String valueLabel, Map<Integer, Map<String, Double>> data,
     *                          List<String> groupNames)
     *
     * Executes the SQL query and fills the data map and groupNames list.
     *
     * WHY VOID (not a return value)?
     * This method needs to populate TWO things: the nested data map AND
     * the flat groupNames list. Java methods can only return one value,
     * so instead both containers are passed in as parameters and filled
     * directly — the caller's variables are updated in place.
     *
     * VALUE EXPRESSION — switch expression:
     *  Translates the selected metric label into the correct SQL aggregate:
     *   "Item Quantity"  → SUM(order_item_quantity)
     *   "Order Quantity" → COUNT(*)
     *   "Sales"          → SUM(sales)
     *
     * SQL STRUCTURE:
     *  Selects month number, group name, and the metric value.
     *  Excludes CANCELED orders.
     *  Filters by the selected year using YEAR(order_date).
     *  Excludes null/empty group values.
     *  Groups by month AND group to get one value per combination.
     *  Orders by month first, then group name alphabetically.
     *
     * PRE-INITIALIZATION:
     *  "for (int m = 1; m <= 12; m++) data.put(m, new LinkedHashMap<>())"
     *  All 12 months are added to the map BEFORE the query runs.
     *  This ensures every month has an entry even if no orders exist
     *  in that month — those months will simply have empty inner maps,
     *  and getOrDefault(grp, 0.0) returns 0 for missing groups.
     *
     * groupSet (LinkedHashSet):
     *  Collects unique group names in the order they first appear in the results.
     *  LinkedHashSet prevents duplicates while preserving insertion order.
     *  After the query, groupNames.addAll(groupSet) transfers them to the list.
     *
     * @param year          The selected year to filter by
     * @param groupByColumn The MySQL column name to group by
     * @param valueLabel    The selected metric label
     * @param data          The nested map to fill with results (modified in place)
     * @param groupNames    The list to fill with unique group names (modified in place)
     */
    private void queryData(int year, String groupByColumn, String valueLabel,
                           Map<Integer, Map<String, Double>> data,
                           List<String> groupNames) {

        String valueExpr = switch (valueLabel) {
            case "Item Quantity"  -> "SUM(order_item_quantity)";
            case "Order Quantity" -> "COUNT(*)";
            case "Sales"          -> "SUM(sales)";
            default               -> "SUM(order_item_quantity)";
        };

        String sql = """
                SELECT MONTH(order_date) AS month_num,
                       %s AS grp,
                       %s AS val
                FROM warehouse_data
                WHERE order_status != 'CANCELED'
                  AND YEAR(order_date) = ?
                  AND %s IS NOT NULL AND %s != ''
                GROUP BY month_num, grp
                ORDER BY month_num, grp
                """.formatted(groupByColumn, valueExpr, groupByColumn, groupByColumn);

        // Pre-initialize all 12 months so every month has an entry
        for (int m = 1; m <= 12; m++) data.put(m, new LinkedHashMap<>());

        Set<String> groupSet = new LinkedHashSet<>();

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, year);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int    month = rs.getInt("month_num");
                String grp   = rs.getString("grp");
                double val   = rs.getDouble("val");
                data.get(month).put(grp, val);  // store value at [month][group]
                groupSet.add(grp);              // track unique groups in order
            }

        } catch (SQLException e) {
            System.err.println("❌ Demand Forecast query error: " + e.getMessage());
        }

        groupNames.addAll(groupSet);
    }


    // =========================================================================
    // UPDATE CHART
    // =========================================================================

    /**
     * METHOD (Private): updateChart(Map<Integer, Map<String, Double>> data,
     *                   List<String> groupNames, String groupByLabel, String valueLabel)
     *
     * Builds a multi-series JFreeChart from the nested data map.
     *
     * MULTI-SERIES DATASET:
     * Unlike MainAnalysis (one series), this chart has ONE SERIES PER GROUP.
     * The outer loop iterates over groups; the inner loop iterates over months.
     *
     * dataset.addValue(val, grp, MONTHS[m-1]):
     *  - val         : the metric value for this group in this month
     *  - grp         : the series name (shown in the legend)
     *  - MONTHS[m-1] : the category label (X axis: "Jan", "Feb", etc.)
     *
     * data.get(m).getOrDefault(grp, 0.0):
     *  If a group had no orders in a particular month, it won't have an entry
     *  in that month's inner map. getOrDefault returns 0.0 in that case,
     *  so the chart shows 0 rather than a gap.
     *
     * BAR CHART: legend=true (third parameter) shows which color = which group.
     * LINE CHART: setSeriesShapesVisible enables dots at each data point
     *             for ALL series (looped over groupNames.size()).
     *
     * SMART REPLACEMENT: only removes and replaces the CENTER component,
     * leaving the NORTH toggle panel intact — same pattern as all other panels.
     *
     * @param data         The nested data map (month → group → value)
     * @param groupNames   The ordered list of group names (one series each)
     * @param groupByLabel The display label for the chart title
     * @param valueLabel   The metric name for the Y axis and chart title
     */
    private void updateChart(Map<Integer, Map<String, Double>> data,
                             List<String> groupNames,
                             String groupByLabel, String valueLabel) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (String grp : groupNames) {
            for (int m = 1; m <= 12; m++) {
                double val = data.get(m).getOrDefault(grp, 0.0);
                dataset.addValue(val, grp, MONTHS[m - 1]);
            }
        }

        JFreeChart chart;
        if (showBarChart) {
            chart = ChartFactory.createBarChart(
                    valueLabel + " by " + groupByLabel + " per Month",
                    "Month", valueLabel,
                    dataset, PlotOrientation.VERTICAL, true, true, false);
        } else {
            chart = ChartFactory.createLineChart(
                    valueLabel + " by " + groupByLabel + " per Month",
                    "Month", valueLabel,
                    dataset, PlotOrientation.VERTICAL, true, true, false);
            CategoryPlot plot = chart.getCategoryPlot();
            LineAndShapeRenderer r = (LineAndShapeRenderer) plot.getRenderer();
            // Enable dots at data points for every series
            for (int i = 0; i < groupNames.size(); i++) r.setSeriesShapesVisible(i, true);
        }

        chart.getCategoryPlot().setBackgroundPaint(Color.WHITE);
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
     * METHOD (Private): updateChartToggle(...)
     *
     * Adds (or refreshes) the Bar/Line toggle buttons above the chart.
     * Same pattern as MainAnalysis and SupplierPerformance:
     *  - Removes old NORTH component first to prevent stacking duplicates
     *  - Active chart type button shown in PRIMARY, inactive in GRAY
     *  - Each button updates showBarChart flag and redraws the chart
     *
     * @param data         Passed through to updateChart()
     * @param groupNames   Passed through to updateChart()
     * @param groupByLabel Passed through to updateChart()
     * @param valueLabel   Passed through to updateChart()
     */
    private void updateChartToggle(Map<Integer, Map<String, Double>> data,
                                   List<String> groupNames,
                                   String groupByLabel, String valueLabel) {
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
            updateChart(data, groupNames, groupByLabel, valueLabel);
            styleButton(barBtn,  PRIMARY);
            styleButton(lineBtn, Color.GRAY);
        });
        lineBtn.addActionListener(e -> {
            showBarChart = false;
            updateChart(data, groupNames, groupByLabel, valueLabel);
            styleButton(barBtn,  Color.GRAY);
            styleButton(lineBtn, PRIMARY);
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
     * METHOD (Private): updateTable(Map<Integer, Map<String, Double>> data,
     *                   List<String> groupNames, String valueLabel)
     *
     * Builds a sortable table with one row per month, pre-sorted by
     * total descending, with dynamic columns based on the number of groups.
     *
     * DYNAMIC COLUMN STRUCTURE:
     * The table has a variable number of columns depending on how many
     * groups are in the result:
     *   Col 0           : Rank
     *   Col 1           : Month
     *   Col 2..N+1      : one column per group (N = numGroups)
     *   Col N+2         : Total
     *   Col N+3         : % of Total
     *
     * Example with 3 groups: Rank | Month | Europe | LATAM | US | Total | % of Total
     *
     * COLUMN TYPES (getColumnClass override):
     *  - Col 0 (Rank)           : Integer — sorts numerically
     *  - Col 1 (Month)          : String — sorts alphabetically
     *  - Col N+3 (% of Total)   : String — formatted as "23.4%"
     *  - All group + Total cols : Double — sorts numerically
     *
     * PRE-CALCULATION (monthValues 2D array):
     *  double[12][numGroups + 1] — stores all values before building rows.
     *  Index [m][g]          = value for month m, group g
     *  Index [m][numGroups]  = total across all groups for month m
     *  This avoids recalculating totals multiple times during row building.
     *
     * PRE-SORT (Arrays.sort with Comparator):
     *  sortedMonths is an Integer[] of indices 0–11 (representing Jan–Dec).
     *  Arrays.sort with a custom comparator reorders these indices so that
     *  the month with the highest total comes first:
     *   (a, b) -> Double.compare(monthValues[b][numGroups], monthValues[a][numGroups])
     *  Comparing [b] vs [a] (reversed) gives descending order.
     *  The table rows are then added using the sorted index order.
     *
     * CUSTOM CELL RENDERER (DefaultTableCellRenderer):
     *  An anonymous subclass overrides getTableCellRendererComponent() to
     *  format Double values before they are displayed:
     *   - Sales metric     : "$1234.56" format
     *   - Other metrics    : "1234" format (no decimals)
     *  setHorizontalAlignment(RIGHT) right-aligns all numeric cells.
     *  Applied to all group columns + Total column (columns 2 through N+2).
     *
     *  "value instanceof Double d" is a PATTERN MATCHING instanceof —
     *  checks if value is a Double AND assigns it to variable d in one step.
     *
     * DYNAMIC COLUMN WIDTHS:
     *  Group column widths are calculated as:
     *   Math.max(80, groupNames.get(g).length() * 8)
     *  Minimum 80px, or wider if the group name is long (8px per character).
     *
     * AUTO_RESIZE_OFF:
     *  Disables automatic column width adjustment so columns keep their
     *  preferred widths and horizontal scrolling becomes available when
     *  all columns don't fit in the visible area.
     *
     * @param data        The nested data map (month → group → value)
     * @param groupNames  The ordered list of group names
     * @param valueLabel  The selected metric — determines number formatting
     */
    private void updateTable(Map<Integer, Map<String, Double>> data,
                             List<String> groupNames, String valueLabel) {
        int numGroups = groupNames.size();

        // Build dynamic column array: Rank, Month, [one per group], Total, % of Total
        Object[] columns = new Object[4 + numGroups];
        columns[0] = "Rank";
        columns[1] = "Month";
        for (int g = 0; g < numGroups; g++) columns[2 + g] = groupNames.get(g);
        columns[2 + numGroups] = "Total";
        columns[3 + numGroups] = "% of Total";

        // Pre-calculate all values into a 2D array for easy sorting and row building
        double[][] monthValues = new double[12][numGroups + 1];
        double grandTotal = 0;

        for (int m = 0; m < 12; m++) {
            Map<String, Double> monthData = data.get(m + 1); // m+1 because months are 1-based
            double monthTotal = 0;
            for (int g = 0; g < numGroups; g++) {
                double val = monthData.getOrDefault(groupNames.get(g), 0.0);
                monthValues[m][g] = val;
                monthTotal += val;
            }
            monthValues[m][numGroups] = monthTotal; // store row total at last index
            grandTotal += monthTotal;
        }

        // Sort month indices 0-11 by their total descending
        Integer[] sortedMonths = new Integer[12];
        for (int i = 0; i < 12; i++) sortedMonths[i] = i;
        Arrays.sort(sortedMonths, (a, b) ->
                Double.compare(monthValues[b][numGroups], monthValues[a][numGroups]));

        final double gt = grandTotal; // must be effectively final to use inside anonymous class
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                if (c == 0) return Integer.class;
                if (c == 1 || c == 3 + numGroups) return String.class;
                return Double.class;
            }
        };

        // Add rows in sorted month order
        for (int rank = 0; rank < 12; rank++) {
            int m = sortedMonths[rank];
            Object[] row = new Object[4 + numGroups];
            row[0] = rank + 1;           // Rank (1-based)
            row[1] = MONTHS[m];          // Month name ("Jan", "Feb", etc.)
            for (int g = 0; g < numGroups; g++) row[2 + g] = monthValues[m][g];
            row[2 + numGroups] = monthValues[m][numGroups]; // Total
            double pct = gt > 0 ? (monthValues[m][numGroups] * 100.0 / gt) : 0;
            row[3 + numGroups] = String.format("%.1f%%", pct);
            tableModel.addRow(row);
        }

        JTable table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.getTableHeader().setBackground(PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF); // allow horizontal scroll
        table.setRowSorter(new TableRowSorter<>(tableModel));

        // Custom renderer for all numeric columns
        final boolean isSales = "Sales".equals(valueLabel);
        DefaultTableCellRenderer numRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                                                           boolean sel, boolean focus, int row, int col) {
                if (value instanceof Double d) {
                    // Format as currency for Sales, as integer for quantities
                    value = isSales ? String.format("$%.2f", d) : String.format("%.0f", d);
                }
                setHorizontalAlignment(SwingConstants.RIGHT);
                return super.getTableCellRendererComponent(t, value, sel, focus, row, col);
            }
        };

        // Apply renderer to all group columns + Total column
        for (int g = 0; g <= numGroups; g++) {
            table.getColumnModel().getColumn(2 + g).setCellRenderer(numRenderer);
        }

        // Set column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(50);   // Rank
        table.getColumnModel().getColumn(1).setPreferredWidth(60);   // Month
        for (int g = 0; g < numGroups; g++) {
            int w = Math.max(80, groupNames.get(g).length() * 8);    // dynamic group width
            table.getColumnModel().getColumn(2 + g).setPreferredWidth(w);
        }
        table.getColumnModel().getColumn(2 + numGroups).setPreferredWidth(90); // Total
        table.getColumnModel().getColumn(3 + numGroups).setPreferredWidth(90); // % of Total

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
     * Resets chart container and table to "No results to display." placeholders.
     * Uses chartContainer.removeAll() because when there are no results
     * there are no toggle buttons — the entire chart area is cleared.
     *
     * Called by: applyFilters() when the query returns no groups.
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
     * METHOD (Private Helper): styleButton(JButton btn, Color color)
     *
     * Applies consistent styling to the Apply, Bar, and Line buttons.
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
