package aoc2026;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class Day03 {

    public static void main(String[] args) {
        
        String filePath = "input.txt";
        
        //Part1
        int squares = totalNumberOfSquares(filePath);
        System.out.println("Total Number of Squares:" + squares);
        
        //Part2
        int squaresTited = totalNumbersOfSquaresTiltedIncluded(filePath);
        System.out.println("Total Number of Squares including tilted:" + squaresTited);
        
    }
    
    
    public static int totalNumberOfSquares(String filePath) {
        int totalSquares = 0;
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



        for (int row = 0; row < lines.size(); row++) {
            String current = lines.get(row);

            for (int col = 0; col < current.length(); col++) {
                if (current.charAt(col) != '#') {
                    continue;
                }

                // try every square size, with '#' in the top-left corner
                for (int size = 1; row + size < lines.size(); size++) {
                    String lower = lines.get(row + size);
                    int otherCol = col + size;

                    // stop if the square goes past the end of either line
                    if (otherCol >= current.length() || otherCol >= lower.length()) {
                        break;
                    }

                    if (current.charAt(otherCol) == '#'          // top-right
                            && lower.charAt(col) == '#'          // bottom-left
                            && lower.charAt(otherCol) == '#') {  // bottom-right
                        totalSquares++;
                    }
                }
            }
        }
        
        return totalSquares;        
    
    }

    
    public static int totalNumbersOfSquaresTiltedIncluded(String filePath) {
        int totalSquares = 0;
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

        for (int row = 0; row < lines.size(); row++) {
            String start = lines.get(row);

            for (int col = 0; col < start.length(); col++) {
                if (start.charAt(col) != '#') {
                    continue;
                }

                // i, j = side of the square (j = 0 not tilted)
                for (int i = 1; row + i < lines.size(); i++) {   // lowest corner must be in the grid
                    for (int j = 0; j <= row; j++) {             // highest corner must be in the grid
                        String lineA = lines.get(row + i);       // corner (row+i,   col+j)
                        String lineB = lines.get(row + i - j);   // corner (row+i-j, col+i+j)
                        String lineC = lines.get(row - j);       // corner (row-j,   col+i)

                        int colA = col + j;
                        int colB = col + i + j;
                        int colC = col + i;

                        if (colA < lineA.length() && lineA.charAt(colA) == '#'
                                && colB < lineB.length() && lineB.charAt(colB) == '#'
                                && colC < lineC.length() && lineC.charAt(colC) == '#') {
                            totalSquares++;
                        }
                    }
                }
            }
        }
        
        return totalSquares;
    }
    
}
