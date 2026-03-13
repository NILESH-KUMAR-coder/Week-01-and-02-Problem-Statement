import java.util.*;

public class UsernameAvailabilityChecker {
    private Map<String, Integer> usernameMap;
    private Map<String, Integer> attemptFrequency;

    public UsernameAvailabilityChecker() {
        usernameMap = new HashMap<>();
        attemptFrequency = new HashMap<>();
    }

    public boolean checkAvailability(String username) {
        attemptFrequency.put(username, attemptFrequency.getOrDefault(username, 0) + 1);
        return !usernameMap.containsKey(username);
    }

    public void registerUsername(String username) {
        if (checkAvailability(username)) {
            usernameMap.put(username, usernameMap.size() + 1);
        }
    }

    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();
        int counter = 1;
        while (suggestions.size() < 3) {
            String newUsername = username + counter;
            if (!usernameMap.containsKey(newUsername)) {
                suggestions.add(newUsername);
            }
            counter++;
        }
        return suggestions;
    }

    public String getMostAttempted() {
        String mostAttempted = null;
        int maxAttempts = 0;
        for (Map.Entry<String, Integer> entry : attemptFrequency.entrySet()) {
            if (entry.getValue() > maxAttempts) {
                maxAttempts = entry.getValue();
                mostAttempted = entry.getKey();
            }
        }
        return mostAttempted;
    }

    public static void main(String[] args) {
        UsernameAvailabilityChecker checker = new UsernameAvailabilityChecker();

        System.out.println(checker.checkAvailability("john_doe"));
        checker.registerUsername("john_doe");
        System.out.println(checker.checkAvailability("john_doe"));
        System.out.println(checker.suggestAlternatives("john_doe"));
        System.out.println(checker.getMostAttempted());
    }
}