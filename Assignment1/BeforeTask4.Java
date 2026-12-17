import java.util.Scanner;

public class Main {

    static Locker findLocker(LockerRoom room, int n, String name) {
        for (int i = 0; i < n; i++) {
            Locker locker = room.getLocker(i);
            if (locker != null && !locker.isFree() && locker.getOwner().getName().equals(name)) {
                return locker;
            }
        }
        return null;
    }

    static int getAllVolumes(LockerRoom room, int n){
	int sum = 0;
	for (int i = 0; i < n; i++){
	    Locker locker = room.getLocker(i);
	    sum += locker.getSize();
	}
	return sum;
    }

    static int[] bagsFromBarcode(String barcode) {
	
	int[] bags = new int[6];
	for (int i = 0; i < 6; i++) {
	    int d = barcode.charAt(i) - '0';
	    bags[i] = (d + 1) * 5;
	}
	return bags;
    }

    static boolean ifThereABag(int bags[], int size, int n){
	
	for (int i = 0; i < n; i++){
	    if (size == bags[i]){
		return true;
	    }
	    else{
		if (i >= n){
		    System.out.println("Error: there is no such bag");
		    return false;
		}
		continue;
	    } 
	}
	return false;
    }
    
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int n = sc.nextInt();
        LockerRoom room = new LockerRoom(n);
	sc.nextLine();
        String barc;
	while (true) {
	    barc = sc.nextLine();
	    if (barc.length() != 6) {
		System.out.println("Error: barcode must be exactly 6 digits");
		continue;
	    }
	    break;
	}
	int bags[] = bagsFromBarcode(barc);
	
        sc.nextLine();
	
	int counter = 0;
	int occupiedSpace = 0;
	int bagsVolumeSum = 0;
	
        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            if (line.isEmpty()) {
                continue;
            }

            String[] words = line.split(" ");
	    
            if (words[0].equals("put")) {
                String name = words[1];
                int size = Integer.parseInt(words[2]);

		if (!ifThereABag(bags, size, n)){
		    continue;
		}
		
                if (size < 1 || size > 100) {
                    System.out.println("Error: a bag must have 1-100 l");
                } else if (findLocker(room, n, name) != null) {
                    System.out.println("Error: " + name + " already has a locker");
                } else if (room.put(new Student(name, size))) {
                    Locker locker = findLocker(room, n, name);
                    System.out.println(name + " -> locker " + locker.getNumber() + " (" + locker.getSize() + " l)");
		    counter++;
		    occupiedSpace += locker.getSize();
		    bagsVolumeSum += locker.getOwner().getBagSize();
		    
                } else {
                    System.out.println("Error: no free locker for " + name);
                }

            } else if (words[0].equals("take")) {
                String name = words[1];
                Locker locker = findLocker(room, n, name);

                if (locker == null) {
                    System.out.println("Error: " + name + " has no locker");
                } else {
		    counter--;
		    occupiedSpace -= locker.getSize();
		    bagsVolumeSum -= locker.getOwner().getBagSize();
		    
                    room.take(name);
                    System.out.println(name + " took the bag from locker " + locker.getNumber());
		    
		    
                }

            } else if (words[0].equals("report")) {
                for (int i = 0; i < n; i++) {
                    Locker locker = room.getLocker(i);
                    if (locker == null) {
                        break;
                    }
                    System.out.print("Locker " + locker.getNumber() + " (" + locker.getSize() + " l): ");
                    if (locker.isFree()) {
                        System.out.println("free");
                    } else {
                        System.out.println(locker.getOwner().getName() + ", bag " + locker.getOwner().getBagSize() + " l, empty " + (locker.getSize() - locker.getOwner().getBagSize()) + " l");
                    }

		}
		
		int freeVolume = getAllVolumes(room, n) - occupiedSpace;
		int emptySpace = occupiedSpace - bagsVolumeSum;
		
		System.out.println("Occupied lockers: " + counter + " of " + n);
		System.out.println("Free volume: " + freeVolume + " l");
		System.out.println("Occupied volume: " + occupiedSpace + " l (bags " + bagsVolumeSum + " l, empty " + emptySpace + " l)" );
	      
            }
	    else if (words[0].equals("where")){
		String name = words[1];
		if (findLocker(room, n, name) == null){
		    System.out.println("Error: " + name + " has no locker");
		    continue;
		}
		System.out.println(name + ": locker " + findLocker(room, n, name).getNumber());
	    }
	    else {
                System.out.println("Error: unknown command");
            }
        }

        sc.close();
    }
}
