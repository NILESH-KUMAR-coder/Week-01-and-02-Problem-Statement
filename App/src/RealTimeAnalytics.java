import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

class RealTimeAnalytics {

    private static final int TOP_N = 10;
    private final Map<String, Integer> pageViews;  // pageUrl -> visitCount
    private final Map<String, Set<String>> uniqueVisitors;  // pageUrl -> set of unique userIds
    private final Map<String, Integer> trafficSources;  // source -> visitCount
    private final ExecutorService executor;
    private final ScheduledExecutorService scheduler;

    public RealTimeAnalytics() {
        pageViews = new HashMap<>();
        uniqueVisitors = new HashMap<>();
        trafficSources = new HashMap<>();
        executor = Executors.newSingleThreadExecutor();
        scheduler = Executors.newSingleThreadScheduledExecutor();
    }

    public void processEvent(String url, String userId, String source) {
        // Process page views
        pageViews.put(url, pageViews.getOrDefault(url, 0) + 1);

        // Track unique visitors for each page
        uniqueVisitors.computeIfAbsent(url, k -> new HashSet<>()).add(userId);

        // Count traffic source
        trafficSources.put(source, trafficSources.getOrDefault(source, 0) + 1);
    }

    public void startDashboardUpdate() {
        // Schedule dashboard update every 5 seconds
        scheduler.scheduleAtFixedRate(this::updateDashboard, 0, 5, TimeUnit.SECONDS);
    }

    private void updateDashboard() {
        executor.submit(() -> {
            // Print Top Pages
            System.out.println("Top Pages:");
            List<Map.Entry<String, Integer>> topPages = pageViews.entrySet().stream()
                    .sorted((e1, e2) -> e2.getValue() - e1.getValue())  // Sort by visit count
                    .limit(TOP_N)
                    .collect(Collectors.toList());

            for (int i = 0; i < topPages.size(); i++) {
                String pageUrl = topPages.get(i).getKey();
                int visitCount = topPages.get(i).getValue();
                int uniqueCount = uniqueVisitors.getOrDefault(pageUrl, new HashSet<>()).size();
                System.out.println((i + 1) + ". " + pageUrl + " - " + visitCount + " views (" + uniqueCount + " unique)");
            }

            // Print Traffic Sources
            System.out.println("\nTraffic Sources:");
            int totalVisits = trafficSources.values().stream().mapToInt(Integer::intValue).sum();
            trafficSources.forEach((source, count) -> {
                double percentage = (double) count / totalVisits * 100;
                System.out.printf("%s: %.2f%%\n", source, percentage);
            });
            System.out.println();
        });
    }

    public static void main(String[] args) throws InterruptedException {
        RealTimeAnalytics analytics = new RealTimeAnalytics();

        // Start updating dashboard every 5 seconds
        analytics.startDashboardUpdate();

        // Simulate processing page view events
        analytics.processEvent("/article/breaking-news", "user_123", "google");
        analytics.processEvent("/article/breaking-news", "user_456", "facebook");
        analytics.processEvent("/sports/championship", "user_789", "google");
        analytics.processEvent("/article/breaking-news", "user_123", "direct");
        analytics.processEvent("/sports/championship", "user_456", "facebook");
        analytics.processEvent("/sports/championship", "user_111", "google");

        // Let the program run for a while to see the dashboard updates
        Thread.sleep(20000); // Run for 20 seconds
    }
}