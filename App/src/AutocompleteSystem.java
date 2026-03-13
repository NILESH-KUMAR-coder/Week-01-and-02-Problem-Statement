import java.util.*;

class TrieNode {
    Map<Character, TrieNode> children;
    Map<String, Integer> suggestions; // Stores suggestions for this node
    int frequency; // Frequency of the query ending at this node

    public TrieNode() {
        this.children = new HashMap<>();
        this.suggestions = new HashMap<>();
        this.frequency = 0;
    }
}

public class AutocompleteSystem {

    private TrieNode root;
    private Map<String, Integer> queryFrequency;
    private final int TOP_K = 10;

    public AutocompleteSystem() {
        root = new TrieNode();
        queryFrequency = new HashMap<>();
    }

    // Method to search for suggestions based on a prefix
    public List<String> search(String prefix) {
        TrieNode node = getNodeForPrefix(prefix);
        if (node == null) {
            return Collections.emptyList();
        }

        // Create a priority queue to store the top K suggestions based on frequency
        PriorityQueue<Map.Entry<String, Integer>> minHeap = new PriorityQueue<>(TOP_K, (a, b) -> a.getValue() - b.getValue());

        // Insert all suggestions for the current node into the heap
        for (Map.Entry<String, Integer> entry : node.suggestions.entrySet()) {
            minHeap.offer(entry);
            if (minHeap.size() > TOP_K) {
                minHeap.poll();
            }
        }

        List<String> result = new ArrayList<>();
        while (!minHeap.isEmpty()) {
            result.add(minHeap.poll().getKey());
        }
        Collections.reverse(result); // Reverse to get top suggestions in correct order
        return result;
    }

    // Method to update the frequency of a search query
    public void updateFrequency(String query) {
        queryFrequency.put(query, queryFrequency.getOrDefault(query, 0) + 1);
        insertQuery(query);
    }

    private void insertQuery(String query) {
        TrieNode node = root;
        for (char c : query.toCharArray()) {
            node = node.children.computeIfAbsent(c, k -> new TrieNode());
            node.suggestions.put(query, queryFrequency.get(query));
        }
    }

    // Method to get the node for a given prefix
    private TrieNode getNodeForPrefix(String prefix) {
        TrieNode node = root;
        for (char c : prefix.toCharArray()) {
            node = node.children.get(c);
            if (node == null) {
                return null; // No such prefix exists
            }
        }
        return node;
    }

    // Method to simulate the system
    public static void main(String[] args) {
        AutocompleteSystem system = new AutocompleteSystem();

        // Update frequency for some search queries
        system.updateFrequency("java tutorial");
        system.updateFrequency("java script");
        system.updateFrequency("java download");
        system.updateFrequency("java features");
        system.updateFrequency("java spring tutorial");

        // Perform a search for the prefix "jav"
        List<String> suggestions = system.search("jav");
        for (String suggestion : suggestions) {
            System.out.println(suggestion);
        }

        // Update frequency again
        system.updateFrequency("java tutorial");

        // Perform the search for "jav" again to see updated results
        suggestions = system.search("jav");
        for (String suggestion : suggestions) {
            System.out.println(suggestion);
        }
    }
}