package aoc2026;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Day01 {
    static boolean[] right = new boolean[5000];
    static int[] clicks = new int[5000];    

    public static void main(String[] args) {
        String filePath = "input.txt";
        String line;
        List<Integer> ids = new ArrayList<>();
        
        File file = new File(filePath);
        try (BufferedReader br = new BufferedReader(new FileReader(file), 16384)) {

               while ((line = br.readLine()) != null) {
            int id = Integer.parseInt(line);
            ids.add(id);
        }
        br.close();
        
        //Learned from the last years using Map, Collectors and List functions to group and sort the list
        Map<Integer, Long> countsById = ids.stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        List<Map.Entry<Integer, Long>> sortedList = countsById.entrySet().stream()
                .sorted((first, second) -> Long.compare(second.getValue(), first.getValue()))
                .toList();
        
        //Part 1 Only Top 3
        long part1 = 1;
        for (int i = 0; i < 3; i++) {  
            part1 *= sortedList.get(i).getKey();
        }

        System.out.println("Multiplied top 3 IDs: " + part1);
        
        //Part 2 Only least 3
        long part2 = 1;
        int n = sortedList.size();
        for (int i = n - 1; i >= n - 3; i--) {
            part2 *= sortedList.get(i).getKey();
        }
        
        System.out.println("Multiplied least 3 IDs: " + part2);        
        
        } catch (IOException e) {
            System.out.println("File not found.");
        }
    
    }
}

