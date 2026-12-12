package aoc2026;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;

public class Day05 {

    public static void main(String[] args) {        
        String filePath = "input.txt";

        var buttons = new ArrayList<String>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                for (String token : line.split("[\\]\\[ ]+")) {
                    if (!token.isEmpty()) {      // skip empty piece before first '['
                        buttons.add(token);
                    }
                }
            }
            br.close();            
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        //Table: next[display][b] = new display after pressing button
        int[][] next = new int[10000][buttons.size()];

        for (int display = 0; display <= 9999; display++) {
            for (int b = 0; b < buttons.size(); b++) {
                String button = buttons.get(b);
                int result;

                if (button.matches("[0-9]")) {                // type digit
                    int value = button.charAt(0) - '0';
                    result = (display == 0) ? value : 10 * display + value;
                } else if (button.matches("\\*[0-9]")) {      // multiply
                    result = display * (button.charAt(1) - '0');
                } else if (button.matches("/[0-9]")) {        // divide
                    result = display / (button.charAt(1) - '0');
                } else if (button.matches("[0-9]->[0-9]")) {  // replace digit with another
                    String digits = String.valueOf(display)
                            .replace(button.charAt(0), button.charAt(3));
                    result = Integer.parseInt(digits);
                } else if (button.equals("oct")) {            // show octal
                    result = Integer.parseInt(Integer.toOctalString(display));
                } else if (button.equals("bksp")) {           // delete last digit
                    result = display / 10;
                } else {
                    throw new IllegalArgumentException("Unknown button: " + button);
                }

                next[display][b] = result;
            }
        }
        

        //Part 1
        var values = new HashSet<Integer>();
        for (int b1 = 0; b1 < buttons.size(); b1++) {
            for (int b2 = 0; b2 < buttons.size(); b2++) {
                for (int b3 = 0; b3 < buttons.size(); b3++) {
                    int display = next[0][b1];
                    display = next[display][b2];
                    display = next[display][b3];
                    values.add(display);
                }
            }
        }
        long sumThreeButtonPresses = 0;
        for (int v : values) {
            sumThreeButtonPresses += v;
        }
        
        System.out.println("Sum of three button presses:" + sumThreeButtonPresses);

        //Part 2
        boolean[] seen = new boolean[10000];     
        var queue = new ArrayDeque<Integer>();
        seen[0] = true;
        queue.add(0);

        long sumAny = 0;
        while (!queue.isEmpty()) {
            int display = queue.poll();
            sumAny += display;

            for (int b = 0; b < buttons.size(); b++) {
                int result = next[display][b];
                if (result > 9999) {
                    result = display;            // button has no effect
                }
                if (!seen[result]) {
                    seen[result] = true;
                    queue.add(result);
                }
            }
        }


        System.out.println("Sum any number of button presses:"+ sumAny);
    

    
    }

}
