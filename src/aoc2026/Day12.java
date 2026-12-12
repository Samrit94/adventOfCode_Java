package aoc2026;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class Day12 {
    //took a long time to figure this out 
    //ran into a lot of trial and error because of heap space errors
    //google, youtube and reddit helped a lot to understand what I needed to do
    
    //position that can get very large: x = column, y = row
    record P(long x, long y) {}
    static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    static Map<Character, char[][]> recursive = new HashMap<>();
    static Map<Character, char[][]> mundane = new HashMap<>();
    //Cache: "room/depth" -> graph
    static Map<String, Map<P, List<Map.Entry<P, Long>>>> nested = new HashMap<>();

    public static void main(String[] args) {
        String filePath = "input.txt";

        var text = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                text.append(line).append('\n');
            }
            br.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        //each block: header, recursive pattern, mundane maze
        for (String block : text.toString().strip().split("\n\n\n")) {
            String[] parts = block.split("\n\n");
            char key = parts[0].charAt(6);       
            recursive.put(key, parts[1].lines().map(String::toCharArray).toArray(char[][]::new));
            mundane.put(key, parts[2].lines().map(String::toCharArray).toArray(char[][]::new));
        }

        long size = mundane.get('T')[0].length;
        long last = 1;                            
        for (int i = 0; i < 10; i++) {
            last *= size;
        }
        last -= 1;

        var graph = dfs('T', 9);

        //shortest path from the left edge to the right edge
        long numSteps = Long.MAX_VALUE;
        for (var entry : graph.entrySet()) {
            if (entry.getKey().x() == 0) {
                for (var edge : entry.getValue()) {
                    if (edge.getKey().x() == last) {
                        numSteps = Math.min(numSteps, edge.getValue());
                    }
                }
            }
        }

        System.out.println("Fewest steps requiered: " + numSteps);
    }

    //shortest paths between border cells of 'room' at given depth
    static Map<P, List<Map.Entry<P, Long>>> dfs(char room, int depth) {
        String key = room + "/" + depth;
        var cached = nested.get(key);
        if (cached != null) {
            return cached;
        }

        Map<P, List<Map.Entry<P, Long>>> edges = new HashMap<>();

        if (depth == 0) {
            //plain maze: breadth-frist search from the 4 doors
            char[][] grid = mundane.get(room);
            int size = grid[0].length;
            int end = size - 1;

            int[][] doors = {
                {size / 2, 0},          // top
                {0, size / 2},          // left
                {size / 2, size - 1},   // bottom
                {size - 1, size / 2},   // right
            };
            for (int[] door : doors) {
                bfs(edges, grid, door[0], door[1], end);
            }

        } else {
            //build room out of smaller rooms
            char[][] grid = recursive.get(room);
            int width = grid[0].length;

            long size = 1;                      
            for (int i = 0; i < depth; i++) {
                size *= width;
            }

            var graph = new HashMap<P, List<Map.Entry<P, Long>>>();

            //copy every sub-room paths, shifted to position
            for (int y = 0; y < grid.length; y++) {
                for (int x = 0; x < width; x++) {
                    long offX = x * size;
                    long offY = y * size;
                    var inner = dfs(grid[y][x], depth - 1);

                    for (var e : inner.entrySet()) {
                        P from = new P(e.getKey().x() + offX, e.getKey().y() + offY);
                        var list = graph.computeIfAbsent(from, k -> new ArrayList<>());
                        for (var to : e.getValue()) {
                            P next = new P(to.getKey().x() + offX, to.getKey().y() + offY);
                            list.add(Map.entry(next, to.getValue()));
                        }
                    }
                }
            }

            //link doors that touch each other
            for (var e : graph.entrySet()) {
                P from = e.getKey();
                for (int[] d : DIRS) {
                    P to = new P(from.x() + d[0], from.y() + d[1]);
                    if (graph.containsKey(to)) {
                        e.getValue().add(Map.entry(to, 1L));
                    }
                }
            }

            //shortest paths from every border door of the big room
            long end = width * size - 1;
            for (P start : graph.keySet()) {
                if (start.x() == 0 || start.y() == 0 || start.x() == end || start.y() == end) {
                    dijkstra(edges, graph, start, end);
                }
            }
        }

        nested.put(key, edges);
        return edges;
    }

    //breadth-frist search through '.' cells; stops at every border cell it reaches
    static void bfs(Map<P, List<Map.Entry<P, Long>>> output, char[][] grid,
                    int startX, int startY, int end) {
        boolean[][] seen = new boolean[grid.length][grid[0].length];
        var todo = new ArrayDeque<int[]>();          

        todo.add(new int[] {startX, startY, 0});
        seen[startY][startX] = true;

        while (!todo.isEmpty()) {
            int[] cur = todo.poll();
            int x = cur[0], y = cur[1], cost = cur[2];

            boolean isStart = (x == startX && y == startY);
            if (!isStart && (x == 0 || y == 0 || x == end || y == end)) {
                output.computeIfAbsent(new P(startX, startY), k -> new ArrayList<>())
                      .add(Map.entry(new P(x, y), (long) cost));
                continue;                            // don't walk along the border
            }

            for (int[] d : DIRS) {
                int nx = x + d[0];
                int ny = y + d[1];
                if (ny >= 0 && ny < grid.length && nx >= 0 && nx < grid[ny].length
                        && grid[ny][nx] == '.' && !seen[ny][nx]) {
                    seen[ny][nx] = true;
                    todo.add(new int[] {nx, ny, cost + 1});
                }
            }
        }
    }

    //Dijkstra on door graph; stops at every border door it reaches
    static void dijkstra(Map<P, List<Map.Entry<P, Long>>> output,
                         Map<P, List<Map.Entry<P, Long>>> graph, P start, long end) {
        var todo = new PriorityQueue<Map.Entry<P, Long>>(Map.Entry.comparingByValue());
        var seen = new HashMap<P, Long>();

        todo.add(Map.entry(start, 0L));
        seen.put(start, 0L);

        while (!todo.isEmpty()) {
            var current = todo.poll();
            P point = current.getKey();
            long cost = current.getValue();

            if (cost > seen.get(point)) {
                continue;       
            }

            if (!point.equals(start)
                    && (point.x() == 0 || point.y() == 0 || point.x() == end || point.y() == end)) {
                output.computeIfAbsent(start, k -> new ArrayList<>())
                      .add(Map.entry(point, cost));
                continue;
            }

            var next = graph.get(point);
            if (next == null) {
                continue;
            }
            for (var edge : next) {
                long nextCost = cost + edge.getValue();
                Long old = seen.get(edge.getKey());
                if (old == null || nextCost < old) {
                    seen.put(edge.getKey(), nextCost);
                    todo.add(Map.entry(edge.getKey(), nextCost));
                }
            }
        }
    }
}