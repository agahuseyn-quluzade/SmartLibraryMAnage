package ModelClass;

import java.util.List;
import java.util.ArrayList;

public class User {
    private String name;
    private int age;
    private List<BorrowRecord> borrowHistory;

    public User(String name, int age, List<BorrowRecord> borrowHistory) {
        this.name = name;
        this.age = age;
        this.borrowHistory = new ArrayList<>(borrowHistory);
    }

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public List<BorrowRecord> getBorrowHistory() { return borrowHistory; }
    public void setBorrowHistory(List<BorrowRecord> borrowHistory) {
        this.borrowHistory = new ArrayList<>(borrowHistory);
    }

    @Override
    public String toString() {
        return String.format("User{name='%s', age=%d}", name, age);
    }
}