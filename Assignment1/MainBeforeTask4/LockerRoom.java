public class LockerRoom{
    private Locker[] lockers;
    private int count = 0;
    
    
    public LockerRoom(int capacity){
	lockers = new Locker[capacity];
	count = 0;
    }

    public boolean addLocker(int size){
	if (count == lockers.length || (size < 1) || (size > 100)){
	    return false;
	}

	lockers[count] = new Locker(count + 1, size);
	count++;
	return true;
    }

     public boolean put(Student student){
     Locker best = null;

     for (int i = 0; i < count; i++){
	 Locker locker = lockers[i];

         if ((locker.isFree()) && (locker.getSize() >= student.getBagSize())){
	     if (((best == null) || (((locker.getSize() < best.getSize())
			        || ((locker.getSize() == best.getSize())
				    && (locker.getNumber() < best.getNumber())))))){
                best = locker;
            }
	 }
     }
	return best != null && best.put(student);
     }

    public Student take(String name){
	for (int i = 0; i < count; i++){
	    Locker locker = lockers[i];
	    Student owner = locker.getOwner();

	    if (owner != null && owner.getName().equals(name)){
		return locker.take();
	    }
	}
	return null;
    }

    public Locker getLocker(int i){
	return lockers[i];
    }
}
