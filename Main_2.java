import java.io.*;
import java.nio.charset.StandardCharsets;

public class Main_2 {

    // Буферизований консольний ввід і вивід
    private static final BufferedReader CONSOLE_IN =
            new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
    private static final PrintWriter CONSOLE_OUT =
            new PrintWriter(new BufferedWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8)), true);

    public static void main(String[] args) throws IOException {
        try (BufferedWriter out = openOutput()) {
            CONSOLE_OUT.println("Вводьте текст. Завершення введення - Ctrl+Z (потім Enter).");

            int ch;
            while ((ch = CONSOLE_IN.read()) != -1) {
                if (ch == 26) break;   // символ Ctrl+Z (\u001A)
                out.write(ch);
            }
        }
        CONSOLE_OUT.println("\nЗапис завершено.");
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