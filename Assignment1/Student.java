public class Student{
    private String name = "None";
    private int bagSize;

    public Student(String name, int bagSize){
	this.name = name;
	this.bagSize = bagSize;
    }

    public void setBagSize(int bagSize){
	this.bagSize = bagSize;
    }

    public String getName(){
	return name;
    }

    public int getBagSize(){
	return bagSize;
    }
}
