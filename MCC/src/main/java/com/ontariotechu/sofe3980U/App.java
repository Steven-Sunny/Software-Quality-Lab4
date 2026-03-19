package com.ontariotechu.sofe3980U;


import java.io.FileReader; 
import java.util.List;
import com.opencsv.*;

/**
 * Evaluate Single Variable Continuous Regression
 *
 */
public class App
{
	public static void main( String[] args )
	{
		String filePath = "model.csv";
		FileReader filereader;
		List<String[]> allData;

		try {
			filereader = new FileReader(filePath);
			// Skip the header line
			CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
			allData = csvReader.readAll();
		} catch (Exception e) {
			System.out.println("Error reading the CSV file");
			return;
		}

		double totalCE = 0.0;
		int[][] confusionMatrix = new int[5][5]; // 5x5 matrix for 5 classes
		int n = allData.size();

		for (String[] row : allData) {
			// The first column is the true label (values 1 to 5)
			int yTrue = Integer.parseInt(row[0]);

			double[] probabilities = new double[5];
			int yPred = 0;
			double maxProb = -1.0;

			// Columns 1 to 5 contain probabilities for predicted_1 to predicted_5
			for (int i = 0; i < 5; i++) {
				probabilities[i] = Double.parseDouble(row[i + 1]);

				// Determine the predicted class (highest probability)
				if (probabilities[i] > maxProb) {
					maxProb = probabilities[i];
					yPred = i + 1;
				}
			}

			// Calculate Cross-Entropy: -ln(P_true)
			// We subtract 1 from yTrue because the array is 0-indexed
			totalCE += -Math.log(probabilities[yTrue - 1]);

			// Update Confusion Matrix
			// Rows represent predicted values (y^), columns represent true values (y)
			confusionMatrix[yPred - 1][yTrue - 1]++;
		}

		// Average Cross-Entropy across all data points
		double avgCE = totalCE / n;

		// Output results formatted to match expectations
		System.out.printf("CE =%.7f\n", avgCE);
		System.out.println("Confusion matrix");
		System.out.println("                y=1      y=2     y=3     y=4     y=5");

		for (int i = 0; i < 5; i++) {
			System.out.print("        y^=" + (i + 1) + "\t");
			for (int j = 0; j < 5; j++) {
				System.out.print(" " + confusionMatrix[i][j] + "\t");
			}
			System.out.println();
		}
	}
}