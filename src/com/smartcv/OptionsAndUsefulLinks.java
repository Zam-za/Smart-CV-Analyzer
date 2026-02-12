package com.smartcv;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Scanner;

import static com.smartcv.MainApplicationSetup.mainMenuScreen;
import static java.lang.Thread.sleep;

public class OptionsAndUsefulLinks {
    String optionsText = "|-|\033[3mOPTIONS AND USEFUL LINKS PAGE\033[0m|-|";
    //TEXT COLOURS AVAILABLE
    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_BLACK = "\u001B[30m";
    public static final String ANSI_RED = "\u001B[31m";
    public static final String ANSI_GREEN = "\u001B[32m";
    public static final String ANSI_YELLOW = "\u001B[33m";
    public static final String ANSI_BLUE = "\u001B[34m";
    public static final String ANSI_PURPLE = "\u001B[35m";
    public static final String ANSI_CYAN = "\u001B[36m";
    public static final String ANSI_WHITE = "\u001B[37m";
    //BACKGROUND COLOURS AVAILABLE
    public static final String ANSI_RESET_BACKGROUND = "\u001B[0m";
    public static final String ANSI_BLACK_BACKGROUND = "\u001B[40m";
    public static final String ANSI_RED_BACKGROUND = "\u001B[41m";
    public static final String ANSI_GREEN_BACKGROUND = "\u001B[42m";
    public static final String ANSI_YELLOW_BACKGROUND = "\u001B[43m";
    public static final String ANSI_BLUE_BACKGROUND = "\u001B[44m";
    public static final String ANSI_PURPLE_BACKGROUND = "\u001B[45m";
    public static final String ANSI_CYAN_BACKGROUND = "\u001B[46m";
    public static final String ANSI_WHITE_BACKGROUND = "\u001B[47m";

    //track mode to set DARK MODE as our default
    private static boolean isDark = true;
    private static String textColour = ANSI_WHITE;
    private static String backgroundColor = ANSI_BLACK_BACKGROUND;



    public static void setColorMenu() throws InterruptedException, IOException, URISyntaxException {
        Scanner colourChoice = new Scanner(System.in);
        System.out.println("|=| CUSTOMIZATION MENU |=|");
        System.out.println("(1) DARK MODE ");
        System.out.println("(2) CHANGE TEXT COLOUR ");
        System.out.println("(3) CHANGE BACKGROUND COLOUR ");
        System.out.println("(4) EXIT CUSTOMIZATION MENU ");
        System.out.println("(5) RESET CUSTOMIZATION ");
        int selectionChoice = colourChoice.nextInt();
        while (selectionChoice <= 6 && selectionChoice >= 1) {
            switch (selectionChoice) {
                case 1:
                    System.out.println("First Option Selected");
                    darkMode();
                    break;
                case 2:
                    System.out.println("Third Option Selected");
                    changeTextColour();
                    break;
                case 3:
                    System.out.println("Fourth Option Selected");
                    changeBackgroundColour();
                    break;
                case 4:
                    System.out.println("Fifth Option Selected");
                    mainMenuScreen();
                    break;
                case 5:
                    System.out.println("Sixth Option Selected");
                    resetColours();
                default:
                    System.out.println("Invalid Option Selected");
                    System.out.println("Try Again [x]");
            }
        }
    }

    public static void darkMode() throws InterruptedException {
        try {
            System.out.println("PREVIOUS MODE => " + "TEXT: " + String.valueOf(textColour) + "BACKGROUND: " + String.valueOf(backgroundColor));
            System.out.println("NEXT MODE => " + "TEXT: WHITE " + "BACKGROUND: BLACK ");
            colourLoadingScreen();
            textColour = ANSI_WHITE;
            backgroundColor = ANSI_BLACK_BACKGROUND;
            System.out.println("|=| DARK MODE ENTERED |=|");
            setColorMenu();
        }catch (Exception e){
            throw new RuntimeException("Error while setting the DARK color mode", e);
        }
    }

    public static void changeTextColour() throws InterruptedException {
        try {
            Scanner changeTextColourChoice = new Scanner(System.in);
            System.out.println("PREVIOUS MODE => " + "TEXT: " + String.valueOf(textColour));
            System.out.println("AVAILABLE COLOURS => " + "| RED | GREEN | YELLOW | CYAN | BLUE | PURPLE");
            System.out.print("ENTER YOUR PREFERRED COLOUR => ");
            String textColourChoice = changeTextColourChoice.nextLine();
            switch (textColourChoice.toLowerCase()){
                case "red":
                    textColour = ANSI_RED;
                    System.out.println("COLOURS => " + "TEXT: " + String.valueOf(textColour));
                    break;
                case "green":
                    textColour = ANSI_GREEN;
                    System.out.println("COLOURS => " + "TEXT: " + String.valueOf(textColour));
                    break;
                case "yellow":
                    textColour = ANSI_YELLOW;
                    System.out.println("COLOURS => " + "TEXT: " + String.valueOf(textColour));
                    break;
                case "cyan":
                    textColour = ANSI_CYAN;
                    System.out.println("COLOURS => " + "TEXT: " + String.valueOf(textColour));
                    break;
                case "blue":
                    textColour = ANSI_BLUE;
                    System.out.println("COLOURS => " + "TEXT: " + String.valueOf(textColour));
                    break;
                case "purple":
                    textColour = ANSI_PURPLE;
                    System.out.println("COLOURS => " + "TEXT: " + String.valueOf(textColour));
                    break;
                default:
                    System.out.println("Invalid Colour Choice, Switching To WHITE Text Colour [x]");
                    textColour = ANSI_WHITE;
                    setColorMenu();
            }
            setColorMenu();
        }catch (Exception e){
            throw new RuntimeException("Error while setting the text colour", e);
        }
    }

    public static void changeBackgroundColour() throws InterruptedException {
        try {
            Scanner changeBackgroundColourChoice = new Scanner(System.in);
            System.out.println("PREVIOUS MODE => " + "BACKGROUND: " + String.valueOf(backgroundColor));
            System.out.println("AVAILABLE COLOURS => " + "| RED | GREEN | YELLOW | CYAN | BLUE | PURPLE");
            String backgroundColourChoice = changeBackgroundColourChoice.nextLine();
            switch (backgroundColourChoice.toLowerCase()){
                case "red":
                    backgroundColor = ANSI_RED_BACKGROUND;
                    System.out.println("BACKGROUND: " + String.valueOf(backgroundColor));
                    break;
                case "green":
                    backgroundColor = ANSI_GREEN_BACKGROUND;
                    System.out.println("BACKGROUND: " + String.valueOf(backgroundColor));
                    break;
                case "yellow":
                    backgroundColor = ANSI_YELLOW_BACKGROUND;
                    System.out.println("BACKGROUND: " + String.valueOf(backgroundColor));
                    break;
                case "cyan":
                    backgroundColor = ANSI_CYAN_BACKGROUND;
                    System.out.println("BACKGROUND: " + String.valueOf(backgroundColor));
                    break;
                case "blue":
                    backgroundColor = ANSI_BLUE_BACKGROUND;
                    System.out.println("BACKGROUND: " + String.valueOf(backgroundColor));
                    break;
                case "purple":
                    backgroundColor = ANSI_PURPLE_BACKGROUND;
                    System.out.println("BACKGROUND: " + String.valueOf(backgroundColor));
                    break;
                default:
                    System.out.println("Invalid Colour Choice, Switching To BLACK Background Colour [x]");
                    backgroundColor = ANSI_BLACK_BACKGROUND;
                    setColorMenu();
            }
            setColorMenu();
        }catch (Exception e){
            throw new RuntimeException("Error while setting the background colour", e);
        }
    }

    public static void resetColours() throws IOException, URISyntaxException, InterruptedException {
        System.out.println("|=| COLOURS HAVE NOW BEEN RESET TO TERMINAL DEFAULT |=| ");
        System.out.println("PREVIOUS COLOURS => " + "TEXT: " + String.valueOf(textColour) + "BACKGROUND: " + String.valueOf(backgroundColor));
        textColour = ANSI_RESET;
        backgroundColor = ANSI_RESET_BACKGROUND;
        System.out.println("COLOURS => " + "TEXT: " + String.valueOf(textColour) + "BACKGROUND: " + String.valueOf(backgroundColor));
        setColorMenu();
    }



    public static void colourLoadingScreen() throws InterruptedException {
        for(int i = 0; i < 3; i++){
            System.out.print(".");
            try {
                sleep(1000);
            }catch (InterruptedException e){
                throw new InterruptedException("Loading New Colours Failed To Proceed [x] ");
            }
        }
    }

}
