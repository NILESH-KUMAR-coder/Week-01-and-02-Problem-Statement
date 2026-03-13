import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;

class DNSEntry {
    String domain;
    String ipAddress;
    long timestamp;
    long expiryTime;

    public DNSEntry(String domain, String ipAddress, long ttl) {
        this.domain = domain;
        this.ipAddress = ipAddress;
        this.timestamp = System.currentTimeMillis();
        this.expiryTime = timestamp + ttl * 1000;  // TTL in milliseconds
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > expiryTime;
    }
}

public class DNSCache {
    private final Map<String, DNSEntry> cache;
    private final LinkedHashMap<String, Long> accessOrder;
    private final long maxCacheSize;
    private long cacheHits;
    private long cacheMisses;
    private long totalLookups;
    private final ReentrantLock lock;

    public DNSCache(long maxCacheSize) {
        this.cache = new HashMap<>();
        this.accessOrder = new LinkedHashMap<>();
        this.maxCacheSize = maxCacheSize;
        this.cacheHits = 0;
        this.cacheMisses = 0;
        this.totalLookups = 0;
        this.lock = new ReentrantLock();
        startCacheCleaner();
    }

    public String resolve(String domain) {
        long startTime = System.nanoTime();
        totalLookups++;

        lock.lock();
        try {
            // Check if the entry exists and is not expired
            DNSEntry entry = cache.get(domain);
            if (entry != null) {
                if (entry.isExpired()) {
                    cache.remove(domain);
                    cacheMisses++;
                    System.out.println("Cache EXPIRED → Query upstream → " + queryUpstream(domain));
                } else {
                    cacheHits++;
                    long elapsedTime = System.nanoTime() - startTime;
                    System.out.println("Cache HIT → " + entry.ipAddress + " (retrieved in " + elapsedTime / 1000000.0 + "ms)");
                    return entry.ipAddress;
                }
            }

            // If cache miss or expired, query upstream
            cacheMisses++;
            String ip = queryUpstream(domain);
            put(domain, ip, 300); // TTL 300s for example
            long elapsedTime = System.nanoTime() - startTime;
            System.out.println("Cache MISS → Query upstream → " + ip + " (TTL: 300s)");
            return ip;
        } finally {
            lock.unlock();
        }
    }

    private String queryUpstream(String domain) {
        // Simulate an upstream DNS query (in reality, this would be an external DNS request)
        return "172.217.14.206";  // Dummy IP address for simulation
    }

    private void put(String domain, String ipAddress, long ttl) {
        if (cache.size() >= maxCacheSize) {
            evictLRU();
        }
        DNSEntry entry = new DNSEntry(domain, ipAddress, ttl);
        cache.put(domain, entry);
        accessOrder.put(domain, System.nanoTime());
    }

    private void evictLRU() {
        String leastUsed = accessOrder.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
        if (leastUsed != null) {
            cache.remove(leastUsed);
            accessOrder.remove(leastUsed);
        }
    }

    public void startCacheCleaner() {
        // Background thread to clean expired entries
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(60000);  // Clean every minute
                    lock.lock();
                    try {
                        Iterator<Map.Entry<String, DNSEntry>> iterator = cache.entrySet().iterator();
                        while (iterator.hasNext()) {
                            Map.Entry<String, DNSEntry> entry = iterator.next();
                            if (entry.getValue().isExpired()) {
                                iterator.remove();
                                accessOrder.remove(entry.getKey());
                            }
                        }
                    } finally {
                        lock.unlock();
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    public void getCacheStats() {
        double hitRate = (totalLookups > 0) ? (double) cacheHits / totalLookups * 100 : 0;
        System.out.println("Hit Rate: " + hitRate + "%");
    }

    public static void main(String[] args) {
        DNSCache dnsCache = new DNSCache(5);

        // Test cases
        System.out.println(dnsCache.resolve("google.com"));
        System.out.println(dnsCache.resolve("google.com"));
        System.out.println(dnsCache.resolve("google.com"));

        // Wait for some time to simulate expiration
        try { Thread.sleep(310000); } catch (InterruptedException e) { e.printStackTrace(); }
        System.out.println(dnsCache.resolve("google.com"));

        dnsCache.getCacheStats();
    }
}