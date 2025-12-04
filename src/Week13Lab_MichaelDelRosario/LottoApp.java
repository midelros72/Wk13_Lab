package Week13Lab_MichaelDelRosario;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.security.SecureRandom;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class LottoApp extends Application {

    private LottoDatabase lottoDatabase;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {

        lottoDatabase = new LottoDatabase();
        lottoDatabase.init();

        // UI Title
        Label title = new Label("Quick Pick Lotto:");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Labels
        Label minLabel = new Label("Minimum number:");
        Label maxLabel = new Label("Maximum number:");
        Label qtyLabel = new Label("Quantity of balls:");

        // Spinners
        Spinner<Integer> minSpinner = new Spinner<>(1, 99, 1);
        Spinner<Integer> maxSpinner = new Spinner<>(1, 99, 42);
        Spinner<Integer> qtySpinner = new Spinner<>(1, 10, 6);
        minSpinner.setEditable(true);
        maxSpinner.setEditable(true);
        qtySpinner.setEditable(true);

        // Grid layout (matching screenshot)
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(12);
        grid.add(minLabel, 0, 0);
        grid.add(minSpinner, 1, 0);

        grid.add(maxLabel, 0, 1);
        grid.add(maxSpinner, 1, 1);

        grid.add(qtyLabel, 0, 2);
        grid.add(qtySpinner, 1, 2);

        VBox formBox = new VBox(15, title, grid);
        formBox.setPadding(new Insets(20));
        formBox.setStyle("-fx-border-color: #999; -fx-border-width: 1; -fx-background-color: #fafafa;");

        Button generateBtn = new Button("Generate Lotto Numbers");
        HBox buttonBox = new HBox(generateBtn);
        buttonBox.setAlignment(Pos.CENTER);

        Label outputLabel = new Label();
        outputLabel.setStyle("-fx-font-size: 14px; -fx-padding: 10px;");

        generateBtn.setOnAction(e -> {
            int min = minSpinner.getValue();
            int max = maxSpinner.getValue();
            int qty = qtySpinner.getValue();

            List<Integer> numbers = LottoGenerator.generateUniqueNumbers(qty, min, max);
            String result = numbers.stream().map(String::valueOf).collect(Collectors.joining(", "));

            outputLabel.setText("Your lotto numbers are:\n" + result);

            lottoDatabase.insertResult(1, result);
        });

        VBox root = new VBox(20, formBox, buttonBox, outputLabel);
        root.setPadding(new Insets(25));
        root.setAlignment(Pos.TOP_CENTER);

        Scene scene = new Scene(root, 500, 420);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Quick Pick Lotto");
        primaryStage.show();
    }

    // Lotto Number Generator
    static class LottoGenerator {
        private static final SecureRandom rand = new SecureRandom();

        public static List<Integer> generateUniqueNumbers(int qty, int min, int max) {
            if (qty > (max - min + 1)) {
                throw new IllegalArgumentException("Too many numbers for range.");
            }

            Set<Integer> set = new LinkedHashSet<>();
            while (set.size() < qty) {
                set.add(rand.nextInt(max - min + 1) + min);
            }
            return new ArrayList<>(set);
        }
    }

    // Database Layer
    static class LottoDatabase {
        private static final String URL = "jdbc:mysql://localhost:3306/lotto_db";
        private static final String USER = "root";
        private static final String PASS = "admin123"; // <- change this

        LottoDatabase() {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                System.out.println("MySQL JDBC Driver not found.");
                e.printStackTrace();
            }
        }

        // Create table if not exists
        public void init() {
            String sql = """
                CREATE TABLE IF NOT EXISTS lotto_results (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    run_no INT NOT NULL,
                    numbers VARCHAR(255) NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
            """;

            try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
                 Statement stmt = conn.createStatement()) {

                stmt.execute(sql);

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        // Insert lotto results
        public void insertResult(int run, String numbers) {
            String sql = "INSERT INTO lotto_results (run_no, numbers) VALUES (?, ?)";

            try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, run);
                ps.setString(2, numbers);
                ps.executeUpdate();

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

