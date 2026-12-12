package aoc2026;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class Day04 {

    public static void main(String[] args) {
        String filePath = "input.txt";
        var lines = new ArrayList<String>();
        
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
            
            br.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        long totalInstructions = 0;
        long fewestReprints = 0;
               
        for (int k = 0; k <= lines.size(); k++) {
            String barcode = (k < lines.size()) ? lines.get(k) : String.join("", lines);

            // pad '?' so the last section doesn't runs past the end
            String padded = barcode + "?".repeat(Math.max(0, barcode.length() - 2));

            // find the shortest length that fits the whole barcode-string
            int best = 0;
            for (int len = 1; len <= barcode.length() && best == 0; len++) {
                char[] instructions = padded.substring(0, len).toCharArray();
                boolean fits = true;

                // compare every section of length len with the instructions
                for (int i = len; i < barcode.length() && fits; i += len) {
                    for (int p = 0; p < len; p++) {
                        char s = padded.charAt(i + p);

                        if (s == '?' || s == instructions[p]) {
                            continue;                  // matches  -> keep as is
                        }
                        if (instructions[p] == '?') {
                            instructions[p] = s;       // unknown  -> fill it in
                        } else {
                            fits = false;              // conflict -> len doesn't work
                            break;
                        }
                    }
                }

                if (fits) {
                    best = len;
                }
            }

            if (k < lines.size()) {
                totalInstructions += best;            //Part1: each line on its own
            } else {
                fewestReprints = best;                       //Part2: last round with all lines joined
            }
        }

        System.out.println("Total number of required instructions: " + totalInstructions);
        System.out.println("Fewest Number to reprint: " + fewestReprints);
    }

   
}

