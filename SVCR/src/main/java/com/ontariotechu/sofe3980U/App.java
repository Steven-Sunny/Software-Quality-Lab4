package com.ontariotechu.sofe3980U;


import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import com.opencsv.*;

/**
 * Evaluate Single Variable Continuous Regression
 *
 */
public class App {
	public static void main(String[] args) {
		String[] files = {"model_1.csv", "model_2.csv", "model_3.csv"};
		List<ModelMetrics> results = new ArrayList<>();

		for (String fileName : files) {
			ModelMetrics metrics = calculateMetrics(fileName);
			if (metrics != null) {
				results.add(metrics);
				// Print individual model results in requested format
				System.out.println("for " + fileName);
				System.out.printf("        MSE =%s%n", metrics.mse);
				System.out.printf("        MAE =%s%n", metrics.mae);
				System.out.printf("        MARE =%s%n", metrics.mare);
			}
		}

		if (!results.isEmpty()) {
			printBestModels(results);
		}
	}

	private static void printBestModels(List<ModelMetrics> results) {
		ModelMetrics bestMSE = results.get(0);
		ModelMetrics bestMAE = results.get(0);
		ModelMetrics bestMARE = results.get(0);

		for (ModelMetrics m : results) {
			if (m.mse < bestMSE.mse) bestMSE = m;
			if (m.mae < bestMAE.mae) bestMAE = m;
			if (m.mare < bestMARE.mare) bestMARE = m;
		}

		System.out.println("According to MSE, The best model is " + bestMSE.name);
		System.out.println("According to MAE, The best model is " + bestMAE.name);
		System.out.println("According to MARE, The best model is " + bestMARE.name);
	}

	public static ModelMetrics calculateMetrics(String filePath) {
		try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
			List<String[]> lines = reader.readAll();
			double sumSE = 0, sumAE = 0, sumARE = 0;
			int count = 0;

			// Start at i=1 to skip header "Actual, Predicted"
			for (int i = 1; i < lines.size(); i++) {
				double actual = Double.parseDouble(lines.get(i)[0]);
				double predicted = Double.parseDouble(lines.get(i)[1]);
				double error = actual - predicted;

				sumSE += Math.pow(error, 2);
				sumAE += Math.abs(error);
				if (actual != 0) sumARE += Math.abs(error / actual);
				count++;
			}
			return new ModelMetrics(filePath, sumSE / count, sumAE / count, sumARE / count);
		} catch (Exception e) {
			return null; // File missing or format error
		}
	}
}

class ModelMetrics {
	String name;
	double mse, mae, mare;
	ModelMetrics(String n, double se, double ae, double re) {
		this.name = n; this.mse = se; this.mae = ae; this.mare = re;
	}
}
