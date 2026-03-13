import java.util.*;
import java.util.concurrent.locks.*;

public class FlashSaleInventoryManager {
    private Map<String, Integer> stockMap;
    private Map<String, Queue<Integer>> waitingListMap;
    private final ReentrantLock lock;

    public FlashSaleInventoryManager() {
        stockMap = new HashMap<>();
        waitingListMap = new HashMap<>();
        lock = new ReentrantLock();
    }

    public String checkStock(String productId) {
        Integer stock = stockMap.get(productId);
        if (stock == null) {
            return "Product not found.";
        }
        return stock + " units available";
    }

    public String purchaseItem(String productId, int userId) {
        lock.lock();
        try {
            Integer stock = stockMap.get(productId);
            if (stock == null) {
                return "Product not found.";
            }
            if (stock > 0) {
                stockMap.put(productId, stock - 1);
                return "Success, " + (stock - 1) + " units remaining";
            } else {
                addToWaitingList(productId, userId);
                return "Added to waiting list, position #" + waitingListMap.get(productId).size();
            }
        } finally {
            lock.unlock();
        }
    }

    private void addToWaitingList(String productId, int userId) {
        waitingListMap.putIfAbsent(productId, new LinkedList<>());
        waitingListMap.get(productId).offer(userId);
    }

    public void restockProduct(String productId, int quantity) {
        lock.lock();
        try {
            stockMap.put(productId, stockMap.getOrDefault(productId, 0) + quantity);
            processWaitingList(productId);
        } finally {
            lock.unlock();
        }
    }

    private void processWaitingList(String productId) {
        Queue<Integer> waitingList = waitingListMap.get(productId);
        if (waitingList != null) {
            while (stockMap.get(productId) > 0 && !waitingList.isEmpty()) {
                Integer userId = waitingList.poll();
                stockMap.put(productId, stockMap.get(productId) - 1);
                System.out.println("User " + userId + " was moved from waiting list and purchased " + productId);
            }
        }
    }

    public static void main(String[] args) {
        FlashSaleInventoryManager manager = new FlashSaleInventoryManager();

        manager.restockProduct("IPHONE15_256GB", 100);
        System.out.println(manager.checkStock("IPHONE15_256GB"));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 12345));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 67890));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 99999));
        manager.restockProduct("IPHONE15_256GB", 50);
    }
}