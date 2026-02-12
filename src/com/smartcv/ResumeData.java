package com.smartcv;

import java.time.LocalDateTime;

public class ResumeData {
    private String fileName;
    private String pdfText;
    private String docxText;
    private String txtText;
    private LocalDateTime date;
    private Long id;

    public String getText() {
        if (pdfText != null && !pdfText.isEmpty()) {
            return pdfText;
        } else if (docxText != null && !docxText.isEmpty()) {
            return docxText;
        } else if (txtText != null && !txtText.isEmpty()) {
            return txtText;
        }
        return null;
    }

    public void setText(String docxText, String txtText, String pdfText) {
        this.docxText = docxText;
        this.txtText = txtText;
        this.pdfText = pdfText;
    }

    public void setDate() {
        this.date = LocalDateTime.now();
    }

    public LocalDateTime getDate() {
        return date;
    }

}