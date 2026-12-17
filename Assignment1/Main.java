import java.util.Scanner;

public class Main {

    static int passed = 0;
    static int failed = 0;

    static Locker findLocker(LockerRoom room, int n, String name) {
        for (int i = 0; i < n; i++) {
            Locker locker = room.getLocker(i);
            if (locker != null && !locker.isFree() && locker.getOwner().getName().equals(name)) {
                return locker;
            }
        }
        return null;
    }

    static int[] bagsFromBarcode(String barcode) {
        int[] bags = new int[6];
        for (int i = 0; i < 6; i++) {
            int d = barcode.charAt(i) - '0';
            bags[i] = (d + 1) * 5;
        }
        return bags;
    }

    static boolean validBarcode(String barcode) {
        return barcode.matches("\\d{6}");
    }

    static LockerRoom makeRoom(int[] sizes) {
        LockerRoom room = new LockerRoom(sizes.length);
        for (int i = 0; i < sizes.length; i++) {
            if (!room.addLocker(sizes[i])) {
                System.out.println("Error: a locker size must be 1-100");
            }
        }
        return room;
    }

    static void putBag(LockerRoom room, int n, String name, int size) {
        if (room.put(new Student(name, size))) {
            Locker locker = findLocker(room, n, name);
            System.out.println(name + " -> locker " + locker.getNumber() + " (" + locker.getSize() + " l)");
        } else {
            System.out.println("Error: no free locker for " + name + " (" + size + " l bag)");
        }
    }

    static void takeBag(LockerRoom room, int n, String name) {
        Locker locker = findLocker(room, n, name);
        if (locker == null) {
            System.out.println("Error: " + name + " has no locker");
            return;
        }
        int number = locker.getNumber();
        room.take(name);
        System.out.println(name + " took the bag from locker " + number);
    }

    static int occupiedVolume(LockerRoom room, int n) {
        int sum = 0;
        for (int i = 0; i < n; i++) {
            Locker locker = room.getLocker(i);
            if (!locker.isFree()) {
                sum += locker.getSize();
            }
        }
        return sum;
    }

    static int bagsVolume(LockerRoom room, int n) {
        int sum = 0;
        for (int i = 0; i < n; i++) {
            Locker locker = room.getLocker(i);
            if (!locker.isFree()) {
                sum += locker.getOwner().getBagSize();
            }
        }
        return sum;
    }

    static void printReport(LockerRoom room, int n) {
        int freeVolume = 0;
        for (int i = 0; i < n; i++) {
            Locker locker = room.getLocker(i);
            System.out.print("Locker " + locker.getNumber() + " (" + locker.getSize() + " l): ");
            if (locker.isFree()) {
                System.out.println("free");
                freeVolume += locker.getSize();
            } else {
                int bag = locker.getOwner().getBagSize();
                System.out.println(locker.getOwner().getName() + ", bag " + bag + " l, empty "
                        + (locker.getSize() - bag) + " l");
            }
        }
        int occupied = occupiedVolume(room, n);
        int bags = bagsVolume(room, n);
        System.out.println("Free volume: " + freeVolume + " l");
        System.out.println("Occupied volume: " + occupied + " l (bags " + bags + " l, empty " + (occupied - bags) + " l)");
    }

    static void runScenario(LockerRoom room, int[] bags) {
        for (int i = 0; i < 6; i++) {
            room.put(new Student("S" + (i + 1), bags[i]));
        }
        room.take("S2");
        room.take("S5");
        room.put(new Student("S7", 40));
        room.put(new Student("S8", 15));
    }

    static void check(int id, String description, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("Test " + id + " PASS: " + description);
        } else {
            failed++;
            System.out.println("Test " + id + " FAIL: " + description);
        }
    }

    static void test() {
        int[] sizes = {5, 15, 20, 45, 95};

        // Сценарий для 230789
        LockerRoom room1 = makeRoom(sizes);
        runScenario(room1, bagsFromBarcode("230789"));
        check(1, "barcode 230789: occupied 180 l, bags 115 l",
                occupiedVolume(room1, 5) == 180 && bagsVolume(room1, 5) == 115);

        // S6 с 50 l не помещается
        check(2, "barcode 230789: S6 (50 l) has no locker",
                findLocker(room1, 5, "S6") == null);

        // Точное совпадение
        LockerRoom room3 = makeRoom(sizes);
        room3.put(new Student("S1", 45));
        check(3, "bag 45 l goes to locker 4 (45 l)",
                findLocker(room3, 5, "S1").getNumber() == 4);

        // Наименьший подходящий шкафчик
        LockerRoom room4 = makeRoom(sizes);
        room4.put(new Student("S1", 10));
        check(4, "bag 10 l goes to locker 2 (15 l)",
                findLocker(room4, 5, "S1").getNumber() == 2);

        // Самый большой рюкзак занимает единственный большой шкафчик
        LockerRoom room5 = makeRoom(sizes);
        room5.put(new Student("S1", 50));
        check(5, "bag 50 l goes to locker 5 (95 l)",
                findLocker(room5, 5, "S1").getNumber() == 5);

        // Второй рюкзак не помещается
        LockerRoom room6 = makeRoom(sizes);
        room6.put(new Student("S1", 50));
        check(6, "second bag 50 l is refused", !room6.put(new Student("S2", 50)));

        // take для студента без шкафчика
        check(7, "S2 has no locker after being refused",
                findLocker(room6, 5, "S2") == null);

        // Неверный баркод (5 цифр)
        check(8, "barcode 23078 is rejected", !validBarcode("23078"));

        // Неверный баркод (с буквой)
        check(9, "barcode 2307a9 is rejected", !validBarcode("2307a9"));

        System.out.println("Passed: " + passed + ", failed: " + failed);
    }

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("test")) {
            test();
            return;
        }

        Scanner sc = new Scanner(System.in);

        int n = sc.nextInt();
        int[] sizes = new int[n];
        for (int i = 0; i < n; i++) {
            sizes[i] = sc.nextInt();
        }
        sc.nextLine();

        String barc;
        while (true) {
            barc = sc.nextLine().trim();
            if (barc.isEmpty()) {
                continue;
            }
            if (!validBarcode(barc)) {
                System.out.println("Error: barcode must be exactly 6 digits");
                continue;
            }
            break;
        }

        LockerRoom room = makeRoom(sizes);
        int[] bags = bagsFromBarcode(barc);

        for (int i = 0; i < 6; i++) {
            putBag(room, n, "S" + (i + 1), bags[i]);
        }

        takeBag(room, n, "S2");
        takeBag(room, n, "S5");

        putBag(room, n, "S7", 40);
        putBag(room, n, "S8", 15);

        printReport(room, n);

        sc.close();
    }
}
