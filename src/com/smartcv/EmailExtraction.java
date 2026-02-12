package com.smartcv;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import static com.smartcv.CVUpload.fileName;

public class EmailExtraction {
    public static String gatherEmail (String extractedTXT, String extractedPDF, String extractedDOCX) throws IOException {
        try{
            if (fileName.toLowerCase().endsWith(".pdf")) {
                System.out.println("Gathering Email From " + fileName);
                //compile a regex search for A-Z(a-z) letters and 0-9 numbers including all _%+- special character BEFORE the @ then include the same sequence however
                //only include a - special character, then after include a LITERAL value of . and characters A-Z(a-z) with a specified range of 2 to 6
                //SOURCE OF INFORMATION - (https://stackoverflow.com/questions/8204680/java-regex-email)
                Pattern pattern = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,8}");
                Matcher emailMatcher = pattern.matcher(extractedPDF);
                //create boolean and if the email was found return the previous matched operation non-contiguously
                boolean emailFound = emailMatcher.find();
                if (emailFound) {
                    return emailMatcher.group();
                }
            }
            if (fileName.toLowerCase().endsWith(".docx")) {
                System.out.println("Gathering Email From " + fileName);
                Pattern pattern = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,8}");
                Matcher emailMatcher = pattern.matcher(extractedDOCX);
                //true or false statement to see if email was found
                boolean emailFound = emailMatcher.find();
                if (emailFound) {
                    //return the matched subsequence given by the previous matched operation, this does NOT need to be contiguous
                    return emailMatcher.group();
                }
            }
            if (fileName.toLowerCase().endsWith(".txt")) {
                System.out.println("Gathering Email From " + fileName);
                Pattern pattern = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,8}");
                Matcher emailMatcher = pattern.matcher(extractedTXT);
                boolean emailFound = emailMatcher.find();
                if (emailFound) {
                    return emailMatcher.group();
                }
            } //create exception that handles regex matching
        } catch (PatternSyntaxException e) {
            throw new IOException("Could Not Match Email Details", e);
        }
        return "No Email Was Found In " + fileName;
    }
}
