package com.smartcv;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Paths;

public class AccountInfo {
    LoginMenu.UserAccount user;
    private String storedAccountID;

    public String findAccountID() throws IOException {
        Paths.get("SmartCVPassword.txt");
        try {
            BufferedReader br = new BufferedReader(new FileReader("SmartCVPassword.txt"));
            String line;
            while ((line = br.readLine()) != null){
                if (line.startsWith("AccountID: ")){
                    storedAccountID = line.substring("AccountID: ".length());
                }
            }
            return storedAccountID;
        }catch (FileNotFoundException e){
            throw new IOException("The Password Database Could Not Find A Corresponding ID ");
        }
    }
}

