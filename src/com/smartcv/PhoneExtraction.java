package com.smartcv;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import static com.smartcv.CVUpload.fileName;

public class PhoneExtraction {
    public static String gatherPhone (String extractedTXT, String extractedPDF, String extractedDOCX) throws IOException {
        try {
            if (fileName.endsWith(".pdf")) {
                System.out.println("Gathering Phone From " + fileName);
                //create phone compiler that takes a country code using the slash literal + and then 1 to 3 digits with a space or no space option
                //then it takes 10 mandatory digits with or without (), whitespaces hyphens or no spaces
                Pattern pattern = Pattern.compile("(\\+\\d{1,3}( )?)?((\\(\\d{3,5}\\))|\\d{3,5})[- .]?\\d{3,5}[- .]?\\d{4}$");
                Matcher phoneMatcher = pattern.matcher(extractedPDF);
                //true or false statement to see if phone number was found
                boolean phoneFound = phoneMatcher.find();
                if (phoneFound) {
                    return phoneMatcher.group();
                }
            }
            if (fileName.toLowerCase().endsWith(".docx")) {
                System.out.println("Gathering Phone From " + fileName);
                Pattern pattern = Pattern.compile("(\\+\\d{1,3}( )?)?((\\(\\d{3,5}\\))|\\d{3,5})[- .]?\\d{3,5}[- .]?\\d{4}$");
                Matcher phoneMatcher = pattern.matcher(extractedDOCX);
                boolean phoneFound = phoneMatcher.find();
                if (phoneFound) {
                    return phoneMatcher.group();
                }
            }
            if (fileName.toLowerCase().endsWith(".txt")) {
                System.out.println("Gathering Phone From " + fileName);
                Pattern pattern = Pattern.compile("(\\+\\d{1,3}( )?)?((\\(\\d{3,5}\\))|\\d{3,5})[- .]?\\d{3,5}[- .]?\\d{4}$");
                Matcher phoneMatcher = pattern.matcher(extractedTXT);
                boolean phoneFound = phoneMatcher.find();
                if (phoneFound) {
                    return phoneMatcher.group();
                }
            } //catch exception that handles errors with regex matching
        } catch (PatternSyntaxException e) {
            throw new IOException("Could Not Match Phone Details", e);
        }
        return "No Phone Number Was Found In " + fileName;
    }
}
