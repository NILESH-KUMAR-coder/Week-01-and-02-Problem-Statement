import java.util.*;
import java.text.SimpleDateFormat;

public class TransactionFraudDetection {

    // Data structure for each transaction
    static class Transaction {
        int id;
        double amount;
        String merchant;
        long time; // Unix timestamp in milliseconds

        public Transaction(int id, double amount, String merchant, String timeStr) {
            this.id = id;
            this.amount = amount;
            this.merchant = merchant;
            try {
                // Parse time from string to milliseconds
                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
                this.time = sdf.parse(timeStr).getTime();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private List<Transaction> transactions;

    public TransactionFraudDetection(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    // Classic Two-Sum: Find pairs that sum to target
    public List<List<Integer>> findTwoSum(double target) {
        Map<Double, Integer> map = new HashMap<>();
        List<List<Integer>> result = new ArrayList<>();

        for (Transaction t : transactions) {
            double complement = target - t.amount;
            if (map.containsKey(complement)) {
                result.add(Arrays.asList(map.get(complement), t.id));
            }
            map.put(t.amount, t.id);
        }
        return result;
    }

    // Two-Sum with Time Window: Pairs within 1 hour
    public List<List<Integer>> findTwoSumWithTimeWindow(double target, long windowStartTime) {
        Map<Double, Integer> map = new HashMap<>();
        List<List<Integer>> result = new ArrayList<>();

        for (Transaction t : transactions) {
            if (t.time >= windowStartTime) {  // Filter by time window
                double complement = target - t.amount;
                if (map.containsKey(complement)) {
                    result.add(Arrays.asList(map.get(complement), t.id));
                }
                map.put(t.amount, t.id);
            }
        }
        return result;
    }

    // K-Sum: Find K transactions that sum to target
    public List<List<Integer>> findKSum(int k, double target) {
        List<List<Integer>> result = new ArrayList<>();
        findKSumHelper(k, target, 0, new ArrayList<>(), result);
        return result;
    }

    private void findKSumHelper(int k, double target, int startIndex, List<Integer> currentList, List<List<Integer>> result) {
        if (k == 0 && target == 0) {
            result.add(new ArrayList<>(currentList));
            return;
        }

        for (int i = startIndex; i < transactions.size(); i++) {
            if (i > startIndex && transactions.get(i).amount == transactions.get(i - 1).amount) {
                continue; // Skip duplicates
            }

            currentList.add(transactions.get(i).id);
            findKSumHelper(k - 1, target - transactions.get(i).amount, i + 1, currentList, result);
            currentList.remove(currentList.size() - 1);
        }
    }

    // Duplicate Detection: Same amount, same merchant, different accounts
    public Map<String, List<String>> detectDuplicates() {
        Map<String, List<String>> duplicates = new HashMap<>();

        for (Transaction t : transactions) {
            String key = t.amount + ":" + t.merchant;
            duplicates.putIfAbsent(key, new ArrayList<>());
            duplicates.get(key).add("Account " + t.id);
        }

        // Remove non-duplicates (where less than 2 transactions)
        duplicates.entrySet().removeIf(entry -> entry.getValue().size() < 2);
        return duplicates;
    }

    // Main function to test the solution
    public static void main(String[] args) {
        List<Transaction> transactions = Arrays.asList(
                new Transaction(1, 500, "Store A", "10:00"),
                new Transaction(2, 300, "Store B", "10:15"),
                new Transaction(3, 200, "Store C", "10:30"),
                new Transaction(4, 500, "Store A", "10:45"),
                new Transaction(5, 300, "Store B", "11:00")
        );

        TransactionFraudDetection detection = new TransactionFraudDetection(transactions);

        // Test Classic Two-Sum
        List<List<Integer>> twoSumResult = detection.findTwoSum(500);
        System.out.println("Classic Two-Sum Results:");
        for (List<Integer> pair : twoSumResult) {
            System.out.println(pair);
        }

        // Test Two-Sum with Time Window
        long windowStartTime = transactions.get(0).time - 60 * 60 * 1000;  // 1 hour before first transaction
        List<List<Integer>> twoSumTimeWindowResult = detection.findTwoSumWithTimeWindow(500, windowStartTime);
        System.out.println("Two-Sum with Time Window Results:");
        for (List<Integer> pair : twoSumTimeWindowResult) {
            System.out.println(pair);
        }

        // Test K-Sum (3 transactions that sum to 1000)
        List<List<Integer>> kSumResult = detection.findKSum(3, 1000);
        System.out.println("K-Sum Results (k=3, target=1000):");
        for (List<Integer> sum : kSumResult) {
            System.out.println(sum);
        }

        // Test Duplicate Detection
        Map<String, List<String>> duplicates = detection.detectDuplicates();
        System.out.println("Duplicate Transactions:");
        for (Map.Entry<String, List<String>> entry : duplicates.entrySet()) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }
    }
}