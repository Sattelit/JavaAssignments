public class Locker{
    private int number;
    private int size;
    private Student owner;

    public Locker(int number, int size){
	this.number = number;
	this.size = size;
	this.owner = null;
    }

    public boolean isFree(){
	return owner == null;
    }

    public boolean put(Student student){
	if(!isFree() || student.getBagSize() > size) {
	    return false;
	}
	owner = student;
	return true;
    }

    public Student take(){
	Student previousOwner = owner;
	owner = null;
	return previousOwner;
    }

    public int getEmptySet(){
        if (isFree()){
	    return size;
	}
	else{
	    return size - owner.getBagSize();
	}
    }

    public int getNumber(){
	return number;
    }

    public int getSize(){
	return size;
    }

    public Student getOwner(){
	return owner;
    }
}
