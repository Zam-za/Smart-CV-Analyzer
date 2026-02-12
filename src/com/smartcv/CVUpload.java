package com.smartcv;

//import apachePDFBOX and POI dependencies


import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;


import java.io.*;


public class CVUpload {
    protected static String extractedPDF = "";
    protected static String extractedDOCX = "";
    protected static String extractedTXT = "";
    protected String pdfExtractText;
    protected String docxText;
    protected String txtText;
    protected static String fileName;
    private InputStream inputStream1;

    public String CVUploading(String fileName) throws Exception {

        try {
            if (!extractedPDF.isEmpty() || !extractedDOCX.isEmpty() || !extractedTXT.isEmpty()) {
                ResumeData resumeRecord = new ResumeData();
                if (extractedDOCX != null && !extractedDOCX.isEmpty()) {
                    resumeRecord.setText(extractedDOCX, extractedTXT, extractedPDF);
                    resumeRecord.setDate();
                } else if (extractedTXT != null && !extractedTXT.isEmpty()) {
                    resumeRecord.setText(extractedDOCX, extractedTXT, extractedPDF);
                    resumeRecord.setDate();
                } else if (extractedPDF != null && !extractedPDF.isEmpty()) {
                    resumeRecord.setText(extractedDOCX, extractedTXT, extractedPDF);
                    resumeRecord.setDate();
                }
                storeResumeInDatabase(resumeRecord, CVUpload.fileName);
            } else {
                return "The Resume Failed To Upload To The DataBase (EMPTY)";
            }
        } catch (Exception e) {
            System.out.println("The File Could Not Be Written " + e.getMessage());
        } finally {
            System.out.println("Extraction Process Is Finished");
        }

        return "The Resume Was Successfully Uploaded To The Database";
    }

    public void storeResumeInDatabase(ResumeData resumeRecord, String fileName) throws Exception {
        //store resume details in a file to simulate our database from the PSEUDOCODE
        try (FileWriter resumeWrite = new FileWriter("ResumeRecordStorage.txt", true)){
            if (fileName.toLowerCase().endsWith(".pdf") && extractedPDF != null && !extractedPDF.isEmpty()) {
                resumeWrite.write("EXTRACTED PDF: " + resumeRecord.getText() + "\n");
                resumeWrite.write("EXTRACTED DATE: " + resumeRecord.getDate() + "\n");
                resumeWrite.write("---------------------------------------------\n");
            } else if (fileName.toLowerCase().endsWith(".docx") && extractedDOCX != null && !extractedDOCX.isEmpty()) {
                resumeWrite.write("EXTRACTED DOCX: " + resumeRecord.getText() + "\n");
                resumeWrite.write("EXTRACTED DATE: " + resumeRecord.getDate() + "\n");
                resumeWrite.write("---------------------------------------------\n");
            } else if (fileName.toLowerCase().endsWith(".txt") && extractedTXT != null && !extractedTXT.isEmpty()) {
                resumeWrite.write("EXTRACTED TXT: " + resumeRecord.getText() + "\n");
                resumeWrite.write("EXTRACTED DATE: " + resumeRecord.getDate() + "\n");
                resumeWrite.write("---------------------------------------------\n");
            } else {
                throw new FileNotFoundException("The File Could Not Be Written/File Type Not Supported");
            }
        }catch(Exception e){
            throw new Exception ("The File " + fileName + " Could Not Be Written" + e.getMessage());
        } finally {
            System.out.println("\n Writing Resume Record To File Process Is Finished");
        }
    }


    public String gatherTextFromPDF(InputStream inputStream, String fileName) throws Exception {
        try (PDDocument pdfDocument = PDDocument.load(inputStream)) {
            PDFTextStripper stripper = new PDFTextStripper();
            pdfExtractText = stripper.getText(pdfDocument);
            if (pdfExtractText != null && !pdfExtractText.isEmpty()) {
                setExtractedPDF(pdfExtractText);
            } else {
                throw new FileNotFoundException("The File Could Not Be Written/File Type Not Supported");
            }
        } catch (Exception e) {
            throw new Exception("PDF document could not be loaded", e);
        } finally {
            System.out.println("PDF Document Extraction Process Finished");
        }
        return pdfExtractText;
    }

    public String gatherTextFromDocx(InputStream inputStream, String fileName) throws Exception {
        //create an XWPF document and extrac the details with string builder appending a new line to each text extraction
        try (XWPFDocument xwpfDocument = new XWPFDocument(inputStream)) {
            StringBuilder text = new StringBuilder();
            for (XWPFParagraph paragraph : xwpfDocument.getParagraphs()) {
                text.append(paragraph.getText()).append("\n");
            }
            docxText = text.toString();
            if (docxText != null && !docxText.isEmpty()) {
                setExtractedDOCX(docxText);
            }
        } catch (Exception e) {
            throw new Exception("Word document could not be loaded", e);
        } finally {
            System.out.println("Word document Extraction Process Finished");
        }
        return String.valueOf(docxText);
    }

    public String readTextFromTXT(InputStream inputStream, String fileName) throws Exception {
        StringBuilder textBuilder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String currentLine;
            while ((currentLine = reader.readLine()) != null) {
                textBuilder.append(currentLine).append("\n");
            }
            txtText = textBuilder.toString();
            if (txtText != null && !txtText.isEmpty()) {
                setExtractedTXT(txtText);
            }
        } catch (Exception e) {
            throw new Exception("TXT file could not be loaded", e);
        } finally {
            System.out.println("TXT file Read Process Finished");
        }
        return txtText;
    }

    public String getExtractedPDF(){
        return extractedPDF;
    }

    public String setExtractedPDF(String extractedPDF){
        CVUpload.extractedPDF = extractedPDF;
        return extractedPDF;
    }

    public String setExtractedDOCX(String extractedDOCX){
        CVUpload.extractedDOCX = extractedDOCX;
        return extractedDOCX;
    }

    public String setExtractedTXT(String extractedTXT){
        CVUpload.extractedTXT = extractedTXT;
        return extractedTXT;
    }

    public String getExtractedDOCX(){
        return extractedDOCX;
    }
    public String getExtractedTXT(){
        return extractedTXT;
    }

}