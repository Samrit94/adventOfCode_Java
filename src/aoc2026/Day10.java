package aoc2026;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class Day10 {

    public static void main(String[] args) {
        
        String filePath = "input.txt";  

        var maps = new ArrayList<char[][]>();
        var currentMap = new ArrayList<char[]>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.strip();
                if (line.isEmpty()) {
                    maps.add(currentMap.toArray(new char[0][]));
                    currentMap = new ArrayList<>();
                } else {
                    currentMap.add(line.toCharArray());
                }
            }
            br.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        maps.add(currentMap.toArray(new char[0][]));

        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};   // up, down, left, right
        long multiplyValues = 1;
        long multiplyValues2 = 1;

        for (char[][] map : maps) {
            int rows = map.length;
            int width = 0;
            for (char[] row : map) {
                width = Math.max(width, row.length);
            }

            long mapSum = 0;
            var starts = new ArrayList<int[]>();
            var ends = new ArrayList<int[]>();

            //distance from each cell to a robot's end (-1 = unknown); 
            //later robots overwrite earlier ones
            int[][] precomputed = new int[rows][width];
            for (int[] row : precomputed) {
                Arrays.fill(row, -1);
            }

            for (int y = 0; y < rows; y++) {
                for (int x = 0; x < map[y].length; x++) {
                    if (map[y][x] != '@') {
                        continue;
                    }

                    //breadth-frist search from the robot to the nearest 'S'
                    int[][] dist = new int[rows][width];
                    for (int[] row : dist) {
                        Arrays.fill(row, -1);
                    }
                    var queue = new ArrayDeque<int[]>();
                    dist[y][x] = 0;
                    queue.add(new int[] {y, x});

                    int distance = -1;
                    int endY = -1, endX = -1;
                    while (!queue.isEmpty()) {
                        int[] cur = queue.poll();
                        int cy = cur[0], cx = cur[1];
                        if (map[cy][cx] == 'S') {
                            distance = dist[cy][cx];
                            endY = cy;
                            endX = cx;
                            break;
                        }
                        for (int[] d : dirs) {
                            int ny = cy + d[0], nx = cx + d[1];
                            if (ny >= 0 && ny < rows && nx >= 0 && nx < map[ny].length
                                    && map[ny][nx] != '#' && dist[ny][nx] == -1) {
                                dist[ny][nx] = dist[cy][cx] + 1;
                                queue.add(new int[] {ny, nx});
                            }
                        }
                    }
                    
                    mapSum += distance;                      
                    starts.add(new int[] {y, x});
                    ends.add(new int[] {endY, endX});

                    //distances from that end to every cell
                    //
                    if (endY >= 0) {
                        int[][] fromEnd = new int[rows][width];
                        for (int[] row : fromEnd) {
                            Arrays.fill(row, -1);
                        }
                        fromEnd[endY][endX] = 0;
                        queue.clear();
                        queue.add(new int[] {endY, endX});
                        while (!queue.isEmpty()) {
                            int[] cur = queue.poll();
                            int cy = cur[0], cx = cur[1];
                            precomputed[cy][cx] = fromEnd[cy][cx];
                            for (int[] d : dirs) {
                                int ny = cy + d[0], nx = cx + d[1];
                                if (ny >= 0 && ny < rows && nx >= 0 && nx < map[ny].length
                                        && map[ny][nx] != '#' && fromEnd[ny][nx] == -1) {
                                    fromEnd[ny][nx] = fromEnd[cy][cx] + 1;
                                    queue.add(new int[] {ny, nx});
                                }
                            }
                        }
                    }
                }
            }

            multiplyValues *= mapSum;

            //A*: moving all robots together to their goals
            int k = starts.size();
            //y0, x0, y1, x1, etc.
            int[] endState = new int[2 * k];               
            //f, g, y0, x0, y1, x1, etc.
            int[] startEntry = new int[2 + 2 * k];         
            int startH = 0;
            for (int r = 0; r < k; r++) {
                endState[2 * r] = ends.get(r)[0];
                endState[2 * r + 1] = ends.get(r)[1];
                startEntry[2 + 2 * r] = starts.get(r)[0];
                startEntry[2 + 2 * r + 1] = starts.get(r)[1];
                startH = Math.max(startH, precomputed[starts.get(r)[0]][starts.get(r)[1]]);
            }
            //f = g + h, g = 0
            startEntry[0] = startH;                        

            //sorted heap tuples: by f, then g, then positions
            var open = new PriorityQueue<int[]>(Arrays::compare);
            open.add(startEntry);
            var seen = new HashSet<String>();
            int pathLength = -1;

            while (!open.isEmpty()) {
                int[] entry = open.poll();
                int g = entry[1];
                int[] state = Arrays.copyOfRange(entry, 2, entry.length);

                if (Arrays.equals(state, endState)) {
                    pathLength = g;
                    break;
                }
                if (!seen.add(Arrays.toString(state))) {
                    continue;                              
                }

                for (int[] d : dirs) {
                    int[] next = new int[2 + 2 * k];
                    int h = 0;
                    for (int r = 0; r < k; r++) {
                        int ry = state[2 * r], rx = state[2 * r + 1];
                        int ny = ry + d[0], nx = rx + d[1];
                        if (ny >= 0 && ny < rows && nx >= 0 && nx < map[ny].length && map[ny][nx] != '#') {
                            //robot can move
                            ry = ny;                       
                            rx = nx;
                        }                                  
                        //otherwise it stays where it is
                        next[2 + 2 * r] = ry;
                        next[2 + 2 * r + 1] = rx;
                        h = Math.max(h, precomputed[ry][rx]);
                    }
                    String key = Arrays.toString(Arrays.copyOfRange(next, 2, next.length));
                    if (!seen.contains(key)) {
                        next[0] = g + 1 + h;
                        next[1] = g + 1;
                        open.add(next);
                    }
                }
            }

            if (pathLength == -1) {
                throw new IllegalStateException("A* found no path");
            }
            multiplyValues2 *= pathLength;
        }

        System.out.println("Multiplied values together (Part1): " + multiplyValues);
        System.out.println("Multiplied values together (Part2): " + multiplyValues2);
        
    }
    
    
}
