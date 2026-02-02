package ServiceClass;
import ModelClass.Book;
import ModelClass.BorrowRecord;
import ModelClass.User;

import java.util.*;
import java.util.stream.Collectors;
import java.time.LocalDate;


public class LibraryService {
    private final List<Book> books;
    private final List<User> users;

    public LibraryService(List<Book> books, List<User> users) {
        this.books = new ArrayList<>(books);
        this.users = new ArrayList<>(users);
    }

    //Lambda və Comparator chaining
    public void sortBooks() {
        System.out.println("�� Sorted Books:");

        books.sort(Comparator
                .comparing(Book::getRating)
                .thenComparing(Book::getYear)
                .thenComparing(Book::getTitle)
                .reversed()
        );

        books.forEach(b -> System.out.println("• " + b));
        System.out.println();
    }

    // Stream API analizləri
    public void analyzeLibrary() {
        System.out.println("�� Library Analysis:");

        // Ortalama rating
        double averageRating = books.stream()
                .mapToDouble(Book::getRating)
                .average()
                .orElse(0.0);
        System.out.println("Average Rating: " + averageRating);

        //  2000-dən sonra və mövcud olan kitablar
        List<Book> availableAfter2000 = books.stream()
                .filter(b -> b.getYear() > 2000 && b.isAvailable())
                .collect(Collectors.toList());
        System.out.println("Available after 2000: " + availableAfter2000);

        //  Ən çox götürülən kitab
        Map<String, Long> borrowCounts = users.stream()
                .flatMap(u -> u.getBorrowHistory().stream())
                .map(r -> r.getBook().getTitle())
                .collect(Collectors.groupingBy(
                        title -> title,
                        Collectors.counting()
                ));

        // Java 8 üçün alternativ (max tapmaq)
        Optional<Map.Entry<String, Long>> mostBorrowed = borrowCounts.entrySet()
                .stream()
                .max(Comparator.comparing(Map.Entry::getValue));

        System.out.print("Most borrowed book: ");
        if (mostBorrowed.isPresent()) {
            Map.Entry<String, Long> entry = mostBorrowed.get();
            System.out.println(entry.getKey() + " (" + entry.getValue() + " times)");
        } else {
            System.out.println("None");
        }

        // Hal-hazırda oxunan kitablar (returnedDate == null)
        System.out.println("Currently reading:");
        users.forEach(user -> {
            List<Book> currentlyReading = user.getBorrowHistory().stream()
                    .filter(r -> r.getReturnedDate() == null)
                    .map(BorrowRecord::getBook)
                    .collect(Collectors.toList());

            System.out.println("  " + user.getName() + " -> " + currentlyReading);
        });

        //Müəlliflərə görə qruplaşdırma (1950-dən sonra)

        Map<String, List<Book>> booksByAuthorAfter1950 = books.stream()
                .filter(b -> b.getYear() > 1950)
                .collect(Collectors.groupingBy(Book::getAuthor));

        System.out.println("Books grouped by author (after 1950):");
        booksByAuthorAfter1950.forEach((author, bookList) ->
                System.out.println("  " + author + " -> " + bookList)
        );
        System.out.println();
    }

    //  Optional istifadə - tövsiyə sistemi
    public Optional<Book> findRecommendedBookForUser(User user) {
        // Əgər user-in borrowHistory boşdursa
        if (user == null || user.getBorrowHistory() == null || user.getBorrowHistory().isEmpty()) {
            return Optional.empty();
        }

        // Ən çox oxuduğu müəllifi tap
        Map<String, Long> authorCount = user.getBorrowHistory().stream()
                .map(r -> r.getBook().getAuthor())
                .collect(Collectors.groupingBy(
                        author -> author,
                        Collectors.counting()
                ));

        Optional<String> favoriteAuthor = authorCount.entrySet().stream()
                .max(Comparator.comparing(Map.Entry::getValue))
                .map(Map.Entry::getKey);

        if (!favoriteAuthor.isPresent()) {
            return Optional.empty();
        }

        // Həmin müəllifin ən yüksək rating-li mövcud kitabını tap
        return books.stream()
                .filter(b -> b.getAuthor().equals(favoriteAuthor.get()))
                .filter(Book::isAvailable)
                .max(Comparator.comparingDouble(Book::getRating));
    }

    //  FlatMap və Collectors - unikal müəlliflər
    public void uniqueAuthorsRead() {
        Set<String> uniqueAuthors = users.stream()
                .flatMap(u -> u.getBorrowHistory().stream())
                .map(r -> r.getBook().getAuthor())
                .collect(Collectors.toSet());

        System.out.println("�� Authors read by users: " + uniqueAuthors);
        System.out.println();
    }

    // (Bonus): Top Reader of the Month
    public Optional<User> findTopReaderOfMonth(int month, int year) {
        return users.stream()
                .filter(user -> user.getBorrowHistory().stream()
                        .anyMatch(r ->
                                r.getBorrowedDate().getMonthValue() == month &&
                                        r.getBorrowedDate().getYear() == year
                        )
                )
                .max(Comparator.comparingLong(user ->
                        user.getBorrowHistory().stream()
                                .filter(r ->
                                        r.getBorrowedDate().getMonthValue() == month &&
                                                r.getBorrowedDate().getYear() == year
                                )
                                .count()
                ));
    }

    // Helper method for testing recommendations
    public void testRecommendation(User user) {
        System.out.println("�� Recommendation for " + user.getName() + ":");
        Optional<Book> recommendation = findRecommendedBookForUser(user);

        // Java 8 üçün ifPresentOrElse alternativi
        if (recommendation.isPresent()) {
            System.out.println("Recommended: " + recommendation.get());
        } else {
            System.out.println("No recommendation available.");
        }
    }

    // Helper method for testing top reader
    public void testTopReader(int month, int year) {
        System.out.println("\n�� Top Reader of Month " + month + "/" + year + ":");
        Optional<User> topReader = findTopReaderOfMonth(month, year);

        if (topReader.isPresent()) {
            System.out.println("Top Reader: " + topReader.get().getName());
        } else {
            System.out.println("No reader found.");
        }
    }
}