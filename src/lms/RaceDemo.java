package lms;

public class RaceDemo {
    private static int unsyncCount = 0;
    private static int syncCount = 0;
    private static final Object LOCK = new Object();

    private static void bumpSync() {
        synchronized (LOCK) {
            syncCount++;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        int threads = 2;
        int increments = 1_000_000;

        Thread[] t1 = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            t1[i] = new Thread(() -> {
                for (int j = 0; j < increments; j++) {
                    unsyncCount++;
                }
            });
            t1[i].start();
        }
        for (Thread t : t1) {
            t.join();
        }

        Thread[] t2 = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            t2[i] = new Thread(() -> {
                for (int j = 0; j < increments; j++) {
                    bumpSync();
                }
            });
            t2[i].start();
        }
        for (Thread t : t2) {
            t.join();
        }

        System.out.println("Expected     : " + (threads * increments));
        System.out.println("Unsynchronized: " + unsyncCount);
        System.out.println("Synchronized : " + syncCount);
    }
}