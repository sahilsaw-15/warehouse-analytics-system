// -------------------------------------------------------------------------
// IMPORT
// -------------------------------------------------------------------------

/**
 * IMPORTS: Project classes
 *
 * CSVLoader            : reads the CSV file and returns a list of WarehouseVariables
 * WarehouseVariables   : the data model — one object per CSV row
 * DatabaseConnection   : the Singleton that manages the MySQL connection
 * WarehouseRepository  : checks if data exists and inserts records into MySQL
 * LoginFrame           : the login window shown when the application starts
 */

import com.groupSDP.data.CSVLoader;
import com.groupSDP.db.DatabaseConnection;
import com.groupSDP.db.WarehouseRepository;
import com.groupSDP.variables.WarehouseVariables;
import com.groupSDP.ui.LoginFrame;

/**
 * IMPORT: SwingUtilities
 *
 * A built-in Java utility class for working with Swing UI. Used to launch the login window.
 */
import javax.swing.SwingUtilities;

/**
 * IMPORT: List
 *
 * Used as the type of the records variable that holds all WarehouseVariables objects returned by CSVLoader.load().
 */
import java.util.List;

// -------------------------------------------------------------------------
// CLASS
// -------------------------------------------------------------------------

/**
 * CLASS: Main
 *
 * The entry point of the entire application. This is the first class Java runs when the program starts.
 * It has one job: set everything up in the correct order before handing control to the UI.
 *
 * Startup sequence:
 *  1. Connect to MySQL (via WarehouseRepository constructor)
 *  2. Check if warehouse data already exists in the database
 *  3. If not → load the CSV file and insert all records into MySQL
 *     If yes → skip the CSV load entirely
 *  4. Ensure the database connection is alive
 *  5. Launch the login window on the Event Dispatch Thread
 */
public class Main {

    // -------------------------------------------------------------------------
    // METHODS
    // -------------------------------------------------------------------------

    /**
     * METHOD: main(String[] args)
     *
     * - "void"    : returns nothing
     */
    public static void main(String[] args) {

        // MySQL connection is first established
        WarehouseRepository repo = new WarehouseRepository();

        // Only insert CSV data if the table is empty
        if (!repo.hasData()) {
            System.out.println("Loading CSV into MySQL...");
            List<WarehouseVariables> records = CSVLoader.load(
                    "C:\\Users\\Sahil\\Desktop\\SDA\\DataCoSupplyChainDataset.csv"

            );
            repo.insertAll(records);
        } else {
            System.out.println("✅ Data already in MySQL, skipping CSV load.");
        }

        // Confirm connection to DB
        DatabaseConnection.getInstance(); // should print "✅ Connected to MySQL successfully."

        // Launch UI
        /**
         * SwingUtilities.invokeLater() schedules the UI creation to run on the Event Dispatch Thread (EDT),
         * a dedicated thread that Swing uses for all UI operations.
         *
         * invokeLater() schedules the task and immediately returns.
         * The EDT is idle when the app starts, so "later" is almost immediately.
         * main() finishes right after this line, yet the application stays running — the EDT takes over and
         * keeps everything alive through the open window.
         *
         * "() -> new LoginFrame().setVisible(true)" is a LAMBDA EXPRESSION.
         * It is a compact way of writing a nameless method that:
         *  1. Creates a new LoginFrame object
         *  2. Calls setVisible(true) to make the window appear on screen
         */
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));

    }

}
