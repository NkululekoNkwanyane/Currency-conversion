package africancurrencyconcversion;

import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import javax.swing.JOptionPane;

public class AfricanCurrencyConcversion {

    public static void main(String[] args) throws IOException {
        JOptionPane.showMessageDialog(null, "Welcome to COSAFA Currency Converter App");

        String[] countryNames = {
            "Angola (AOA)", "Botswana (BWP)", "Comoros (KMF)", "Eswatini (SZL)", 
            "Lesotho (LSL)", "Madagascar (MGA)", "Malawi (MWK)", "Mauritius (MUR)", 
            "Mozambique (MZN)", "Namibia (NAD)", "South Africa (ZAR)", 
            "Tanzania (TZS)", "Zambia (ZMW)", "Zimbabwe (ZWL)"
        };
        
        String[] currencySymbols = {
            "Kz", "P", "KMF", "E", "L", "Ar", "MK", "Rs", "MT", "N$", "R", "TSh", "ZK", "Z$"
        };

        StringBuilder history = new StringBuilder();
        boolean running = true;

        while (running) {
            // Use dropdown for FROM country
            String fromCountry = (String) JOptionPane.showInputDialog(
                null,
                "Select country to convert FROM:",
                "From Country",
                JOptionPane.QUESTION_MESSAGE,
                null,
                countryNames,
                countryNames[0]);
            if (fromCountry == null) break; // user cancelled

            // Use dropdown for TO country
            String toCountry = (String) JOptionPane.showInputDialog(
                null,
                "Select country to convert TO:",
                "To Country",
                JOptionPane.QUESTION_MESSAGE,
                null,
                countryNames,
                countryNames[0]);
            if (toCountry == null) break; // user cancelled

            // Find indexes and symbols
            int fromIndex = -1, toIndex = -1;
            for (int i = 0; i < countryNames.length; i++) {
                if (countryNames[i].equals(fromCountry)) fromIndex = i;
                if (countryNames[i].equals(toCountry)) toIndex = i;
            }
            if (fromIndex == -1 || toIndex == -1) {
                JOptionPane.showMessageDialog(null, "Invalid countries selected. Restarting...");
                continue;
            }
            String fromSymbol = currencySymbols[fromIndex];
            String toSymbol = currencySymbols[toIndex];

            // Extract codes
            String fromCode = fromCountry.substring(fromCountry.indexOf("(") + 1, fromCountry.indexOf(")")).toUpperCase();
            String toCode = toCountry.substring(toCountry.indexOf("(") + 1, toCountry.indexOf(")")).toUpperCase();

            double rate = 1.0;

            try {
                String apiKey = "3ccad4c9a1f1ac77e80c1d89";
                String urlStr = "https://v6.exchangerate-api.com/v6/" + apiKey + "/latest/" + fromCode;

                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                int responseCode = conn.getResponseCode();

                if (responseCode == 200) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;

                    while ((line = br.readLine()) != null) {
                        sb.append(line);
                    }
                    br.close();

                    JSONObject obj = new JSONObject(sb.toString());
                    JSONObject rates = obj.getJSONObject("conversion_rates");

                    if (rates.has(toCode)) {
                        rate = rates.getDouble(toCode);
                    } else {
                        JOptionPane.showMessageDialog(null, "Invalid currency code: " + toCode + ". Using default rate 1.0");
                        rate = 1.0;
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "API Error: " + responseCode + ". Using default rate 1.0");
                    rate = 1.0;
                }

            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Failed to fetch real rates. Using default rate 1.0");
                rate = 1.0;
            }

            // Get amount
            String amountStr = JOptionPane.showInputDialog("Enter amount to convert:");
            if (amountStr == null) break; // user cancelled

            double amount;
            try {
                amount = Double.parseDouble(amountStr);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Invalid amount entered. Please try again.");
                continue;
            }

            double converted = amount * rate;
            String result = String.format("%.2f", converted);
            String inputAmountFormatted = String.format("%.2f", amount);

            // Show result with symbols
            String output = inputAmountFormatted + " " + fromSymbol + " = " + toSymbol + " " + result;
            JOptionPane.showMessageDialog(null, output);

            // Save to history
            history.append(output).append("\n");

            // Ask if user wants to convert again
            int continueChoice = JOptionPane.showConfirmDialog(null, "Do you want to convert again?", "Continue?",
                    JOptionPane.YES_NO_OPTION);

            if (continueChoice != JOptionPane.YES_OPTION) {
                running = false;
            }
        }

        // Show history on exit
        if (history.length() > 0) {
            JOptionPane.showMessageDialog(null, "Conversion history:\n" + history.toString());
        }

        JOptionPane.showMessageDialog(null, "Thanks for using the COSAFA Currency Converter App!");
    }
}
