package com.smartcv;

import javax.swing.text.html.Option;
import java.io.IOException;
import java.net.URISyntaxException;
import java.security.NoSuchAlgorithmException;
import java.util.Scanner;

import static java.lang.Thread.sleep;
import com.smartcv.LoginMenu.UserAccount.*;

public class MainApplicationSetup {
    static AboutUs aboutUs = new AboutUs();;
    static MenuScreen menuScreen = new MenuScreen();
    static Scanner menuScanner = new Scanner(System.in);

    public static void mainMenuScreen() throws IOException, URISyntaxException {
        System.out.println("\t\t\t\t\tSMART CV ANALYZER " + "ABOUT SECTION " + "OPTIONS AND USEFUL LINKS");
        System.out.println(menuScreen.descriptiveText);
        System.out.println("\t\t\t\t\t\tGET STARTED");
        System.out.print("\t\t\t\t\t\t[A](ABOUT) [B](OPTIONS) [C](GET STARTED) => ");
        String menuSelection = menuScanner.nextLine().toLowerCase();
        System.out.println("\n\n\n");
        System.out.println(menuScreen.detailedIntro);
        System.out.println(menuScreen.detailedDescription);
        System.out.print("Choice : " + menuSelection + " Selected, Entering Path");
        menuLoadingScreen();
        System.out.println("Press Any Button To Continue");
        try{
            System.in.read();
        }catch (IOException e){
            e.printStackTrace();
        }
            if (menuSelection.equals("a")) {
                aboutUs.aboutUsSection();
            } else if (menuSelection.equals("b")) {
                try {
                    OptionsAndUsefulLinks.setColorMenu();
                } catch (Exception e) {
                    throw new IOException("Error Opening The Colour Menu [x]");
                }
            } else if (menuSelection.equals("c")) {
                LoginMenu.UserAccount userAccount = new LoginMenu.UserAccount();
                LoginMenu.UserAccount.accountMenuDisplay();
                userAccount.accountMenuChoices();
            } else {
                System.out.println("Invalid Selection");
                System.out.println("Try Again[x]");
                mainMenuScreen();
            }
    }

    public static void menuLoadingScreen() throws IOException, URISyntaxException {
        for (int i = 0; i < 3; i++){
            System.out.print(".");
            try {
                sleep(1000);
            }catch (InterruptedException e){
                throw new RuntimeException("Error While Loading The Menu Path");
            }
        }
    }
}
