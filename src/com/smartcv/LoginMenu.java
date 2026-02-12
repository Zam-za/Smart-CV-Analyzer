package com.smartcv;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Scanner;
import java.io.*;
import java.nio.file.*;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.lang.Thread.sleep;

public class LoginMenu {

    public static class UserAccount {
        //create our attributes of UserAccount
        protected String username;
        private String password;
        private String storedUsername;
        private String storedPassword;
        protected String accountIdentification;
        protected String hashedPassword;
        //create our class objects
        AccountInfo accountInfo = new AccountInfo();
        HashPassword hashPassword;
        ReadWriteHashPass readwritehashPass;
        //create objects for our ENUMERATORS
        static AccountState accountState = AccountState.UNDECIDED;
        LoginState neutral = LoginState.NEUTRAL;
        //create attribute for getting the operating system type
        private final String operatingSystem = System.getProperty("os.name").toLowerCase();
        //create attributes contributing to login logic
        private int input_Count = 0;
        private final int MAX_ATTEMPTS = 3;



        // Constructor for the UserAccount Class
        public UserAccount() {
            //leave empty
        }


        public static void accountMenuDisplay(){
            System.out.println("|==|PLEASE SELECT A SIGN IN OPTION|==|");
            System.out.println("Enter Your Company Email/Username AND Password");
        }

        public static void accountMenuAdditionals(){
            System.out.println("Forgotten Details? [X]");
            System.out.println("Create An Account Here -> [X]");
        }

        public void accountMenuChoices(){
            //create a menu option to check if the user would like to keep their account or delete it. If the set of X, x or Y,y contains their choice character
            //go through the correct route to allow the user to access the area based off the option they choose
            System.out.println("Would You Wish To View Extra Options? (==ACCOUNT RESET / ACCOUNT CREATION / ACCOUNT LOGIN==) ");
            System.out.println("Select [X/O/Y] for [Option1 / Option2 / Option3]");
            Scanner optionsScanner = new Scanner(System.in);
            String input = optionsScanner.nextLine().toLowerCase();
            if (input.equals("x")){
                try {
                    resetAccount();
                    checkAccountCredibility();
                    printLoadingScreen();
                    createAccount();
                    detailEntry();
                } catch (NoSuchAlgorithmException | IOException e) {
                    throw new RuntimeException("There Was An Issue Resetting Your Account", e);
                }
            } else if (input.equals("o")){
                try{
                    checkAccountCredibility();
                    createAccount();
                    detailEntry();
                } catch (NoSuchAlgorithmException | FileNotFoundException e){
                    throw new RuntimeException("There Was An Error Checking Account Credibility And Making An Account", e);
                }
            } else if (input.equals("y")){
                detailEntry();
            }
        }

        public String detailEntry() {
            //initially set authentication state to unauthenticated to loop this menu and then set our input count at 0 initially
            neutral = LoginState.UNAUTHENTICATED;
            input_Count = 0;
            while (neutral == LoginState.UNAUTHENTICATED) {
                //while the user is in this unauthenticated enumerator state allow them to try login
                Scanner loginInput = new Scanner(System.in);
                System.out.println("\033[1m==|Username|==:\033[0m ");
                username = loginInput.nextLine();
                System.out.println("\033[1m==|Password|==:\033[0m ");
                password = loginInput.nextLine();
                setHashedPassword(password);
                try {
                    //try and read the stored database file and check the username and password storing it in a new variable
                    BufferedReader fileReader = new BufferedReader(new FileReader("SmartCVPassword.txt"));
                    String line;
                    while ((line = fileReader.readLine()) != null) {
                        if (line.startsWith("Username: ")) {
                            this.storedUsername = line.substring("Username: ".length());
                        }
                        if (line.startsWith("Password: ")) {
                            this.storedPassword = line.substring("Password: ".length());
                        }
                    }

                        //if the username and passwords match then let the user enter their account
                        if (username.equals(storedUsername) && hashedPassword.equals(storedPassword)) {
                            neutral = LoginState.AUTHENTICATED;
                            input_Count = 0;
                            System.out.println("==|Your Account Details Have Been Authenticated|==");
                            System.out.println("Entering Account ID ||=> " + accountInfo.findAccountID());
                            System.out.println("==Entering Account==");
                            printLoadingScreen();
                            MenuScreen menuScreen = new MenuScreen();
                            try {
                                menuScreen.mainAppScreen();
                            }catch (Exception e){
                                System.out.println(e.getMessage());
                            }
                            //otherwise reverse the logic and if they do not match, set the state back to unauthenticated and increment our input count by 1
                        } else {
                            neutral = LoginState.UNAUTHENTICATED;
                            input_Count++;
                            System.out.println("==|Your Account Details Have Been Unauthenticated|==");
                            System.out.println("Either Your Password OR Username Did Not Match Our Database");
                            System.out.println("Attempt " + input_Count + " Out Of " + MAX_ATTEMPTS + " Attempts");
                            System.out.println("Try Again [x]");
                            //once input count hits our FINAL variable initialized as 3, we then detect this and call forgotten details
                            if (input_Count == MAX_ATTEMPTS) {
                                System.out.println("3 Wrong Inputs Have Been Detected ");
                                System.out.println("Calling Forgotten Details ");
                                input_Count = 0;
                                printLoadingScreen();
                                resetAccount();
                                //if the password is otherwise empty and both sections have nothing in them print this to the user as a little warning indicator message simulation
                            }
                        }
                } catch (FileNotFoundException e) {
                    throw new RuntimeException("The Database File Could Not Be Found, Our Detail Entry Is Unresolved", e);
                } catch (IOException e) {
                    throw new RuntimeException("There Was An Unexpected Runtime Error", e);
                }
            }
            if (password.isEmpty() || username.isEmpty()) {
                System.out.println("=>Please Fill In All Fields");
                for (int i = 0; i < 3; i++) {
                    System.out.println("!");
                    try {
                        new ProcessBuilder ("cmd", "/c", "cls").inheritIO().start().waitFor();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    } catch (IOException e) {
                        throw new RuntimeException("Could Not Clear Screen", e);
                    }
                }
            }
            //return the hashed password of the password the user inputted
            return hashedPassword;
        }

        //set our hashed password
        public String setHashedPassword(String password) {
            hashedPassword = HashPassword.ShaPasswordHash.shaPasswdHash(password);
            return hashedPassword;
        }

        public AccountState checkAccountCredibility() throws FileNotFoundException {
            //get the path to the database file
            Path filePath = Paths.get("SmartCVPassword.txt");
            //if this file does exist then check if the name is actually correct
            if(Files.exists(filePath)){
                if (filePath.getFileName().toString().equals("SmartCVPassword.txt")){
                    try{
                        //create a new fileinputstream of the database file and read each line in the file checking if the file is empty or not
                    InputStream fileStream = new FileInputStream("SmartCVPassword.txt");
                    try (BufferedReader contentCheck = new BufferedReader(new InputStreamReader(fileStream))){

                        //if the file is not empty then block the user from creating a new account only allowing them to access one account or create one at a time
                        if ((contentCheck.readLine()) != null) {
                            System.out.println("There Is Account Data Stored In The File Database SMARTCVPASSWORD.TXT Under An ID => " + accountInfo.findAccountID());
                            System.out.println("==|Please Clear Your Account Record OR Login With This Account|==");
                            accountState = AccountState.BLOCKED;
                        } else {
                            //otherwise state that a new account can be created
                            System.out.println("Account Creation Is Available As No ID Is Stored In The File Database SMARTCVPASSWORD.TXT");
                            System.out.println("==|Please Create An Account To Access The App Features|==");
                            accountState = AccountState.AVAILABLE;
                        }
                        //close the file stream
                        fileStream.close();
                    } catch (IOException e){
                        throw new RuntimeException("Could Not Locate Database File, Please Try Again Later", e);
                    }
                } catch (FileNotFoundException e) {
                        throw new FileNotFoundException(e.getMessage());
                    }
                }
            }
            return accountState;
        }

        public UserAccount createAccount() throws NoSuchAlgorithmException {
            //if the account state allows a new account to be created let the user create a new username and password that should match a specific regex pattern
            if (accountState == AccountState.AVAILABLE) {
                if(Files.exists(Paths.get("SmartCVPassword.txt"))) {

                    Scanner usernameCreation = new Scanner(System.in);
                    Scanner passwordCreation = new Scanner(System.in);

                    System.out.println("\033[3mWelcome To SmartCV Account Creator\033[0m");
                    System.out.println("|==Please Enter A Desired Username and Password==|");
                    System.out.println("==|NOTE-> Password MUST Be Between 8 and 16 Characters Contain At Least ONE or MORE: ");
                    System.out.println("(1)UpperCase Letter " + "(2)Lower Case Letter " + "(3)Numerical Digit " + "(4)And Special Character ");
                    System.out.println("USERNAME: ");
                    String newUsername = usernameCreation.nextLine();
                    System.out.println("PASSWORD: ");
                    String newPassword = passwordCreation.nextLine();
                    try {
                        //if the password matches this regex pattern then the user can have a new account and ID stored
                        //the password MUST contain the mentioned features above in the SOUT statement
                        Pattern conditionSearch = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^a-zA-Z0-9]).{8,16}$");
                        Matcher conditionMatch = conditionSearch.matcher(newPassword);
                        if (conditionMatch.matches()) {
                            //create a new random account ID and then write this to the file
                            int newAccountIdentification = 100000 + SecureRandom.getInstanceStrong().nextInt(900000);
                            accountIdentification = String.valueOf(newAccountIdentification);
                            String newHashedPassword = HashPassword.ShaPasswordHash.shaPasswdHash(newPassword);
                            new ReadWriteHashPass.writePasswordToFile(newUsername, newHashedPassword, newAccountIdentification);
                            this.username = newUsername;
                            this.password = newHashedPassword;
                            this.accountIdentification = String.valueOf(newAccountIdentification);
                            return this;
                        } else {
                            //otherwise print and catch all our errors below
                            System.out.println("Your Password Requires The Mentioned Requirements");
                            System.out.println("Please Try Again [x]");
                            createAccount();
                        }
                    } catch (NoSuchAlgorithmException e) {
                        throw new RuntimeException("We Had An Error With Registering Your Password And Username Details", e);
                    }
                } else {
                    System.out.println("The File Database Is Non-Existent, Try Creating An Account [x]");
                }
            } else if (accountState.equals(AccountState.BLOCKED)) {
                System.out.println("==>Your Account State Cannot Be Created Please Delete Your Old Record Or Login With That Account(=)");
            }
            return this;
        }

        public File resetAccount() throws FileNotFoundException, IOException {
            //get the existence of the database file and allow the user to see the account they wish to remove and select an option from A OR B
            if (Files.exists(Paths.get("SmartCVPassword.txt"))) {
                System.out.println("__Welcome To SmartCV Account Remover__");
                System.out.println("Are You Sure You Wish To Remove Account Record UNDER ==> " + accountInfo.findAccountID());
                System.out.println("USERNAME: " + getStoredUsername());
                System.out.println("ID: " + accountInfo.findAccountID());
                System.out.println("[DELETE ACCOUNT / KEEP ACCOUNT] ");
                System.out.println("Select [X/O] for [Option1/Option2] ");
                Scanner deletionScanner = new Scanner(System.in);
                String deletionChoice = deletionScanner.nextLine().toLowerCase();
                //if the user chooses to delete their account confirming their choice from SET A
                //then delete that users account and attempt to delete the file following the hardcoded Path
                if (deletionChoice.equals("x")) {
                    System.out.println("Account Deletion Confirmed ");
                    System.out.println("Last Deleted Account ID: " + accountInfo.findAccountID());
                    try {
                        BufferedReader reader = new BufferedReader(new FileReader("SmartCVPassword.txt"));
                        BufferedWriter writer = new BufferedWriter(new FileWriter("SmartCVPassword.txt"));
                        String line;
                        while((line = reader.readLine()) != null) {
                            writer.write(line);
                            writer.newLine();
                        }
                        //catch our exceptions below
                    } catch (FileNotFoundException e) {
                        throw new FileNotFoundException(e.getMessage());
                    }
                    //otherwise keep the account that they have access to currently
                } else if (deletionChoice.equals("o")) {
                    System.out.println("Account ID: " + accountInfo.findAccountID());
                    System.out.println("Will Be Kept In Our Database");
                }
            }
            return new File("SmartCVPassword.txt");
        }

        private void printLoadingScreen(){
            for (int i = 0; i < 3; i++){
                System.out.print(".");
                try{
                    sleep(1000);
                } catch (InterruptedException e){
                    throw new RuntimeException("There Was An Unexpected Error While Loading", e);
                }
            }
        }

        public String getStoredUsername() throws FileNotFoundException, IOException {
            //try and read the stored database file and check the username and password storing it in a new variable
            BufferedReader fileReader = new BufferedReader(new FileReader("SmartCVPassword.txt"));
            String line;
            while ((line = fileReader.readLine()) != null) {
                if (line.startsWith("Username: ")) {
                    this.storedUsername = line.substring("Username: ".length());
                }
            }
            return storedUsername;
        }
        // State our getters and setters
        public String getUsername() {
            return username;
        }

        public String getPassword() {
            return password;
        }

        public String getHashedPassword() {
            return hashedPassword;
        }

        public int getInput_count() {
            return input_Count;
        }


        public void setInput_count(int input_count) {
            this.input_Count = input_count;
        }
    }
}



