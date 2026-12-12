package aoc2026;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class Day06 {

    public static void main(String[] args) {
        String filePath = "input.txt";
        
        var connections = new HashMap<Integer, List<Integer>>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split("-");
                int from = Integer.parseInt(parts[0]);
                for (String value : parts[1].split(",")) {
                    int to = Integer.parseInt(value);
                    connections.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
                    connections.computeIfAbsent(to, k -> new ArrayList<>()).add(from);
                }
            }            
            br.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        //Corners = lights with exactly 2 neighbors
        var corners = new ArrayList<Integer>();
        for (var entry : connections.entrySet()) {
            if (entry.getValue().size() == 2) {
                corners.add(entry.getKey());
            }
        }

        //Part 1
        var remaining = new HashSet<>(connections.keySet());
        Set<Integer> layer = new HashSet<>(corners);
        remaining.removeAll(layer);

        while (remaining.size() > 1) {
            var nextLayer = new HashSet<Integer>();
            for (int id : layer) {
                nextLayer.addAll(connections.get(id));
            }
            remaining.removeAll(nextLayer);
            layer = nextLayer;
        }
        int lightIdMiddle = remaining.iterator().next();

        System.out.println("ID of middle light: " + lightIdMiddle);

        //Part 2
        int x1 = 47, y1 = 30;               // light 1 is at 47,30
        int dx = 56 - 47, dy = 35 - 30;     // light 3 is at 56,35 -> 9 right, 5 down
        int target = 2026;

        int sum = 0;    // will become x + y of the target
        int diff = 0;   // will become x - y of the target

        for (int corner : corners) {
            //distance from corner to every light (breadth-first search, had to look up how to best do this)
            var dist = new HashMap<Integer, Integer>();
            var queue = new ArrayDeque<Integer>();
            dist.put(corner, 0);
            queue.add(corner);
            while (!queue.isEmpty()) {
                int id = queue.poll();
                for (int neighbor : connections.get(id)) {
                    if (!dist.containsKey(neighbor)) {
                        dist.put(neighbor, dist.get(id) + 1);
                        queue.add(neighbor);
                    }
                }
            }

            int distanceId1 = dist.get(1);
            int distanceId3 = dist.get(3);
            int distanceTarget = dist.get(target);

            //difference d1 - d3 to figure out the corners
            int change = distanceId1 - distanceId3;
            if (change == dx + dy) {            // corner at max x, max y
                sum = x1 + y1 + distanceId1 - distanceTarget;
            } else if (change == -dx - dy) {    // corner at min x, min y
                sum = x1 + y1 - distanceId1 + distanceTarget;
            } else if (change == dx - dy) {     // corner at max x, min y
                diff = x1 - y1 + distanceId1 - distanceTarget;
            } else if (change == -dx + dy) {    // corner at min x, max y
                diff = x1 - y1 - distanceId1 + distanceTarget;
            }
        }

        int x = (sum + diff) / 2;
        int y = (sum - diff) / 2;

        System.out.println("Coordinates of ID 2026: " + x + "," + y);
    }
}
