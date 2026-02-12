package com.smartcv;

import opennlp.tools.namefind.NameFinderME;
import opennlp.tools.namefind.TokenNameFinderModel;
import opennlp.tools.tokenize.WhitespaceTokenizer;
import opennlp.tools.util.InvalidFormatException;
import opennlp.tools.util.Span;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

import static com.smartcv.CVUpload.fileName;

public class NameExtraction {
    public static String gatherName(String extractedTXT, String extractedPDF, String extractedDOCX ) throws IOException {
        String outputText = "";
        //create our tokennamefindermodel
        TokenNameFinderModel model = null;
        //use a whitespace tokenizer and use the INSTANCE object to create an instance of the tokenizer
        WhitespaceTokenizer tokenizer = WhitespaceTokenizer.INSTANCE;
        try {
            if (fileName.toLowerCase().endsWith(".pdf")) {
                System.out.println("PDF file " + fileName + " found");
                //create an inputstream that takes the input of the binary file from OPENNLP to extract named entities
                InputStream inputStreamPDF = new FileInputStream("en-ner-person.bin");
                //used the TokenNamedFinderModel and create a new NameFinderModel from the inputstream of en-ner-person.bin which is converted from binary to an actual namefinding model
                model = new TokenNameFinderModel(inputStreamPDF);
                //create a namefinder that uses Maximum Entropy to reduce uncertainty in named entity extraction and pass in the TokenNameFinderModel
                NameFinderME nameFinder = new NameFinderME(model);
                //create a string array called pdfTokens and use the whitespace tokenizer model and tokenize the extractedPDF content
                String[] pdfTokens = tokenizer.tokenize(CVUpload.extractedPDF);
                //create an array of Span to collect named entities in the text and use the NameFinder model we used from en-ner-person.bin and extract NERs from the extracted whiteSpaced PDFdocument
                Span[] pdfNameSpan = nameFinder.find(pdfTokens);

                for (Span pdfToken : pdfNameSpan) {
                    System.out.println(pdfToken.toString() + " " +pdfTokens[pdfToken.getStart()] + " " +pdfTokens[pdfToken.getEnd()]);
                }
                inputStreamPDF.close();
            } else if (fileName.toLowerCase().endsWith(".docx")) {
                System.out.println("Docx file " + fileName + " found");
                //create an inputstream that takes the input of the binary file from OPENNLP to extract named entities
                InputStream inputStreamDOCX = new FileInputStream("en-ner-person.bin");
                //used the TokenNamedFinderModel and create a new NameFinderModel from the inputstream of en-ner-person.bin which is converted from binary to an actual namefinding model
                model = new TokenNameFinderModel(inputStreamDOCX);
                //create a namefinder that uses Maximum Entropy to reduce uncertainty in named entity extraction and pass in the TokenNameFinderModel
                NameFinderME nameFinder = new NameFinderME(model);
                //create a string array called pdfTokens and use the whitespace tokenizer model and tokenize the extractedPDF content
                String[] docxTokens = tokenizer.tokenize(CVUpload.extractedDOCX);
                //create an array of Span to collect named entities in the text and use the NameFinder model we used from en-ner-person.bin and extract NERs from the extracted whiteSpaced PDFdocument
                Span[] docxnameSpan = nameFinder.find(docxTokens);

                for (Span docxToken : docxnameSpan) {
                    System.out.println(docxToken.toString() + " " +docxTokens[docxToken.getStart()] + " " +docxTokens[docxToken.getEnd()]);
                }
                inputStreamDOCX.close();
            } else if (fileName.toLowerCase().endsWith(".txt")) {
                System.out.println("TXT file " + fileName + " found");
                //create an inputstream that takes the input of the binary file from OPENNLP to extract named entities
                InputStream inputStreamTXT = new FileInputStream("en-ner-person.bin");
                //used the TokenNamedFinderModel and create a new NameFinderModel from the inputstream of en-ner-person.bin which is converted from binary to an actual namefinding model
                model = new TokenNameFinderModel(inputStreamTXT);
                //create a namefinder that uses Maximum Entropy to reduce uncertainty in named entity extraction and pass in the TokenNameFinderModel
                NameFinderME nameFinder = new NameFinderME(model);
                //create a string array called pdfTokens and use the whitespace tokenizer model and tokenize the extractedPDF content
                String[] txtTokens = tokenizer.tokenize(CVUpload.extractedTXT);
                //create an array of Span to collect named entities in the text and use the NameFinder model we used from en-ner-person.bin and extract NERs from the extracted whiteSpaced PDFdocument
                Span[] txtNameSpan = nameFinder.find(txtTokens);

                for (Span txtToken : txtNameSpan) {
                    System.out.println(txtToken.toString() + " " +txtTokens[txtToken.getStart()] + " " +txtTokens[txtToken.getEnd()]);
                }
                inputStreamTXT.close();
            }
        } catch (InvalidFormatException e) {
            //catch the invalid format if the file format was not accepted
            throw new InvalidFormatException("The file format inputted was unfortunately not accepted");
        } catch (IOException e) {
            //catch an input and output exception when tokenizing the file
            throw new IOException("IOException while tokenizing file " + fileName);
        }
        //clean up
        return "cv not found";

    }
}
