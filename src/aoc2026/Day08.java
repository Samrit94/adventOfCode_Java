package aoc2026;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Day08 {

    public static void main(String[] args) {

        String filePath = "input.txt";        
        
        //Part 1
        String password = findPassword(filePath);        
        System.out.println("Password: " + password);
        
        //Part 2
        long extend = 100000000000000L;
        String passwordExtended = findPassowrdExtended(filePath, extend);
        System.out.println("Password extended: " + passwordExtended);
        
    }
    
    
    public static String findPassword(String filePath) {        
        String seed = "";
        int passwordStart = -1;
        int passwordLength = -1;
    
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {      
                if (line.contains("Seed: ")) {
                    seed = line.split(": ")[1];
                } else if (line.contains("Password start: ")) {
                    passwordStart = Integer.parseInt(line.split(": ")[1].trim());
                } else if (line.contains("Password length: ")) {
                    passwordLength = Integer.parseInt(line.split(": ")[1].trim());
                }
            }
            br.close();            
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        
        //brute force it
        var chars = new StringBuilder(seed);
        int n = 1;
        while (chars.length() < passwordStart + passwordLength) {
            int startPosition = n - 1;
            int endPosition = Math.min(startPosition + n, chars.length());   
    
            String chunk = chars.substring(startPosition, endPosition);
            chars.append(new StringBuilder(chunk).reverse());                
            n++;
        }    
        
        return chars.substring(passwordStart - 1, passwordStart - 1 + passwordLength);
    }
    
    
    public static String findPassowrdExtended(String filePath, long extended) {
        String seed = "";
        long passwordStart = -1;
        int passwordLength = -1;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.contains("Seed: ")) {
                    seed = line.split(": ")[1];
                } else if (line.contains("Password start: ")) {
                    passwordStart = Long.parseLong(line.split(": ")[1].trim());
                } else if (line.contains("Password length: ")) {
                    passwordLength = Integer.parseInt(line.split(": ")[1].trim());
                }
            }
            br.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        passwordStart = passwordStart + extended;

        var password = new StringBuilder();
        
        //still sorta brute force it
        for (int i = 0; i < passwordLength; i++) {
            long position = passwordStart - 1 + i;           

            //trace the position back until it lands inside the seed
            while (position >= seed.length()) {
                long length = seed.length();           
                long stepNumber = 1;

                while (true) {
                    long chunkLength = Math.min(stepNumber, length - (stepNumber - 1));   

                    if (position < length + chunkLength) {
                        long chunkDistance = position - length;                        
                        position = (stepNumber - 1) + (chunkLength - 1 - chunkDistance);        
                        break;
                    }

                    length += chunkLength;
                    stepNumber++;
                }
            }

            password.append(seed.charAt((int) position));
        }

        return password.toString();
    
    }
}
