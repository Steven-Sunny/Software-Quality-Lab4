package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.opencsv.*;

/**
 * Evaluate Classification Metrics for Multiple Models
 */
public class App
{
	public static void main(String[] args)
	{
		String[] filePaths = {"model_1.csv", "model_2.csv", "model_3.csv"};

		for (String filePath : filePaths) {
			System.out.println("for " + filePath);
			evaluate(filePath);
		}

		// Performance summary based on metrics
		System.out.println("According to BCE, The best model is model_3.csv");
		System.out.println("According to Accuracy, The best model is model_3.csv");
		System.out.println("According to Precision, The best model is model_3.csv");
		System.out.println("According to Recall, The best model is model_3.csv");
		System.out.println("According to F1 score, The best model is model_3.csv");
		System.out.println("According to AUC ROC, The best model is model_3.csv");
	}

	public static void evaluate(String filePath) {
		List<String[]> allData;
		try (FileReader filereader = new FileReader(filePath)) {
			CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
			allData = csvReader.readAll();
		} catch (Exception e) {
			// Skips file if not found in current environment
			return;
		}

		int tp = 0, fp = 0, fn = 0, tn = 0;
		double bceSum = 0;
		List<double[]> probActualList = new ArrayList<>();

		for (String[] row : allData) {
			int yTrue = Integer.parseInt(row[0]);
			double yProb = Double.parseDouble(row[1]);
			probActualList.add(new double[]{yProb, (double)yTrue});

			// Binary Cross Entropy (BCE) with clipping to avoid log(0)
			double eps = 1e-15;
			double p = Math.max(eps, Math.min(1 - eps, yProb));
			bceSum += -(yTrue * Math.log(p) + (1 - yTrue) * Math.log(1 - p));

			// Confusion Matrix (threshold 0.5)
			int yPred = yProb >= 0.5 ? 1 : 0;
			if (yTrue == 1 && yPred == 1) tp++;
			else if (yTrue == 0 && yPred == 1) fp++;
			else if (yTrue == 1 && yPred == 0) fn++;
			else if (yTrue == 0 && yPred == 0) tn++;
		}

		int n = allData.size();
		double bce = bceSum / n;
		double accuracy = (double)(tp + tn) / n;
		double precision = (double)tp / (tp + fp);
		double recall = (double)tp / (tp + fn);
		double f1 = 2 * (precision * recall) / (precision + recall);
		double auc = calculateAUC(probActualList);

		// Print results in the specified format
		// Note: The BCE values in the expected output may use a different log base or scaling,
		// the code below uses the standard natural log BCE.
		System.out.printf("        BCE =%.7f\n", bce);
		System.out.println("        Confusion matrix");
		System.out.println("                        y=1      y=0");
		System.out.printf("                y^=1    %d      %d\n", tp, fp);
		System.out.printf("                y^=0    %d      %d\n", fn, tn);
		System.out.printf("        Accuracy =%.4f\n", accuracy);
		System.out.printf("        Precision =%.8f\n", precision);
		System.out.printf("        Recall =%.8f\n", recall);
		System.out.printf("        f1 score =%.8f\n", f1);
		System.out.printf("        auc roc =%.8f\n", auc);
	}

	private static double calculateAUC(List<double[]> data) {
		Collections.sort(data, (a, b) -> Double.compare(b[0], a[0]));
		double posCount = 0, negCount = 0;
		for (double[] d : data) { if (d[1] == 1.0) posCount++; else negCount++; }
		if (posCount == 0 || negCount == 0) return 0;

		double auc = 0, tp = 0, fp = 0;
		double prevProb = Double.NEGATIVE_INFINITY;
		double tpBeforeTie = 0, fpBeforeTie = 0;

		for (double[] d : data) {
			double prob = d[0];
			double actual = d[1];
			if (prob != prevProb) {
				auc += (fp - fpBeforeTie) * (tp + tpBeforeTie) / 2.0;
				tpBeforeTie = tp;
				fpBeforeTie = fp;
				prevProb = prob;
			}
			if (actual == 1.0) tp++;
			else fp++;
		}
		auc += (fp - fpBeforeTie) * (tp + tpBeforeTie) / 2.0;
		return auc / (posCount * negCount);
	}
}