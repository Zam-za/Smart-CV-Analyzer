package com.smartcv;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class MatchLoginDetails {
        public boolean MatchLoginDetails(String username, String enteredPassword) {
            //Hash the entered password
            String enteredPasswordHash = HashPassword.ShaPasswordHash.shaPasswdHash(enteredPassword);
            //create a buffer for our text file and read from it
            try(BufferedReader read = new BufferedReader(new FileReader("SmartCVPassword.txt"))){
                //create a string fileLine
                String fileLine;
                while((fileLine = read.readLine()) != null){
                    //split by our : specifier
                    String split[] = fileLine.split(":");
                    //username and hashpassword have a length of 2 and can be split into two parts
                    //if the length of our regex is 2 parts, then match the first split with the username and the 2nd split with the hashed password
                    if (split.length == 2 && split[0].equals(username) && split[1].equals(enteredPasswordHash)){
                        System.out.println("Your Details Have Been Found In The Database Successfully!");
                        return true;
                    }
                }
            }catch (IOException e){
                e.printStackTrace();
        }
            return false;
    }
}
