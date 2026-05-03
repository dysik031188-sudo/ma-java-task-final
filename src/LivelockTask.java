public class LivelockTask {

    static class Spoons {
        private String owner;
        public Spoons(String owner) { this.owner = owner; }
        public synchronized void use() { System.out.printf("%s ест!%n", owner); }
        public synchronized void setOwner(String owner) { this.owner = owner; }
    }

    public static void main(String[] args) {
        final Spoons spoon = new Spoons("Никто");
        boolean isHungry = true;

        Thread person1 = new Thread(() -> {
            spoon.setOwner("Поток 1");
            while (true) {
                if (!spoon.owner.equals("Поток 1")) {
                    try { Thread.sleep(1); } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    continue;
                }

                System.out.println("Поток 1: Вижу, что Поток 2 тоже хочет есть, уступаю...");
                spoon.setOwner("Поток 2");
            }
        });

        Thread person2 = new Thread(() -> {
            spoon.setOwner("Поток 2");
            while (true) {
                if (!spoon.owner.equals("Поток 2")) {
                    try { Thread.sleep(1); } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    continue;
                }

                System.out.println("Поток 2: Вижу, что Поток 1 тоже хочет есть, уступаю...");
                spoon.setOwner("Поток 1");
            }
        });

        person1.start();
        person2.start();
    }
}
