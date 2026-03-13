import java.util.*;

public class MultiLevelCacheSystem {

    // Video Data for L1 Cache (just as an example, can include more metadata like URL, etc.)
    static class VideoData {
        String videoId;
        String videoContent;  // Assuming content is just a string for simplicity

        public VideoData(String videoId, String content) {
            this.videoId = videoId;
            this.videoContent = content;
        }
    }

    private static final int L1_CAPACITY = 10000;
    private static final int L2_CAPACITY = 100000;
    private static final int PROMOTION_THRESHOLD = 50; // Threshold for promoting videos from L2 to L1
    private static final long L2_PROMOTION_THRESHOLD = 1000000L; // Simulating access threshold for L2->L1 promotion

    // LRU Cache for L1 (in-memory cache using LinkedHashMap)
    private LinkedHashMap<String, VideoData> L1Cache;
    // L2 Cache (SSD backed, using HashMap)
    private HashMap<String, String> L2Cache;
    // Access Count to track the frequency of access for videos
    private HashMap<String, Long> accessCount;
    // Simulating database with all video data
    private HashMap<String, VideoData> L3Database;

    // Track cache hit counts for statistics
    private long L1HitCount, L2HitCount, L3HitCount;
    private long L1RequestCount, L2RequestCount, L3RequestCount;
    private long L1Time, L2Time, L3Time; // Time in ms for each level's access

    public MultiLevelCacheSystem() {
        L1Cache = new LinkedHashMap<>(L1_CAPACITY, 0.75f, true); // LRU order
        L2Cache = new HashMap<>();
        accessCount = new HashMap<>();
        L3Database = new HashMap<>();
        L1HitCount = L2HitCount = L3HitCount = 0;
        L1RequestCount = L2RequestCount = L3RequestCount = 0;
        L1Time = L2Time = L3Time = 0;

        // Initialize some videos in L3 database
        for (int i = 1; i <= 1000000; i++) {
            String videoId = "video_" + i;
            L3Database.put(videoId, new VideoData(videoId, "Video Content " + i));
        }
    }

    // Get a video, check from L1, then L2, then L3
    public VideoData getVideo(String videoId) {
        long startTime = System.currentTimeMillis();

        // L1 Cache Lookup
        VideoData video = L1Cache.get(videoId);
        if (video != null) {
            L1HitCount++;
            L1RequestCount++;
            L1Time += (System.currentTimeMillis() - startTime);
            return video;  // Cache Hit in L1
        }

        // L2 Cache Lookup (SSD)
        String filePath = L2Cache.get(videoId);
        if (filePath != null) {
            // Simulating fetching video from SSD
            video = new VideoData(videoId, "Video from SSD " + videoId);
            L2HitCount++;
            L2RequestCount++;
            L2Time += (System.currentTimeMillis() - startTime);
            promoteToL1(videoId, video); // Promote from L2 to L1
            return video;  // Cache Hit in L2
        }

        // L3 Database Lookup (slow access)
        video = L3Database.get(videoId);
        if (video != null) {
            L3HitCount++;
            L3RequestCount++;
            L3Time += (System.currentTimeMillis() - startTime);
            addToL2(videoId, filePath); // Add to L2 for future access
            return video;  // Cache Hit in L3
        }

        // If not found in any cache, return null (not found scenario)
        return null;
    }

    // Add video to L2 cache
    private void addToL2(String videoId, String filePath) {
        if (L2Cache.size() < L2_CAPACITY) {
            L2Cache.put(videoId, filePath);
        }
    }

    // Promote video from L2 to L1 if access count exceeds threshold
    private void promoteToL1(String videoId, VideoData video) {
        long count = accessCount.getOrDefault(videoId, 0L);
        if (count >= PROMOTION_THRESHOLD && L1Cache.size() < L1_CAPACITY) {
            L1Cache.put(videoId, video);
        }
    }

    // Get statistics with division by zero check
    public String getStatistics() {
        // Handle division by zero
        double L1HitRate = (L1RequestCount > 0) ? (double) L1HitCount / L1RequestCount * 100 : 0;
        double L2HitRate = (L2RequestCount > 0) ? (double) L2HitCount / L2RequestCount * 100 : 0;
        double L3HitRate = (L3RequestCount > 0) ? (double) L3HitCount / L3RequestCount * 100 : 0;
        double totalHitRate = (L1RequestCount + L2RequestCount + L3RequestCount > 0) ?
                (double) (L1HitCount + L2HitCount + L3HitCount) / (L1RequestCount + L2RequestCount + L3RequestCount) * 100 : 0;

        // Avoid division by zero when calculating average times
        double L1AvgTime = (L1RequestCount > 0) ? (L1Time / L1RequestCount) : 0;
        double L2AvgTime = (L2RequestCount > 0) ? (L2Time / L2RequestCount) : 0;
        double L3AvgTime = (L3RequestCount > 0) ? (L3Time / L3RequestCount) : 0;
        double overallAvgTime = (L1RequestCount + L2RequestCount + L3RequestCount > 0) ?
                (L1Time + L2Time + L3Time) / (L1RequestCount + L2RequestCount + L3RequestCount) : 0;

        return String.format("L1: Hit Rate %.2f%%, Avg Time %.2fms\nL2: Hit Rate %.2f%%, Avg Time %.2fms\nL3: Hit Rate %.2f%%, Avg Time %.2fms\nOverall: Hit Rate %.2f%%, Avg Time %.2fms",
                L1HitRate, L1AvgTime, L2HitRate, L2AvgTime, L3HitRate, L3AvgTime, totalHitRate, overallAvgTime);
    }

    // Main method to simulate the system
    public static void main(String[] args) {
        MultiLevelCacheSystem cacheSystem = new MultiLevelCacheSystem();

        // Simulating requests
        cacheSystem.getVideo("video_123");
        cacheSystem.getVideo("video_123"); // Second time access to hit L1
        cacheSystem.getVideo("video_999");

        // Display statistics
        System.out.println(cacheSystem.getStatistics());
    }
}