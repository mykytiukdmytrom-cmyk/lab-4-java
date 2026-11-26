import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.Collator;
import java.util.*;
import java.util.regex.*;

public class Main {

    // Буферизований консольний ввід і вивід
    private static final BufferedReader CONSOLE_IN =
            new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
    private static final PrintWriter CONSOLE_OUT =
            new PrintWriter(new BufferedWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8)), true);

    // Слово: літери/цифри, можливі апостроф чи дефіс всередині
    private static final Pattern WORD =
            Pattern.compile("[\\p{L}\\p{N}]+(?:['’\\-][\\p{L}\\p{N}]+)*");

    public static void main(String[] args) throws IOException {
        // 1. Файл зі списком слів для пошуку
        CONSOLE_OUT.println("Файл зі списком слів для пошуку");
        Set<String> searchWords = new LinkedHashSet<>();
        try (BufferedReader in = openInput()) {
            String line;
            while ((line = in.readLine()) != null) {
                Matcher m = WORD.matcher(line);
                while (m.find()) {
                    searchWords.add(m.group().toLowerCase());
                }
            }
        }

        // 2. Файл з текстом, у якому шукаємо
        CONSOLE_OUT.println(" Файл з текстом для аналізу");
        Map<String, Integer> counts = new HashMap<>();
        for (String w : searchWords) counts.put(w, 0);

        Collator collator = Collator.getInstance(new Locale("uk", "UA"));
        Set<String> textWords = new TreeSet<>(collator); // відсортовано, без дублікатів

        try (BufferedReader in = openInput()) {
            String line;
            while ((line = in.readLine()) != null) {
                Matcher m = WORD.matcher(line);
                while (m.find()) {
                    String token = m.group().toLowerCase();
                    textWords.add(token);
                    Integer c = counts.get(token);
                    if (c != null) counts.put(token, c + 1);
                }
            }
        }

        // 3. Вивід на консоль: слова пошуку за спаданням кількості входжень
        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(counts.entrySet());
        sorted.sort((a, b) -> {
            int cmp = Integer.compare(b.getValue(), a.getValue());
            return cmp != 0 ? cmp : collator.compare(a.getKey(), b.getKey());
        });

        CONSOLE_OUT.println("\nСлова та кількість входжень (за спаданням):");
        for (Map.Entry<String, Integer> e : sorted) {
            CONSOLE_OUT.println(e.getKey() + " - " + e.getValue());
        }
        CONSOLE_OUT.flush();

        // 4. Запис у файл відсортованого списку слів тексту без дублікатів
        CONSOLE_OUT.println("\n Вихідний файл ");
        try (BufferedWriter out = openOutput()) {
            for (String w : textWords) {
                out.write(w);
                out.newLine();
            }
        }
        CONSOLE_OUT.println("Результат записано.");
    }

    /** Запитує шлях з консолі; якщо файлу немає - повідомляє і запитує знову. */
    private static BufferedReader openInput() throws IOException {
        while (true) {
            String path = ask("Введіть шлях до вхідного файлу: ");
            try {
                return new BufferedReader(new InputStreamReader(
                        new FileInputStream(path), StandardCharsets.UTF_8));
            } catch (FileNotFoundException e) {
                CONSOLE_OUT.println("Помилка: файл \"" + path + "\" не знайдено. Спробуйте ще раз.");
            }
        }
    }

    /** Запитує шлях; якщо файлу немає - пропонує створити; якщо є - перезапис або дописування. */
    private static BufferedWriter openOutput() throws IOException {
        while (true) {
            String path = ask("Введіть шлях до вихідного файлу: ");
            File file = new File(path);
            boolean append = false;

            if (!file.exists()) {
                CONSOLE_OUT.println("Файл \"" + path + "\" не існує.");
                String ans = ask("Створити файл? (т/н): ");
                if (!ans.equalsIgnoreCase("т") && !ans.equalsIgnoreCase("y")) {
                    continue;
                }
            } else {
                String mode = ask("Файл існує. 1 - перезаписати, 2 - дописати в кінець: ");
                append = mode.equals("2");
            }

            try {
                return new BufferedWriter(new OutputStreamWriter(
                        new FileOutputStream(file, append), StandardCharsets.UTF_8));
            } catch (IOException e) {
                CONSOLE_OUT.println("Не вдалося відкрити/створити файл: " + e.getMessage());
            }
        }
    }

    private static String ask(String prompt) throws IOException {
        CONSOLE_OUT.print(prompt);
        CONSOLE_OUT.flush();
        String s = CONSOLE_IN.readLine();
        if (s == null) throw new EOFException("Ввід завершено.");
        return s.trim();
    }
}