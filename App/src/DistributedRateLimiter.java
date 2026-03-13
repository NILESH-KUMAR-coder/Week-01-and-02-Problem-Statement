import java.util.HashMap;
import java.util.concurrent.locks.ReentrantLock;

class TokenBucket {
    private final long maxTokens;
    private final long refillRate; // tokens per second
    private long tokens;
    private long lastRefillTime;
    private final ReentrantLock lock = new ReentrantLock();

    public TokenBucket(long maxTokens, long refillRate) {
        this.maxTokens = maxTokens;
        this.refillRate = refillRate;
        this.tokens = maxTokens; // Initially, the bucket is full
        this.lastRefillTime = System.currentTimeMillis() / 1000; // Track last refill in seconds
    }

    public boolean allowRequest() {
        long currentTime = System.currentTimeMillis() / 1000; // Get current time in seconds
        long elapsedTime = currentTime - lastRefillTime;

        if (elapsedTime > 0) {
            refillTokens(elapsedTime);
        }

        // If there are tokens available, allow the request
        if (tokens > 0) {
            tokens--;  // Consume a token
            return true;
        } else {
            return false; // Deny if no tokens are available
        }
    }

    private void refillTokens(long elapsedTime) {
        // Refill tokens based on elapsed time and refill rate
        long newTokens = Math.min(maxTokens, tokens + elapsedTime * refillRate);
        tokens = newTokens;
        lastRefillTime = System.currentTimeMillis() / 1000; // Update the last refill time
    }

    public long getTokens() {
        return tokens;
    }

    public long getMaxTokens() {
        return maxTokens;
    }

    public long getLastRefillTime() {
        return lastRefillTime;
    }
}

class DistributedRateLimiter {
    private final HashMap<String, TokenBucket> clientBuckets;
    private final long maxTokens = 1000;  // Max requests per hour
    private final long refillRate = 1;    // 1 token per second

    public DistributedRateLimiter() {
        clientBuckets = new HashMap<>();
    }

    public String checkRateLimit(String clientId) {
        TokenBucket bucket = getBucket(clientId);
        if (bucket.allowRequest()) {
            return "Allowed (" + bucket.getTokens() + " requests remaining)";
        } else {
            long retryAfter = 3600 - (System.currentTimeMillis() / 1000 - bucket.getLastRefillTime());
            return "Denied (0 requests remaining, retry after " + retryAfter + "s)";
        }
    }

    public String getRateLimitStatus(String clientId) {
        TokenBucket bucket = getBucket(clientId);
        return "{used: " + (maxTokens - bucket.getTokens()) + ", limit: " + maxTokens + ", reset: " + (bucket.getLastRefillTime() + 3600) + "}";
    }

    private TokenBucket getBucket(String clientId) {
        // If the client does not have a token bucket, create one
        clientBuckets.putIfAbsent(clientId, new TokenBucket(maxTokens, refillRate));
        return clientBuckets.get(clientId);
    }

    public static void main(String[] args) throws InterruptedException {
        DistributedRateLimiter rateLimiter = new DistributedRateLimiter();

        // Simulate some API calls for a client
        String clientId = "abc123";

        System.out.println(rateLimiter.checkRateLimit(clientId));  // Allowed
        System.out.println(rateLimiter.checkRateLimit(clientId));  // Allowed
        System.out.println(rateLimiter.checkRateLimit(clientId));  // Allowed

        // Simulate a rate-limited request
        for (int i = 0; i < 1000; i++) {
            rateLimiter.checkRateLimit(clientId);
        }

        System.out.println(rateLimiter.checkRateLimit(clientId));  // Denied, no tokens left
        System.out.println(rateLimiter.getRateLimitStatus(clientId)); // Status of the rate limiter

        // After 3600 seconds (1 hour), the token bucket will reset
        Thread.sleep(3600 * 1000);
        System.out.println(rateLimiter.checkRateLimit(clientId));  // Allowed again after reset
    }
}