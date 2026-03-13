import java.io.*;
import java.nio.file.*;
import java.util.*;

class Document {
    String name;
    Set<String> nGrams;

    public Document(String name) {
        this.name = name;
        this.nGrams = new HashSet<>();
    }
}

public class PlagiarismDetector {
    private static final int NGRAM_SIZE = 5;  // 5-grams
    private Map<String, Set<String>> nGramToDocumentsMap; // n-gram -> set of document names
    private String directory;

    public PlagiarismDetector(String directory) {
        this.directory = directory;
        this.nGramToDocumentsMap = new HashMap<>();
    }

    // This method processes the document and checks for plagiarism against other documents
    public void analyzeDocument(String fileName) throws IOException {
        Path filePath = Paths.get(directory, fileName);

        // Check if the file exists
        if (!Files.exists(filePath)) {
            System.out.println("File not found: " + filePath);
            return;
        }

        Document doc = extractNGrams(filePath);
        System.out.println("Extracted " + doc.nGrams.size() + " n-grams from " + fileName);

        // Track the documents with matching n-grams
        Set<String> matchingDocuments = new HashSet<>();
        int matchingNGramsCount = 0;

        // Check for matching n-grams with other documents
        for (String nGram : doc.nGrams) {
            if (nGramToDocumentsMap.containsKey(nGram)) {
                for (String otherDocName : nGramToDocumentsMap.get(nGram)) {
                    if (!otherDocName.equals(fileName)) {
                        matchingDocuments.add(otherDocName);
                        matchingNGramsCount++;
                    }
                }
            }
        }

        // Calculate similarity percentage
        double similarity = (double) matchingNGramsCount / doc.nGrams.size() * 100;
        System.out.println("Found " + matchingNGramsCount + " matching n-grams with " + String.join(", ", matchingDocuments));
        if (similarity >= 50) {
            System.out.println("Similarity: " + similarity + "% (PLAGIARISM DETECTED)");
        } else {
            System.out.println("Similarity: " + similarity + "% (suspicious)");
        }
    }

    // Extracts n-grams from the document and adds them to the nGramToDocumentsMap
    private Document extractNGrams(Path filePath) throws IOException {
        Document doc = new Document(filePath.toString());
        String content = new String(Files.readAllBytes(filePath));

        String[] words = content.split("\\s+");
        for (int i = 0; i <= words.length - NGRAM_SIZE; i++) {
            String nGram = String.join(" ", Arrays.copyOfRange(words, i, i + NGRAM_SIZE));
            doc.nGrams.add(nGram);
            nGramToDocumentsMap.computeIfAbsent(nGram, k -> new HashSet<>()).add(filePath.toString());
        }

        return doc;
    }

    // Main method that runs the plagiarism detection for multiple files
    public static void main(String[] args) throws IOException {
        // Specify the directory where your files are located
        String directory = "C:/Users/Afdmin/Documents/RA2411003011277/Week-01-and-02-Problem-Statement";

        PlagiarismDetector detector = new PlagiarismDetector(directory);

        // List of documents to analyze
        List<String> filesToAnalyze = Arrays.asList("essay_123.txt", "essay_089.txt", "essay_092.txt");

        // Analyze each document
        for (String file : filesToAnalyze) {
            detector.analyzeDocument(file);
        }
    }
}