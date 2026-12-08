import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.format.DateTimeParseException;

/** Loads and saves finished quizzes in an ordinary text file. */
public class AttemptStore {
    private final Path file;
    private QuizAttempt[] attempts = new QuizAttempt[20];
    private int count;

    public AttemptStore(Path file) {
        this.file = file;
    }

    /** A new installation starts without a results file. Invalid rows are skipped. */
    public void load() throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            int invalidRows = 0;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                try {
                    remember(QuizAttempt.fromFileLine(line));
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    invalidRows++;
                }
            }
            if (invalidRows > 0) {
                System.out.println("Skipped " + invalidRows + " invalid row(s) in attempts.txt.");
            }
        } catch (NoSuchFileException e) {
            // The first saved attempt creates the file.
        }
    }

    public void save(QuizAttempt attempt) throws IOException {
        String result = System.lineSeparator() + attempt.toFileLine() + System.lineSeparator();
        Files.writeString(file, result, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        remember(attempt);
    }

    /** Expands the plain array when the number of attempts exceeds its current size. */
    private void remember(QuizAttempt attempt) {
        if (count == attempts.length) {
            QuizAttempt[] larger = new QuizAttempt[attempts.length * 2];
            for (int i = 0; i < count; i++) {
                larger[i] = attempts[i];
            }
            attempts = larger;
        }

        attempts[count] = attempt;
        count++;
    }

    public boolean isAdvancedUnlocked() {
        for (int i = 0; i < count; i++) {
            if (attempts[i].unlocksAdvanced()) {
                return true;
            }
        }
        return false;
    }

    public int getCount() {
        return count;
    }

    public QuizAttempt getAttempt(int index) {
        return attempts[index];
    }
}
