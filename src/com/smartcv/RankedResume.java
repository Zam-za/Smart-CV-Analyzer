package com.smartcv;
import java.io.*;
import opennlp.tools.namefind.TokenNameFinder;
import opennlp.tools.postag.POSModel;
import opennlp.tools.postag.POSTaggerME;
import opennlp.tools.tokenize.*;
import opennlp.tools.lemmatizer.DictionaryLemmatizer;

import java.util.*;
import static com.smartcv.CVUpload.*;

public class RankedResume {
    private double score;
    ResumeInfo resumeInfo = new ResumeInfo();
    List<String> jobText;
    JobData jobData;
    List<Double> resumeRankingList = new ArrayList<>();  // Simplified to a List

    List<String> resumeSkills;
    {
        try {
            this.resumeSkills = resumeInfo.gatherSkills(extractedTXT, extractedPDF, extractedDOCX, fileName);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    List<String> resumeEducation;
    {
        try {
            this.resumeEducation = resumeInfo.gatherEducation(extractedTXT, extractedPDF, extractedDOCX, fileName);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    List<String> resumeExperience;
    {
        try {
            this.resumeExperience = resumeInfo.gatherExperience(extractedTXT, extractedPDF, extractedDOCX, fileName);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public RankedResume(JobData jobData) {
        this.jobData = jobData;
    }

    public List<Double> matchResumeToJob(Long jobID, JobData jobData) throws IOException {
        try {

            String jobKeywords = preProcessText(jobData.jobDescription);
            jobText = Arrays.asList(jobKeywords.split(" "));

            // Debugging
            System.out.println("Processed Job Text: " + jobText);

            double educationScore = educationScoreMatching(resumeEducation);
            double experienceScore = experienceMatching(resumeExperience);
            double skillsScore = skillsMatching(resumeSkills);

            double resumeScore = calculateMatchingScore(educationScore, skillsScore, experienceScore);
            resumeScore = resumeScore * 100;
            resumeRankingList.add(resumeScore);  // Add to list of scores

            // Sort the rankedList
            selectionSortResumes();

            return resumeRankingList;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public static final Set<String> stopWords = Set.of(
            "i", "me", "my", "myself", "we", "our", "ours", "ourselves", "you", "your", "yours", "yourself", "yourselves",
            "he", "him", "his", "himself", "she", "her", "hers", "herself", "it", "its", "itself", "they", "them", "their",
            "theirs", "themselves", "what", "which", "who", "whom", "this", "that", "these", "those", "am", "is", "are",
            "was", "were", "be", "been", "being", "have", "has", "had", "having", "do", "does", "did", "doing", "a", "an",
            "the", "and", "but", "if", "or", "because", "as", "until", "while", "of", "at", "by", "for", "with", "about",
            "against", "between", "into", "through", "during", "before", "after", "above", "below", "to", "from", "up",
            "down", "in", "out", "on", "off", "over", "under", "again", "further", "then", "once", "here", "there", "when",
            "where", "why", "how", "all", "any", "both", "each", "few", "more", "most", "other", "some", "such", "no",
            "nor", "not", "only", "own", "same", "so", "than", "too", "very", "s", "t", "can", "will", "just", "don",
            "should", "now"
    );

    public static String preProcessText(String text) throws IOException {
        try {
            if (!text.isEmpty()) {
                // Clean the text by making it lowercase and removing non-alphanumeric characters
                text = text.toLowerCase();
                text = text.replaceAll("[^\\sA-Za-z0-9]", "");

                // Tokenize the text
                TokenNameFinder model = null;
                WhitespaceTokenizer tokenizer = WhitespaceTokenizer.INSTANCE;
                String[] tokens = tokenizer.tokenize(text);

                // Remove stop words
                StringBuilder builder = new StringBuilder();
                for (String word : tokens) {
                    if (stopWords.contains(word)) {
                        builder.append(word).append(" ");
                    }
                }
                //trim the text to remove whitespace before and after the cleaned text
                String cleanText = builder.toString().trim();

                // Create tokens from the cleaned text
                String[] cleanTokens = tokenizer.tokenize(cleanText);

                // POS tagging and Lemmatization
                InputStream inputStreamPOS = new FileInputStream("en-pos-maxent.bin");
                POSModel posModel = new POSModel(inputStreamPOS);
                POSTaggerME posTagger = new POSTaggerME(posModel);
                String[] tags = posTagger.tag(cleanTokens);

                // Lemmatize
                InputStream inputStreamLemma = new FileInputStream("en-lemmatizer.dict");
                DictionaryLemmatizer lemmatizer = new DictionaryLemmatizer(inputStreamLemma);
                String[] lemmatizedText = lemmatizer.lemmatize(tags, cleanTokens);

                // Remove any lemmatized words containing "0" (non-lemma)
                ArrayList<String> finalText = new ArrayList<>();
                for (int i = 0; i < lemmatizedText.length; i++) {
                    if (lemmatizedText[i].equals("O")) {
                        finalText.add(cleanTokens[i]);
                    } else {
                        finalText.add(lemmatizedText[i]);
                    }
                }

                inputStreamLemma.close();
                inputStreamPOS.close();

                return String.join(" ", finalText);
            } else {
                System.out.println("Text is empty, please input a description again");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return text;
    }

    public double calculateMatchingScore(double educationScore, double skillsScore, double experienceScore) {
        return (educationScore * 0.2) + (skillsScore * 0.4) + (experienceScore * 0.4);
    }

    public double educationScoreMatching(List<String> resumeEducation) throws IOException {
        try {
            List<String> educationList = new ArrayList<>();
            for (String words : resumeEducation) {
                educationList.addAll(Arrays.asList(words.toLowerCase().split(" ")));
            }

            Set<String> educationWords = new HashSet<>(jobText);

            int numberOfMatches = 0;
            for (String words : educationList) {
                if (educationWords.contains(words.toLowerCase())) {
                    numberOfMatches++;
                }
            }
            return (double) numberOfMatches / educationWords.size();
        }catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public double skillsMatching(List<String> resumeSkills) {
        try {
            List<String> skillWords = new ArrayList<>();
            for (String entry : resumeSkills) {
                skillWords.addAll(Arrays.asList(entry.toLowerCase().split(" ")));
            }

            Set<String> skillsWords = new HashSet<>(jobText);

            int numberOfMatches = 0;
            for (String word : skillWords) {
                if (skillsWords.contains(word)) {
                    numberOfMatches++;
                }
            }
            return (double) numberOfMatches / skillWords.size();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public double experienceMatching(List<String> resumeExperience) {
        List<String> experienceEntryList = new ArrayList<>();
        List<String> jobExtractionText = jobText;

        for (String words : resumeExperience) {
            experienceEntryList.addAll(Arrays.asList(words.toLowerCase().split(" ")));
        }

        Set<String>  experienceWords = new HashSet<>(jobText);


        // Debugging: Print out the data being compared
        System.out.println("Experience Entry List: " + experienceWords);
        System.out.println("Job Text: " + jobExtractionText);

        int score = 0;
        for (String match : experienceWords) {
            if (jobExtractionText.contains(match.toLowerCase())) {
                score++;
            }
        }
        return (double) score / experienceWords.size();
    }

    public void selectionSortResumes() {
       //selection sort to rank our resumes
        for (int i = 0; i < resumeRankingList.size() - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < resumeRankingList.size(); j++) {
                if (resumeRankingList.get(minIndex) < resumeRankingList.get(j)) {
                    minIndex = j;
                }
            }
            double temp = resumeRankingList.get(i);
            resumeRankingList.set(i, resumeRankingList.get(minIndex));
            resumeRankingList.set(minIndex, temp);
        }
    }
}
