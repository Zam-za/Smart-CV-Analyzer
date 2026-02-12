package com.smartcv;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.text.DateFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

import static java.lang.Thread.sleep;

public class MenuScreen {
    CVUpload upload = new CVUpload();
    ResumeInfo resumeInfo = new ResumeInfo();
    JobData jobData = new JobData();
    List<String> candidateRanks = new ArrayList<>();
    List<String> candidateNames = new ArrayList<>();
    String resumeText;
    Scanner jobDescriptionUpload = new Scanner(System.in);

    String descriptiveText = "||-A smart CV Analysis Software and API to Upload Resumes, Match Portfolios to Up-listings and find the right candidate for your Job-||";
    String detailedIntro = " ->How Does It Work <-";
    String detailedDescription = "This application is formulated using a 1.0 range formula that takes into account CV skills, education and experience to find\n" +
            "fantastic candidates, all extraction tools clean the text from PDFs, DOCXs and TXTs using dependencies from 3rd parties and text is cleaned with binary\n" +
            "files before its usage, use at your own discrepancy";

    public void mainAppScreen() throws Exception{
        //CREATE MENU LOGIC
        Scanner menuChoice = new Scanner(System.in);
        System.out.println("|-|\033[3mWelcome To The Recruiter Dashboard\033[0m|-|");
        System.out.println("=> \033[3mResume Upload\033[0m");
        System.out.println("=> \033[3mResume Rank Analysis\033[0m");
        System.out.println("=> \033[3mJob Up-Listing\033[0m");
        System.out.println("=> \033[3mCurrent Applicants\033[0m");
        System.out.println("EXIT PROGRAM ? => ");
        int choice = menuChoice.nextInt();
        //OUR MENU SWITCH CASE STATEMENT
        while (choice <= 5 || choice > 1){
            switch (choice) {
                case 1:
                    resumeUpload();
                    break;
                case 2:
                    if (CVUpload.fileName == null){
                        break;
                    } else {
                        RankedResume rankedResume = new RankedResume(jobData);
                        getResumeRank(rankedResume);
                        displaycandidateranks();
                    }
                    break;
                case 3:
                    uploadJob();
                    break;
                case 4:
                    displayRanks();
                    break;
                case 5:
                    System.out.print("EXITING PROGRAM");
                    printLoadingScreen();
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid Choice Please Select From The Menu (1=>5)");
                    break;
            }
        }
    }

    public String resumeUpload() throws Exception {
        Scanner fileChoice = new Scanner(System.in);
        //allow the user to input a file path and read this file path
        System.out.println("|-|\033[3mResume Upload\033[0m|-|");
        System.out.println("=> \033[3mUpload Below The Resume Of Choice\033[0m");
        System.out.println("=> \033[3mNOTE: We Only Accept PDF, DOCX and TXT File Formats\033[0m");
        System.out.println("ENTER YOUR FILE PATH: ");
        String filePath = fileChoice.nextLine();

        //if the users file ends with a specific extension then continue with the file gathering logic
        if (filePath.endsWith(".pdf") || filePath.endsWith(".docx") || filePath.endsWith(".txt")) {
            File userFilePath = new File(filePath);
            CVUpload.fileName = userFilePath.getName();
            //get the file path and the filename
            System.out.println("UPLOADED PATH: " + userFilePath.getAbsolutePath());
            System.out.println("UPLOADED FILE: " + CVUpload.fileName);
            printLoadingScreen();
            if (CVUpload.fileName.endsWith(".docx")) {
                //create a file stream and extract the details and do the same for each other file extension
                try(InputStream docxStream = new FileInputStream(userFilePath.getAbsolutePath())) {
                    CVUpload.extractedDOCX = upload.gatherTextFromDocx(docxStream, CVUpload.fileName);
                    System.out.println("GATHERING TEXT");
                    printLoadingScreen();
                    this.upload.CVUploading(CVUpload.fileName);
                    System.out.println("\nEXTRACTING DETAILS");
                    printLoadingScreen();
                    System.out.println("\nDETAIL EXTRACTION COMPLETED");
                    mainAppScreen();
                    return CVUpload.extractedDOCX;
                }
            } else if (CVUpload.fileName.endsWith(".txt")) {
                try(InputStream txtStream = new FileInputStream(userFilePath.getAbsolutePath())) {
                    CVUpload.extractedTXT = upload.readTextFromTXT(txtStream, CVUpload.fileName);
                    System.out.println("GATHERING TEXT");
                    printLoadingScreen();
                    this.upload.CVUploading(CVUpload.fileName);
                    System.out.println("EXTRACTING DETAILS");
                    printLoadingScreen();
                    System.out.println("DETAIL EXTRACTION COMPLETED");
                    mainAppScreen();
                    return CVUpload.extractedTXT;
                }
            } else if (CVUpload.fileName.endsWith(".pdf")) {
                try(InputStream pdfStream = new FileInputStream(userFilePath.getAbsolutePath())) {
                    CVUpload.extractedPDF = upload.gatherTextFromPDF(pdfStream, CVUpload.fileName);
                    System.out.println("GATHERING TEXT");
                    printLoadingScreen();
                    this.upload.CVUploading(CVUpload.fileName);
                    System.out.println("EXTRACTING DETAILS");
                    printLoadingScreen();
                    System.out.println("DETAIL EXTRACTION COMPLETED");
                    mainAppScreen();
                    return CVUpload.extractedPDF;
                }
            }
        } else {
            System.out.println("UPLOADED FILE NOT SUPPORTED");
            System.out.println("UPLOAD A PDF, TXT OR DOCX FILE => ");
        }
        return "We Could Not Gather Any Text From Your Uploaded CV File <=>";
    }

    public void getResumeRank(RankedResume rankedResume) throws Exception {
        System.out.println("|-|\033[3mResume Rank Analysis\033[0m|-|");
        System.out.print("ANALYZING RESUME INFORMATION");
        printLoadingScreen();
        System.out.print("\n");
        if(CVUpload.extractedDOCX == null && CVUpload.extractedTXT == null && CVUpload.extractedPDF == null) {
            System.out.println("Unfortunately We Could Not Find Any Resume Records [x]");
            System.out.println("Attempt To Upload A File Before Analysis => ");
        } else {
            resumeInfo.extractResumeInfo(CVUpload.extractedTXT, CVUpload.extractedPDF, CVUpload.extractedDOCX);
            System.out.println("ANALYSIS SUCCESSFUL");
            System.out.print("ATTEMPTING TO FIND JOB DESCRIPTION ");
            printLoadingScreen();
            System.out.print("\n");
            if (jobData.jobDescription != null) {
                // First, load the job ID from the database using the job description
                String storedJOBID = jobData.getJobFromDatabase(jobData.jobDescription);

                if (storedJOBID != null) {
                    System.out.println("A Job Description Was Found Under The ID => " + storedJOBID);
                    // Store the ID in the jobData object
                    jobData.setStoredJOBID(storedJOBID);
                    // Now we can safely use the stored job ID
                    jobData.getJobFromDatabase(storedJOBID);
                    rankedResume.matchResumeToJob(Long.valueOf(storedJOBID), jobData);
                } else {
                    System.out.println("Could not retrieve job ID for the current job description.");
                    mainAppScreen();
                }
            } else {
                System.out.println("A Job Description Was Not Found");
                System.out.println("Create A Job Description Before Attempting To Match A Job To One [x]");
                mainAppScreen();
            }
        }
    }


    public void uploadJob() throws Exception{
        jobData = new JobData();
        System.out.println("|-|\033[3mJob Up-Listing\033[0m|-|");
        System.out.println("Please Enter A Job Description");
        System.out.println("ENTER JOB DESCRIPTION => NOTE: Please Enter Stop At The End Of Your Job \n" + "To Begin Analysis");
        StringBuilder jobDescription = new StringBuilder();
        String line;


        while (true) {
            line = jobDescriptionUpload.nextLine();

            if (line.equalsIgnoreCase("STOP")) {
                break;  // Stop reading input when the user types "STOP"
            }

            jobDescription.append(line).append("\n");
        }
        this.jobData.jobDescription = jobDescription.toString();
        System.out.print("READING JOB DESCRIPTION");
        printLoadingScreen();
        if(this.jobData.jobDescription == null){
            System.out.println("Please Enter A Job Description [x] ");
        } else {
            this.jobData.handleJobDescription(this.jobData.jobDescription);
            System.out.println("JOB UPLOAD WAS SUCCESSFUL");
            System.out.println("Job Up-Listing Date => " + DateFormat.getDateInstance().format(new Date()));
            printLoadingScreen();
            mainAppScreen();
        }
    }

    public void displaycandidateranks() throws Exception {
        System.out.println("|-|\033[3mCandidate Rankings\033[0m|-|");

        if (CVUpload.fileName == null || jobData.jobDescription == null) {
            System.out.println("No candidates have been analyzed yet. Please upload resumes and job descriptions first.");
            mainAppScreen();
            return;
        }

        try {
            RankedResume rankedResume = new RankedResume(jobData);

            // Get the stored job ID
            String storedJOBID = jobData.getStoredJOBID();
            if (storedJOBID == null) {
                System.out.println("No job has been selected for ranking candidates.");
                System.out.println("Please upload a job description first.");
                printLoadingScreen();
                mainAppScreen();
                return;
            }

            // Get ranking list
            System.out.print("CALCULATING CANDIDATE RANKING");
            printLoadingScreen();
            System.out.println("\n");

            List<Double> resumeRankingList = rankedResume.matchResumeToJob(
                    Long.valueOf(storedJOBID), jobData);

            if (resumeRankingList == null || resumeRankingList.isEmpty()) {
                System.out.println("No candidates matched with the current job description.");
                System.out.println("Try uploading a different resume or job description.");
                printLoadingScreen();
                mainAppScreen();
                return;
            }

            // Display ranking results with better formatting
            System.out.println("\n===============================================");
            System.out.println("           CANDIDATE RANKING RESULTS           ");
            System.out.println("===============================================");
            System.out.println("Job ID: " + storedJOBID);
            System.out.println("Job Title: " + jobData.getJobTitle(jobData.jobDescription));
            System.out.println("Resume Analyzed: " + CVUpload.fileName);
            System.out.println("Analysis Date: " + DateFormat.getDateInstance().format(new Date()));
            System.out.println("-----------------------------------------------");

            // Calculate scores
            double educationScore = rankedResume.educationScoreMatching(rankedResume.resumeEducation);
            double skillsScore = rankedResume.skillsMatching(rankedResume.resumeSkills);
            double experienceScore = rankedResume.experienceMatching(rankedResume.resumeExperience);

            double totalScore = rankedResume.calculateMatchingScore(educationScore, skillsScore, experienceScore);
            double matchPercentage = (totalScore / 1.0) * 100;

            System.out.println("\nSCORE BREAKDOWN:");
            System.out.println("-----------------------------------------------");
            //format the scores and show the user their cv extraction results in the form of a .2 float
            System.out.println("Education Match:  " + String.format("%.2f", educationScore) + " (Weight: 20%)");
            System.out.println("Skills Match:     " + String.format("%.2f", skillsScore) + " (Weight: 40%)");
            System.out.println("Experience Match: " + String.format("%.2f", experienceScore) + " (Weight: 40%)");
            System.out.println("Extracted skills: " + resumeInfo.skillsList);
            System.out.println("Extracted education: " + rankedResume.resumeEducation);
            System.out.println("Extracted experience: " + rankedResume.resumeExperience);
            System.out.println("-----------------------------------------------");
            System.out.println("OVERALL MATCH SCORE: " + String.format("%.2f", totalScore));
            candidateRanks.add(String.valueOf(totalScore));
            candidateNames.add(storedJOBID);
            // Display match percentage with color coding based on the score
            String matchColor;
            if (matchPercentage >= 80) {
                matchColor = "\033[32m"; // Green for excellent match
            } else if (matchPercentage >= 60) {
                matchColor = "\033[33m"; // Yellow for good match
            } else {
                matchColor = "\033[31m"; // Red for poor match
            }

            System.out.println("MATCH PERCENTAGE: " + matchColor + String.format("%.1f" + "%%", matchPercentage) + "\033[0m");

            // Add rating based on percentage
            String rating;
            if (matchPercentage >= 80) {
                rating = "Excellent Match - Highly Recommended Candidate";
            } else if (matchPercentage >= 60) {
                rating = "Good Match - Recommended for Interview";
            } else if (matchPercentage >= 40) {
                rating = "Fair Match - Consider for Second Round";
            } else {
                rating = "Poor Match - Not Recommended for This Position";
            }

            System.out.println("RECOMMENDATION: " + rating);

            // Display matching keywords with better formatting
            System.out.println("\n-----------------------------------------------");
            System.out.println("MATCHING SKILLS:");
            System.out.println("-----------------------------------------------");
            List<String> matchedSkills = new ArrayList<>();
            for (String skill : rankedResume.resumeInfo.skillsList) {
                if (jobData.getJobDescription(Long.valueOf(storedJOBID)).toLowerCase().contains(skill.toLowerCase())) {
                    matchedSkills.add(skill);
                }
            }

            if (matchedSkills.isEmpty()) {
                System.out.println("No direct skill matches found.");
            } else {
                for (String skill : matchedSkills) {
                    System.out.println("✓ " + skill);
                }
            }

            // Display missing important skills
            System.out.println("\n-----------------------------------------------");
            System.out.println("MISSING SKILLS (RECOMMENDED):");
            System.out.println("-----------------------------------------------");

            //create an Array of job skills and loop through it, if skills that are not present are located in the matchedSkills then display it
            String[] commonJobSkills = {"Java", "Python", "JavaScript", "SQL", "C++", "React", "Angular",
                    "Node.js", "Leadership", "Teamwork", "Problem Solving"};
            boolean foundMissingSkills = false;

            for (String skill : commonJobSkills) {
                if (jobData.getJobDescription(Long.valueOf(storedJOBID)).toLowerCase().contains(skill.toLowerCase()) &&
                        !matchedSkills.contains(skill)) {
                    System.out.println("! " + skill);
                    foundMissingSkills = true;
                }
            }

            if (!foundMissingSkills) {
                System.out.println("No critical missing skills identified.");
            }

            // Add candidate to applicants list
            System.out.println("\n-----------------------------------------------");
            System.out.println("Candidate has been added to the applicants list.");
            System.out.println("-----------------------------------------------");

            System.out.println("\nPress Enter to return to the main menu...");
            new Scanner(System.in).nextLine();
            mainAppScreen();

        } catch (Exception e) {
            System.out.println("An error occurred while displaying candidate ranks: " + e.getMessage());
            e.printStackTrace();
            System.out.println("\nPress Enter to return to the main menu...");
            new Scanner(System.in).nextLine();
            mainAppScreen();
        }
    }

    public void displayRanks() throws Exception {
        List<String> sortedNames = new ArrayList<>(candidateNames);
        List<String> sortedRanks = new ArrayList<>(candidateRanks);

        System.out.println("|-|RANKINGS|-|");

        for (int i = 0; i < sortedRanks.size() - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < sortedRanks.size(); j++) {
                if (sortedRanks.get(minIndex).compareTo(sortedRanks.get(j)) > 0) {
                    minIndex = j;
                }
            }

            String tempName = sortedNames.get(i);
            sortedNames.set(i, sortedNames.get(minIndex));
            sortedNames.set(minIndex, tempName);

            String tempRank = sortedRanks.get(i);
            sortedRanks.set(i, sortedRanks.get(minIndex));
            sortedRanks.set(minIndex, tempRank);
        }
        System.out.println("CANDIDATE NAMES: " + sortedNames);
        System.out.println("CANDIDATE RANKS: " + sortedRanks);
        mainAppScreen();
    }

    public static void printLoadingScreen() {
        for (int i = 0; i < 3; i++) {
            System.out.print(".");
            try {
                sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
