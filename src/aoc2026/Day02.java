package aoc2026;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.io.BufferedReader;
import java.io.FileReader;


public class Day02 {

    public static void main(String[] args) {
        
        String filePath = "input.txt";
        
        String colors = "roygbv";   // r=0, o=1, y=2, g=3, b=4, v=5

        List<Integer> program = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                for (char c : line.toCharArray()) {
                    int color = colors.indexOf(c);
                    if (color >= 0) {
                        program.add(color);
                    }
                }
            }
            
            br.close();
            
            //Part 1 Traveled Distance
            long row = 0;
            int column = 0;
            for (int color : program) {
                if (color <= column) {     // not further right -> next row
                    row++;
                }
                column = color;
            }
            long distance = 6 * row + column;
            
            System.out.println("Traveled Distance: " + distance);
    
            //Part 2
            long[] counts = new long[6];
            for (int color : program) {
                counts[color]++;
            }
    
            row = 0;
            column = 0;
            for (int color : new int[] {0, 5, 4, 3, 2, 1}) {
                long count = counts[color];
                if (count > 0) {
                    if (color <= column) { // not further right -> next row
                        row++;
                    }
                    column = color;
                    row += count - 1;      // repeat of color = add one row
                }
            }
            long distanceRearanged = 6 * row + column;
    
            System.out.println("Distance Rearanged: " + distanceRearanged);
            
        } catch (IOException e) {
            System.out.println("File not found.");
        }
        
        
        }    

    
}
