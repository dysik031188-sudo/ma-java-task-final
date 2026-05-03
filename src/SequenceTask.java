public class SequenceTask {
    private static final Object monitor = new Object();
    private static boolean turnOfOne = true;

    public static void main(String[] args) {
        Thread t1 = new Thread(() -> {
            while (true) {
                synchronized (monitor) {
                    while (!turnOfOne) {
                        try {
                            monitor.wait();
                        } catch (InterruptedException e) {

                            Thread.currentThread().interrupt();
                        }
                    }
                    System.out.print("1 ");
                    turnOfOne = false;
                    monitor.notify();
                }
            }
        });

        Thread t2 = new Thread(() -> {
            while (true) {
                synchronized (monitor) {
                    while (turnOfOne) {
                        try {
                            monitor.wait();
                        } catch (InterruptedException e) {

                            Thread.currentThread().interrupt();
                        }
                    }
                    System.out.print("2 ");
                    turnOfOne = true;
                    monitor.notify();
                }
            }
        });

        t1.start();
        t2.start();
    }
}
