package aoc2026;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class Day09 {

    public static void main(String[] args) {
        String filePath = "input.txt";  

        long milisecondsHalf = calculateMilisecondsHalf(filePath);
        System.out.println("Sum of microseconds half repaird: " + milisecondsHalf); 
        
        long milisecondsFull = calculateMilisecondsFull(filePath);
        System.out.println("Sum of microseconds full repaird: " + milisecondsFull); 

        
    }

    public static long calculateMilisecondsHalf(String filePath) {
        var lines = new ArrayList<char[]>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line.toCharArray());
            }
            br.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        char[][] grid = lines.toArray(new char[0][]);
        int rows = grid.length;
        int cols = grid[0].length;

        //filling in . until nothing changes
        boolean keepChecking = true;
        while (keepChecking) {
            keepChecking = false;

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if (grid[r][c] != '.') {
                        continue;
                    }

                    //Y = neighbor connects to this cell
                    //N = it doesn't
                    //? = unknown yet
                    char up;
                    if (r == 0 || "#-LJ".indexOf(grid[r - 1][c]) >= 0) {
                        up = 'N';
                    } else if ("|F7".indexOf(grid[r - 1][c]) >= 0) {
                        up = 'Y';    
                    } else {
                        up = '?';
                    }

                    char down;
                    if (r == rows - 1 || "#-F7".indexOf(grid[r + 1][c]) >= 0) {
                        down = 'N';
                    } else if ("|LJ".indexOf(grid[r + 1][c]) >= 0) {
                        down = 'Y';
                    } else {
                        down = '?';
                    }

                    char left;
                    if (c == 0 || "#|7J".indexOf(grid[r][c - 1]) >= 0) {
                        left = 'N';
                    } else if ("-FL".indexOf(grid[r][c - 1]) >= 0) {
                        left = 'Y';
                    } else {
                        left = '?';
                    }

                    char right;
                    if (c == cols - 1 || "#|FL".indexOf(grid[r][c + 1]) >= 0) {
                        right = 'N';
                    } else if ("-7J".indexOf(grid[r][c + 1]) >= 0) {
                        right = 'Y';
                    } else {
                        right = '?';
                    }

                    //checking through the directions combinations
                    if ((up    == 'Y' && down  == 'Y') || (left == 'N' && right == 'N')) grid[r][c] = '|';
                    if ((left  == 'Y' && right == 'Y') || (up   == 'N' && down  == 'N')) grid[r][c] = '-';
                    if ((right == 'Y' && down  == 'Y') || (up   == 'N' && left  == 'N')) grid[r][c] = 'F';
                    if ((left  == 'Y' && down  == 'Y') || (up   == 'N' && right == 'N')) grid[r][c] = '7';
                    if ((right == 'Y' && up    == 'Y') || (down == 'N' && left  == 'N')) grid[r][c] = 'L';
                    if ((left  == 'Y' && up    == 'Y') || (down == 'N' && right == 'N')) grid[r][c] = 'J';

                    if (grid[r][c] != '.') {
                        keepChecking = true;
                    }
                }
            }
        }

        //add up costs
        long sum = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int baseCost = switch (grid[r][c]) {
                    case '|' -> 2;
                    case '-' -> 3;
                    case 'F' -> 5;
                    case '7' -> 7;
                    case 'L' -> 11;
                    case 'J' -> 13;
                    default  -> 0;          // not a pipe -> adds nothing
                };
                sum += baseCost * (1L + r + 1000L * c);
            }
        }
        
        return sum;
    }
    
    public static long calculateMilisecondsFull(String filePath) {
        var lines = new ArrayList<char[]>();
        int numberTraces = 0;
        
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                for (char ch : line.toCharArray()) {
                    if (ch != '#') {
                        numberTraces++;
                    }
                }
                lines.add(line.toCharArray());
            }
            br.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        char[][] grid = lines.toArray(new char[0][]);
        int rows = grid.length;
        int cols = grid[0].length;

        //four directions, always in this order: up, down, left, right
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        // neighbor in direction does NOT connect back / DOES connect back
        String[] blocks   = {"#-LJ", "#-F7", "#|7J", "#|FL"};
        String[] connects = {"|F7",  "|LJ",  "-FL",  "-7J"};

        boolean keepChecking = true;
        while (keepChecking) {
            keepChecking = false;

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if (grid[r][c] != '.') {
                        continue;
                    }

                    //Y = neighbor connects to this cell
                    //N = it doesn't
                    //? = unknown yet
                    char[] conn = new char[4];   // [0]=up, [1]=down, [2]=left, [3]=right
                    for (int d = 0; d < 4; d++) {
                        int nr = r + dirs[d][0];
                        int nc = c + dirs[d][1];
                        if (nr < 0 || nr >= rows || nc < 0 || nc >= cols
                                || blocks[d].indexOf(grid[nr][nc]) >= 0) {
                            conn[d] = 'N';
                        } else if (connects[d].indexOf(grid[nr][nc]) >= 0) {
                            conn[d] = 'Y';
                        } else {
                            conn[d] = '?';
                        }
                    }

                    for (int from = 0; from < 4; from++) {
                        if (conn[from] != 'Y') {
                            continue;
                        }
                        for (int to = 0; to < 4; to++) {
                            if (to == from) {
                                continue;
                            }

                            int dr = dirs[from][0];
                            int dc = dirs[from][1];
                            int targetR = r + dirs[to][0];
                            int targetC = c + dirs[to][1];
                            int curR = r + dr;
                            int curC = c + dc;
                            int numberCells = 2;   // (r, c) and first neighbor

                            while (true) {
                                if (curR == targetR && curC == targetC) {
                                    break;
                                }
                                if (curR < 0 || curR >= rows || curC < 0 || curC >= cols) {
                                    break;   //walked off the grid
                                }
                                char cell = grid[curR][curC];
                                if (cell == '.') {
                                    break;
                                }
                                numberCells++;

                                if ("|LJ".indexOf(cell) >= 0 && dr != 1) {
                                    dr = -1; dc = 0;          // go up
                                } else if ("|F7".indexOf(cell) >= 0 && dr != -1) {
                                    dr = 1; dc = 0;           // go down
                                } else if ("-7J".indexOf(cell) >= 0 && dc != 1) {
                                    dr = 0; dc = -1;          // go left
                                } else if ("-FL".indexOf(cell) >= 0 && dc != -1) {
                                    dr = 0; dc = 1;           // go right
                                } else {
                                    break;   //no way to continue
                                }
                                curR += dr;
                                curC += dc;
                            }

                            if (curR == targetR && curC == targetC && numberCells < numberTraces) {
                                conn[to] = 'N';
                            }
                        }
                    }

                    char up = conn[0], down = conn[1], left = conn[2], right = conn[3];

                    if ((up    == 'Y' && down  == 'Y') || (left == 'N' && right == 'N')) grid[r][c] = '|';
                    if ((left  == 'Y' && right == 'Y') || (up   == 'N' && down  == 'N')) grid[r][c] = '-';
                    if ((right == 'Y' && down  == 'Y') || (up   == 'N' && left  == 'N')) grid[r][c] = 'F';
                    if ((left  == 'Y' && down  == 'Y') || (up   == 'N' && right == 'N')) grid[r][c] = '7';
                    if ((right == 'Y' && up    == 'Y') || (down == 'N' && left  == 'N')) grid[r][c] = 'L';
                    if ((left  == 'Y' && up    == 'Y') || (down == 'N' && right == 'N')) grid[r][c] = 'J';

                    if (grid[r][c] != '.') {
                        keepChecking = true;
                    }
                }
            }
        }

        //add up the costs
        long sum = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int baseCost = switch (grid[r][c]) {
                    case '|' -> 2;
                    case '-' -> 3;
                    case 'F' -> 5;
                    case '7' -> 7;
                    case 'L' -> 11;
                    case 'J' -> 13;
                    default -> 0;
                };
                sum += baseCost * (1L + r + 1000L * c);
            }
        }
        
        return sum;

    }
    


}
