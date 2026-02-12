package com.smartcv;

import java.awt.*;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Scanner;

public class AboutUs {

    Scanner urlChoice = new Scanner(System.in);

    public void aboutUsSection() throws IOException, URISyntaxException, MalformedURLException {
        String aboutUsTitle = "|-|\033[3mABOUT ATMZ AND TRACK GENESIS\033[0m|-|";
        String aboutUsText = "ATMZ (ATOMS) is a small collective group of programmers, that aim to collaborate with TrackGenesis to provide a designed " +
                "SmartCV Analyzer application, TrackGenesis being a predominantly BlockChain company, that also has focuses in AR/VR/SE. ";
        System.out.println(aboutUsTitle);
        String aboutUsTG = "\033[3mABOUT @TRACK GENESIS\033[0m => [A]";
        String aboutUsAT = "\033[3mABOUT @ATMZ\033[0m => [B]";
        System.out.println(aboutUsTG);
        System.out.println(aboutUsAT);
        String exitAboutUs = "\033[3mEXIT\033[0m => [C]";
        System.out.println(exitAboutUs);
        String optionArea = "\033[3mSELECT AN OPTION\033[0m => ";
        System.out.print(optionArea);
        String urlSelection = urlChoice.nextLine().toLowerCase();

        final URI aboutTG = URI.create("http://www.trackgenesis.com");
        if (Desktop.isDesktopSupported()) {
            if (urlSelection.equals("a")) {
                Desktop.getDesktop().browse(aboutTG);
            } else if (urlSelection.equals("b")) {
                System.out.println(aboutUsText);
                aboutUsSection();
            } else if (urlSelection.equals("c")) {
                MainApplicationSetup.mainMenuScreen();
                aboutUsSection();
            } else {
                System.out.println("Invalid Input Selection ");
                System.out.println("Try Again [x]");
                MainApplicationSetup.mainMenuScreen();
            }
        }
      }
    }
