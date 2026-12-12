package aoc2026;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class Day07 {
    public static void main(String[] args) {
        String filePath = "input.txt";
        
        var known = new HashMap<String, double[]>();   
        var rules = new ArrayList<String[]>();        
        var names = new TreeSet<String>();             

        try (BufferedReader br =new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(" is ", 2);
                String name = parts[0];
                String tail = parts[1];
                names.add(name);
                
                //interpret line to find rules and names that are known
                if (tail.startsWith("at ")) {
                    String[] xy = tail.substring(3).split(",");
                    known.put(name, new double[] {Integer.parseInt(xy[0]), Integer.parseInt(xy[1])});
                } else if (tail.startsWith("between ")) {
                    String[] ab = tail.substring(8).split(" and ");
                    rules.add(new String[] {"mid", name, ab[0], ab[1]});
                    names.add(ab[0]);
                    names.add(ab[1]);
                } else {
                    String[] offsetAndSrc = tail.split(" from ");
                    String[] xy = offsetAndSrc[0].split(",");
                    rules.add(new String[] {"off", name, offsetAndSrc[1], xy[0], xy[1]});
                    names.add(offsetAndSrc[1]);
                }
            }
            
            br.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        //give every name a column number; SHOVEL and X last
        names.remove("SHOVEL");
        names.remove("X");
        var order = new ArrayList<>(names);
        order.add("SHOVEL");
        order.add("X");

        var index = new HashMap<String, Integer>();
        for (int i = 0; i < order.size(); i++) {
            index.put(order.get(i), i);
        }
        int n = order.size();
        
        //time for some mathematics
        //had to google how to best calculate with the rules
        //build the equations: sum(coefficient * point) = (x, y)
        var equations = new ArrayList<TreeMap<Integer, Double>>();  // column -> coefficient
        var rightSides = new ArrayList<double[]>();                 // {x, y}

        for (int i = 0; i < n; i++) {
            double[] p = known.get(order.get(i));
            if (p != null) {                                // point = (x, y)
                var terms = new TreeMap<Integer, Double>();
                terms.put(i, 1.0);
                equations.add(terms);
                rightSides.add(new double[] {p[0], p[1]});
            }
        }

        for (String[] rule : rules) {
            var terms = new TreeMap<Integer, Double>();
            double[] rhs = new double[2];
            if (rule[0].equals("mid")) {                    // 2*name - a - b = 0
                terms.merge(index.get(rule[1]), 2.0, Double::sum);
                terms.merge(index.get(rule[2]), -1.0, Double::sum);
                terms.merge(index.get(rule[3]), -1.0, Double::sum);
            } else {                                        // name - src = (dx, dy)
                terms.merge(index.get(rule[1]), 1.0, Double::sum);
                terms.merge(index.get(rule[2]), -1.0, Double::sum);
                rhs[0] = Integer.parseInt(rule[3]);
                rhs[1] = Integer.parseInt(rule[4]);
            }
            terms.values().removeIf(v -> Math.abs(v) < 1e-12);
            equations.add(terms);
            rightSides.add(rhs);
        }

        //gaussian elimination: each column gets at most one "pivot" equation
        var basis = new ArrayList<TreeMap<Integer, Double>>(Collections.nCopies(n, null));
        var basisRhs = new double[n][];

        for (int e = 0; e < equations.size(); e++) {
            var terms = equations.get(e);
            double[] rhs = rightSides.get(e);

            while (!terms.isEmpty()) {
                int pivot = terms.firstKey();              // lowest column in this equation
                double factor = terms.get(pivot);

                if (basis.get(pivot) == null) {
                    //new pivot: scale so the pivot coefficient is 1 and store it
                    for (var entry : terms.entrySet()) {
                        entry.setValue(entry.getValue() / factor);
                    }
                    rhs[0] /= factor;
                    rhs[1] /= factor;
                    basis.set(pivot, terms);
                    basisRhs[pivot] = rhs;
                    break;
                }

                //column has a pivot: subtract equation to remove column
                var other = basis.get(pivot);
                for (var entry : other.entrySet()) {
                    int col = entry.getKey();
                    double value = terms.getOrDefault(col, 0.0) - factor * entry.getValue();
                    if (Math.abs(value) < 1e-12) {
                        terms.remove(col);
                    } else {
                        terms.put(col, value);
                    }
                }
                rhs[0] -= factor * basisRhs[pivot][0];
                rhs[1] -= factor * basisRhs[pivot][1];
            }
        }

        //solve for SHOVEL (this section changed with Part2 ->  X first, then SHOVEL)
        int shovelCol = n - 2;
        double[][] result = new double[2][];   // [0] = SHOVEL, [1] = X

        for (int col = n - 1; col >= shovelCol; col--) {
            double[] res = basisRhs[col].clone();
            for (var entry : basis.get(col).entrySet()) {
                int other = entry.getKey();
                if (other != col) {                        // can only be X when col is SHOVEL
                    res[0] -= entry.getValue() * result[other - shovelCol][0];
                    res[1] -= entry.getValue() * result[other - shovelCol][1];
                }
            }
            result[col - shovelCol] = res;
        }
        
        System.out.println("Coordinates of the SHOVEL: " + Math.round(result[0][0]) + "," + Math.round(result[0][1]));

        System.out.println("Coordinates of the X: " +  Math.round(result[1][0]) + "," + Math.round(result[1][1]));
    }

}