package com.smartcv;

import java.io.FileWriter;
import java.io.IOException;

public class ReadWriteHashPass { ;
    LoginMenu.UserAccount userAccount = new LoginMenu.UserAccount();
    public static class writePasswordToFile extends ReadWriteHashPass {
        //write our details to the file
        public writePasswordToFile(String username, String password, int accountIdentification){
            userAccount.username = username;
            userAccount.accountIdentification = String.valueOf(accountIdentification);
            userAccount.hashedPassword = password;
            //create a fileWriter object that takes in the txt file and appends to it the username and hashed password
            try(FileWriter passwordWriter= new FileWriter("SmartCVPassword.txt", true)){
                passwordWriter.write("LOGIN ACCOUNT DATABASE\n");
                passwordWriter.write("Username: " + userAccount.username + "\n");
                passwordWriter.write("Password: " + userAccount.hashedPassword + "\n");
                passwordWriter.write("AccountID: " + userAccount.accountIdentification + "\n");
                System.out.println("Details was written to the file successfully!");
            }catch (IOException e){
                //throw an exception event
                throw new RuntimeException("The password file could not be written!", e);
            }
        }
    }
}
