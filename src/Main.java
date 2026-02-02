
import ServiceClass.LibraryService;
import ModelClass.Book;
import ModelClass.BorrowRecord;
import ModelClass.User;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== SMART LIBRARY SYSTEM ===\n");

        // --- Books ---
        Book b1 = new Book("1984", "George Orwell", 1949, 4.9, true);
        Book b2 = new Book("Animal Farm", "George Orwell", 1945, 4.8, false);
        Book b3 = new Book("Clean Code", "Robert Martin", 2008, 4.7, true);
        Book b4 = new Book("Effective Java", "Joshua Bloch", 2018, 4.9, true);
        Book b5 = new Book("The Pragmatic Programmer", "Andy Hunt", 1999, 4.6, true);
        Book b6 = new Book("Java Concurrency in Practice", "Brian Goetz", 2006, 4.5, false);

        List<Book> books = Arrays.asList(b1, b2, b3, b4, b5, b6);

        // --- Users ---
        User u1 = new User("Aydin", 25, Arrays.asList(
                new BorrowRecord(b1, LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 10)),
                new BorrowRecord(b3, LocalDate.of(2025, 10, 5), null)
        ));

        User u2 = new User("Leyla", 22, Arrays.asList(
                new BorrowRecord(b4, LocalDate.of(2025, 10, 2), LocalDate.of(2025, 10, 20)),
                new BorrowRecord(b6, LocalDate.of(2025, 10, 12), null)
        ));

        User u3 = new User("Murad", 28, Arrays.asList(
                new BorrowRecord(b5, LocalDate.of(2025, 9, 10), LocalDate.of(2025, 9, 25))
        ));

        List<User> users = Arrays.asList(u1, u2, u3);

        // --- Library Service ---
        LibraryService service = new LibraryService(books, users);

        //  Kitabları sırala
        service.sortBooks();

        //  Analizlər
        service.analyzeLibrary();

        //  Unikal müəlliflər
        service.uniqueAuthorsRead();

        //  Tövsiyə sistemi (Java 8 üçün helper metod ilə)
        service.testRecommendation(u1);
        service.testRecommendation(u2);
        service.testRecommendation(u3);

        // (Bonus): Top Reader of the Month
        service.testTopReader(10, 2025);
        service.testTopReader(9, 2025);

        System.out.println("\n=== SYSTEM ANALYSIS COMPLETE ===");
    }
}