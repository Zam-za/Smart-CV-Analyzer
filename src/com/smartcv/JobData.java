package com.smartcv;

import org.apache.poi.hwpf.usermodel.DateAndTime;

import java.io.*;
import java.security.SecureRandom;
import java.time.LocalDateTime;


public class JobData {
    protected String jobDescription;
    protected LocalDateTime uploadDateStamp;
    private int jobID;
    private String storedJOBID;


    public String handleJobDescription(String description) throws IOException {
        jobDescription = description;
        setJobDescription(description);
        setUploadDateStamp(LocalDateTime.now());
        try {
            jobID = 100000 + SecureRandom.getInstanceStrong().nextInt(900000);
        }catch (Exception e){
            System.out.println("Error Setting Job ID " + e.getMessage());
        }
        try(FileWriter writer = new FileWriter("jobDescriptionDatabase", true)){
            writer.write("JOB DESCRIPTION: " + jobDescription + "\n");
            writer.write("JOB DATE STAMP: " + uploadDateStamp + "\n");
            writer.write("JOB DESCRIPTION ID: " + jobID + "\n");
            writer.write("---------------------------------------\n");
        } catch (IOException e) {
            throw new IOException("The job description data could not be written", e);
        }
        return "Job Description Updated";
    }

    public String getJobFromDatabase(String description) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader("jobDescriptionDatabase"))) {
            String currentLine;
            boolean inJobRecord = false;
            while ((currentLine = br.readLine()) != null) {
                // Check if we're starting a new job record
                if (currentLine.startsWith("JOB DESCRIPTION: ")) {
                    // If we have the job ID, we are inside a current job record
                    inJobRecord = true;
                }

                // If we're in a job record and find the ID line
                if (inJobRecord && currentLine.startsWith("JOB DESCRIPTION ID: ")) {
                    String jobID = currentLine.substring("JOB DESCRIPTION ID: ".length());
                    return jobID;
                }

                // When we reach the separator, we're done with the current record
                if (currentLine.startsWith("---------------------------------------")) {
                    inJobRecord = false;
                }
            }
        } catch (IOException e) {
            throw new IOException("The job description data could not be read", e);
        }
        return null;
    }

    public String getJobTitle(String description) throws IOException {
        try(BufferedReader br = new BufferedReader(new FileReader("jobDescriptionDatabase"))) {
            String currentLine;
            while((currentLine = br.readLine()) != null) {
                if (currentLine.startsWith("Job Title: ")) {
                    return currentLine.substring("Job Title: ".length());
                } else {
                    return "UnTitled Job Description ";
                }
            }
        }
        return null;
    }

    public String getJobDescription(Long jobID) {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }

    public void setUploadDateStamp(LocalDateTime uploadDateStamp) {
        this.uploadDateStamp = LocalDateTime.now();
    }



    public String getStoredJOBID() {
        return storedJOBID;
    }

    public void setStoredJOBID(String storedJOBID) {
        this.storedJOBID = storedJOBID;
    }
}
