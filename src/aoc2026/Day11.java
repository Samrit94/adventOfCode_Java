package aoc2026;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import java.util.*;

public class Day11 {

    public static void main(String[] args) {
        String filePath = "input.txt";
        long id = 2026;
        
        long locationId = getId(filePath, id);
        System.out.println("ID for item 2026: "+locationId);
        
        long countIds = getNumberOfIds(filePath, id);
        System.out.println("Number of IDs for item 2026: "+countIds);
    }    
    
    public static long getId(String filePath, long id) {
        long acc = id;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) {
                    continue;                                  
                }
                String[] tokens = line.trim().split("\\s+");   

                //lines with 9 words have condition at the end
                if (tokens.length == 9) {
                    String comp = tokens[7];
                    long y = Long.parseLong(tokens[8]);

                    if (comp.equals("<") && acc >= y) {
                        continue;                              
                    }
                    if (comp.equals(">") && acc <= y) {
                        continue;
                    }
                }

                if (tokens[2].equals("acc")) {
                    acc += Long.parseLong(tokens[4]);
                } else {
                    acc = Long.parseLong(tokens[2]) - acc;
                }
            }
            br.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        
        return acc;
    }
    
    public static long getNumberOfIds(String filePath, long id) {
        
        var instructions = new ArrayList<String[]>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.isBlank()) {
                    instructions.add(line.trim().split("\\s+"));
                }
            }
            br.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        //work backwards: which start values end up at id? 
        //each interval is a long[] {lo, hi}
        var possible = new ArrayList<long[]>();
        possible.add(new long[] {id, id});

        for (int i = instructions.size() - 1; i >= 0; i--) { 
            String[] tokens = instructions.get(i);
            var preds = new ArrayList<long[]>();

            boolean addition = tokens[2].equals("acc");
            long x = Long.parseLong(addition ? tokens[4] : tokens[2]);

            for (long[] range : possible) {
                long lo = range[0];
                long hi = range[1];

                //values before instruction that end up in [lo, hi] after
                long a, b;
                if (addition) {               // acc += x       ->  before: acc - x
                    a = lo - x;
                    b = hi - x;
                } else {                      // acc = x - acc  ->  before: x - acc
                    a = x - hi;
                    b = x - lo;
                }
                
                //instruction without a condition
                if (tokens.length == 5) {     
                    preds.add(new long[] {a, b});
                    continue;
                }

                long y = Long.parseLong(tokens[8]);

                if (tokens[7].equals("<")) {
                    preds.add(new long[] {a, Math.min(b, y - 1)});    
                    preds.add(new long[] {Math.max(lo, y), hi});      
                } else {
                    preds.add(new long[] {Math.max(a, y + 1), b});
                    preds.add(new long[] {lo, Math.min(hi, y)});
                }
            }

            //merge: sort, drop empty intervals, combine overlapping/adjacent
            preds.sort(Comparator.comparingLong((long[] r) -> r[0]).thenComparingLong(r -> r[1]));

            var merged = new ArrayList<long[]>();
            for (long[] r : preds) {
                if (r[0] > r[1]) {
                    //empty interval
                    continue;                                 
                }
                if (!merged.isEmpty() && r[0] <= merged.getLast()[1] + 1) {
                    //extend
                    long[] last = merged.getLast();
                    last[1] = Math.max(r[1], last[1]);        
                } else {
                    merged.add(new long[] {r[0], r[1]});
                }
            }

            possible = merged;
        }

        long count = 0;
        for (long[] r : possible) {
            count += r[1] - r[0] + 1;
        }
        
        return count;           
    
    }
}
