package application;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.application.Platform;
import java.util.List;
import java.sql.SQLException;
import java.util.Hashtable;

public class Main extends Application 
{
	private Hashtable<Integer, String> runResults = new Hashtable<>();
	
    @Override
    public void start(Stage primaryStage) 
    {
        primaryStage.setTitle("JavaFX Lotto Number Generator");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25, 25, 25, 25));
        
        Label minLabel = new Label("Minimum Number:");
        grid.add(minLabel, 0, 0);
        TextField minField = new TextField();
        grid.add(minField, 1, 0);
        
        Label maxLabel = new Label("Maximum Number:");
        grid.add(maxLabel, 0, 1);
        TextField maxField = new TextField();
        grid.add(maxField, 1, 1);

        Label quantityLabel = new Label("Quantity of Balls:");
        grid.add(quantityLabel, 0, 2);
        TextField quantityField = new TextField();
        grid.add(quantityField, 1, 2);
        
        Button generateButton = new Button("Generate Lotto Numbers");
        grid.add(generateButton, 1, 3);
        
        Label resultLabel = new Label("Latest Result:");
        grid.add(resultLabel, 0, 4);
        TextArea resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setPrefRowCount(2);
        resultArea.setPrefColumnCount(25);
        resultArea.setWrapText(true);
        grid.add(resultArea, 1, 4);

        Label historyLabel = new Label("Run History:");
        grid.add(historyLabel, 0, 5);
        TextArea historyArea = new TextArea();
        historyArea.setEditable(false);
        historyArea.setPrefRowCount(5);
        historyArea.setPrefColumnCount(25);
        historyArea.setWrapText(true);
        grid.add(historyArea, 1, 5);
        
        Label statusTitle = new Label("Status Message:");
        grid.add(statusTitle, 0, 6);
        Label statusLabel = new Label();
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(300);
        grid.add(statusLabel, 1, 6);
        
        generateButton.setOnAction(actionEvent -> 
        {
        	if (runResults.size() >= 5) 
        	{
        	    statusLabel.setText("Maximum of five runs reached.");
        	    return;
        	}
        	
        	String minText = minField.getText().trim();
        	String maxText = maxField.getText().trim();
        	String quantityText = quantityField.getText().trim();
        	
        	//handle empty fields
        	if (minText.isEmpty() || maxText.isEmpty() || quantityText.isEmpty()) 
        	{
        	    statusLabel.setText("Please complete all fields.");
        	    return;
        	}
        	
        	int min;
        	int max;
        	int quantity;
        	
        	//convert string to int
        	try 
        	{
        	    min = Integer.parseInt(minText);
        	    max = Integer.parseInt(maxText);
        	    quantity = Integer.parseInt(quantityText);
        	} 
        	catch (NumberFormatException ex) 
        	{
        	    statusLabel.setText("Please enter whole numbers only.");
        	    return;
        	}
        	
        	//values must be between 0-100
        	if (min < 0 || min > 100 || max < 0 || max > 100) 
        	{
        	    statusLabel.setText("Minimum and maximum must be between 0 and 100.");
        	    return;
        	}
        	
        	if (min > max) 
        	{
        	    statusLabel.setText("Minimum cannot be greater than maximum.");
        	    return;
        	}
        	
        	if (quantity <= 0) 
        	{
        	    statusLabel.setText("Quantity must be greater than zero.");
        	    return;
        	}
        	
        	if (quantity > (max - min + 1)) 
        	{
        	    statusLabel.setText("Quantity exceeds the available numbers.");
        	    return;
        	}
        	
        	generateButton.setDisable(true);
        	statusLabel.setText("Generating and saving numbers...");
        	
        	Runnable task = () -> 
        	{
        	    try 
        	    {
        	        List<Integer> numbers = RandomNos.generateLottoNumbers(quantity, min, max);

        	        String result = numbers.toString().replace("[", "").replace("]", "");

        	        boolean saved = Database.saveResult(min, max, quantity, result);

        	        Platform.runLater(() -> 
        	        {
        	        	generateButton.setDisable(false);
        	        	
        	            if (saved) 
        	            {
        	            	int runNumber = runResults.size() + 1;
        	            	runResults.put(runNumber, result);
        	            	
        	            	historyArea.appendText("Run " + runNumber + ": "
        	            	        + runResults.get(runNumber) + "\n");
        	            	
        	                resultArea.setText(result);
        	                statusLabel.setText("Result saved successfully.");
        	            } 
        	            else 
        	            {
        	                statusLabel.setText("Result could not be saved.");
        	            }

        	        });

        	    } 
        	    catch (SQLException ex) 
        	    {
        	        Platform.runLater(() -> 
        	        {
        	            generateButton.setDisable(false);
        	            statusLabel.setText("Database error: " + ex.getMessage());
        	        });
        	    } 
        	    catch (RuntimeException ex) 
        	    {
        	        Platform.runLater(() -> 
        	        {
        	            generateButton.setDisable(false);
        	            statusLabel.setText("Draw failed: " + ex.getMessage());
        	        });
        	    }
        	};

        	Thread thread = new Thread(task);
        	thread.start();
        });
        
        Scene scene = new Scene(grid, 500, 400);
        
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) 
    {
        launch(args);
    }
}