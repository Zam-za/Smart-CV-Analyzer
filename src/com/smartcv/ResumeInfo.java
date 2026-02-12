package com.smartcv;
import java.io.*;


import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import static com.smartcv.CVUpload.fileName;



public class ResumeInfo {
    //create arraylists
    protected List<String> skillsList = new ArrayList<>();
    protected List<String> workExperienceEntryList = new ArrayList<>();
    protected List<String> educationEntryList = new ArrayList<>();
    //create file initialization

    public ResumeInfo extractResumeInfo(String extractedTXT, String extractedPDF, String extractedDOCX) throws IOException { //implement try catch block once gather name text and email are done
        NameExtraction.gatherName(extractedTXT, extractedPDF, extractedDOCX);
        EmailExtraction.gatherEmail(extractedTXT, extractedPDF, extractedDOCX);
        PhoneExtraction.gatherPhone(extractedTXT, extractedPDF, extractedDOCX);
        gatherSkills(extractedTXT, extractedPDF, extractedDOCX, fileName);
        gatherExperience(extractedTXT, extractedPDF, extractedDOCX, fileName);
        gatherEducation(extractedTXT, extractedPDF, extractedDOCX, fileName);
        return new ResumeInfo();
    }

    public List<String> gatherSkills(String extractedTXT, String extractedPDF, String extractedDOCX, String fileName) throws IOException {
        //create a 2D array with [2][1] (R) and (C)  and split them into two different parts
        String[][] cvSkillsList = {
                {"Python", "Java", "C++", "JavaScript","C#", "SQL", "Ruby", "PHP", "HTML", "CSS", "React", "Angular", "Node.js", "Git", "Docker", "APIs", "Data Structures", "Machine Learning"},
                {"Leadership", "Teamwork", "Punctuality", "Data Analysis", "Multitasking", "Problem Solving", "Organisation", "Time management", "Self aware", "Motivation", "Constructive", "Punctual", "Flexible", "Analytical skills", "Compiling", "Database design", "Customer service"}
        };
        //the first row being programming skills and the second being personal skills this will be the basis for our algorithm
        String[] programmingSkills = cvSkillsList[0];
        String[] personalSkills = cvSkillsList[1];
        try {
        if (fileName.toLowerCase().endsWith(".pdf")) {
            for (String progSkill : programmingSkills) {
                if (extractedPDF.contains(progSkill)) {
                    if (!skillsList.contains(progSkill)) {
                        skillsList.add(progSkill);
                    }
                }
            }

            for (String personalSkill : personalSkills) {
                if (extractedPDF.contains(personalSkill)) {
                    if (!skillsList.contains(personalSkill)) {
                        skillsList.add(personalSkill);
                    }
                }
            }
            return skillsList;
        }

            if (fileName.toLowerCase().endsWith(".docx")) {
                for (String progSkill : programmingSkills) {
                    if (extractedDOCX.contains(progSkill)) {
                        if (!skillsList.contains(progSkill)) {
                            skillsList.add(progSkill);
                        }
                    }
                }

                for (String personalSkill : personalSkills) {
                    if (extractedDOCX.contains(personalSkill)) {
                        if (!skillsList.contains(personalSkill)) {
                            skillsList.add(personalSkill);
                        }
                    }
                }
                return skillsList;
            }

            if (fileName.toLowerCase().endsWith(".txt")) {
                for (String progSkill : programmingSkills) {
                    if (extractedTXT.contains(progSkill)) {
                        if (!skillsList.contains(progSkill)) {
                            skillsList.add(progSkill);
                        }
                    }
                }
                for (String personalSkill : personalSkills) {
                    if (extractedPDF.contains(personalSkill)) {
                        if (!skillsList.contains(personalSkill)) {
                            skillsList.add(personalSkill);
                        }
                    }
                }
                return skillsList;
            }

        return skillsList;

    } catch (PatternSyntaxException e) {
        throw new IOException("Could Not Match Skills Entry", e);
        }
    }

    public List<String> gatherEducation(String extractedTXT, String extractedPDF, String extractedDOCX, String fileName) throws IOException {
        List<String> educationEntryList = new ArrayList<>();
        //gather the text based off our file extensions
        String textToProcess = getTextBasedOnFileType(extractedTXT, extractedPDF, extractedDOCX, fileName);

        // Search for education using these two Arrays
        String[] eduHeaders = {"EDUCATION", "ACADEMIC BACKGROUND", "QUALIFICATIONS"};
        String[] nextHeaders = {"EXPERIENCE", "SKILLS", "CERTIFICATIONS", "REFERENCES"};

        // Find education section in the text
        int eduStart = findSectionStart(textToProcess, eduHeaders);
        int eduEnd = findSectionEnd(textToProcess, nextHeaders, eduStart);
        //if a start and ending are located (i.e., not a negative index) then process the text with the substrings of the start index and end index
        //call this the education section here
        if (eduStart != -1 && eduEnd != -1) {
            String educationSection = textToProcess.substring(eduStart, eduEnd);
            educationEntryList.add("EDUCATION SECTION - " + educationSection);
        } else {
            // Fallback: Search for degree names in the event that we could not find any concrete education section
            String[] degrees = {"Bachelor", "Master", "PhD", "BSc", "MSc", "MBA"};
            for (String degree : degrees) {
                //if the text contains a degree
                if (textToProcess.contains(degree)) {
                    //create the index and get the index of where the degree was found
                    int index = textToProcess.indexOf(degree);
                    //call the start index which is the index position minus 20 to try find the positions before the keyword, we use math.max here
                    //to call the ceiling of where our index starts
                    int start = Math.max(0, index - 20);
                    //call the end index which is the text length and index plus 60 to find the position after the keyword, we use math.min to also
                    //find the index ending
                    //call that field degree if its found
                    int end = Math.min(textToProcess.length(), index + 60);
                    String context = textToProcess.substring(start, end);
                    educationEntryList.add("DEGREE - " + context);
                    break;
                }
            }
        }

        return educationEntryList;
    }

    public List<String> gatherExperience(String extractedTXT, String extractedPDF, String extractedDOCX, String fileName) throws IOException {
        List<String> workExperienceEntryList = new ArrayList<>();
        String textToProcess = getTextBasedOnFileType(extractedTXT, extractedPDF, extractedDOCX, fileName);

        String[] expHeaders = {"EXPERIENCE", "WORK EXPERIENCE", "PROFESSIONAL EXPERIENCE", "EMPLOYMENT HISTORY"};
        String[] nextHeaders = {"EDUCATION", "SKILLS", "CERTIFICATIONS", "REFERENCES"};

        int expStart = findSectionStart(textToProcess, expHeaders);
        int expEnd = findSectionEnd(textToProcess, nextHeaders, expStart);

        if (expStart != -1 && expEnd != -1) {
            String experienceSection = textToProcess.substring(expStart, expEnd);
            workExperienceEntryList.add("EXPERIENCE SECTION - " + experienceSection);
        } else {
            String[] jobTitles = {"Developer", "Engineer", "Manager", "Analyst", "Director"};
            for (String title : jobTitles) {
                if (textToProcess.contains(title)) {
                    int index = textToProcess.indexOf(title);
                    int start = Math.max(0, index - 20);
                    int end = Math.min(textToProcess.length(), index + 60);
                    String context = textToProcess.substring(start, end);
                    workExperienceEntryList.add("JOB ROLE - " + context);
                    break;
                }
            }
        }

        return workExperienceEntryList;
    }

    // method to get text based on file type which is similar to the getText we have in another class but we initialize another here to return the extracted
    //text
    private String getTextBasedOnFileType(String extractedTXT, String extractedPDF, String extractedDOCX, String fileName) {
        if (fileName.toLowerCase().endsWith(".pdf")) {
            return extractedPDF;
        } else if (fileName.toLowerCase().endsWith(".docx")) {
            return extractedDOCX;
        } else {
            return extractedTXT;
        }
    }

    // method to find section start based on headers which takes the index of the head and if it is greater than 0 i.e., found return that index and call it the start
    private int findSectionStart(String text, String[] headers) {
        for (String header : headers) {
            int index = text.toUpperCase().indexOf(header);
            if (index >= 0) {
                return index;
            }
        }
        return -1;
    }

    // method to find the end section which takes our text length and calls the index of the header and start and if that index is greater than 0 or less than the ending
    //area of the text, i.e., EOF then call that the end of our section
    private int findSectionEnd(String text, String[] nextHeaders, int start) {
        int sectionEnd = text.length();
        for (String header : nextHeaders) {
            int index = text.toUpperCase().indexOf(header, start);
            if (index >= 0 && index < sectionEnd) {
                sectionEnd = index;
            }
        }
        return sectionEnd;
    }


     public void seteducationEntryList(List<String> educationEntryList) {
        this.educationEntryList = educationEntryList;
     }
     public void setExperiencesList(List<String> workExperienceEntryList) {
       this.workExperienceEntryList = workExperienceEntryList;
     }
}

