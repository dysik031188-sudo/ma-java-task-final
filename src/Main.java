import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

// 1. Класс для книги
class Book implements Comparable<Book> {
    private final String title;
    private final int year;
    private final int pages;

    public Book(String title, int year, int pages) {
        this.title = title;
        this.year = year;
        this.pages = pages;
    }

    public int getYear() { return year; }
    public int getPages() { return pages; }

    @Override
    public int compareTo(Book o) {
        return Integer.compare(this.pages, o.pages);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Book book = (Book) o;
        return year == book.year && pages == book.pages && Objects.equals(title, book.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, year, pages);
    }

    @Override
    public String toString() {
        return String.format("'%s' (%d г., %d стр.)", title, year, pages);
    }
}

// 2. Класс для студента
class Student {
    private final String name;
    private final List<Book> books;

    public Student(String name, List<Book> books) {
        this.name = name;
        this.books = books;
    }

    public List<Book> getBooks() {
        return books;
    }

    @Override
    public String toString() {
        return "Студент: " + name;
    }
}

// 3. Основной класс
public class Main {
    public static void main(String[] args) {
        try {
            // ШАГ 3: Чтение файла и заполнение List<Student>
            List<Student> students = Files.lines(Paths.get("data.txt"))
                    .map(line -> {
                        String[] parts = line.split("\\|");
                        String studentName = parts[0];
                        // Явно указываем List<Book> для предотвращения ошибок типизации
                        List<Book> bookList = Arrays.stream(parts[1].split(";"))
                                .map(bookString -> {
                                    String[] bData = bookString.split(",");
                                    return new Book(
                                            bData[0].trim(),
                                            Integer.parseInt(bData[1].trim()),
                                            Integer.parseInt(bData[2].trim())
                                    );
                                })
                                .collect(Collectors.toList());
                        return new Student(studentName, bookList);
                    })
                    .collect(Collectors.toList());

            // ШАГ 4: Один стрим по всем условиям задачи
            System.out.println("--- Выполнение требований задачи ---");

            String output = students.stream()
                    .peek(System.out::println)                          // 1. Вывести студента
                    .map(Student::getBooks)                             // 2. Получить список книг
                    .flatMap(List::stream)                              // 3. Получить книги (развернуть)
                    .sorted()                                           // 4. Сортировать по страницам
                    .distinct()                                         // 5. Уникальные книги
                    .filter(book -> book.getYear() > 2000)              // 6. После 2000 года
                    .limit(3)                                           // 7. Ограничить на 3
                    .map(Book::getYear)                                 // 8. Получить годы выпуска
                    .findAny()                                          // 9. Метод короткого замыкания (Optional)
                    .map(year -> "Год найденной книги: " + year)        // 10. Получение значения из Optional
                    .orElse("Подходящая книга отсутствует");            // 11. Вывод если ничего не найдено

            System.out.println("------------------------------------");
            System.out.println(output);

        } catch (Exception e) {
            System.err.println("Произошла ошибка! Проверьте наличие и формат файла data.txt");
            e.printStackTrace();
        }
    }
}