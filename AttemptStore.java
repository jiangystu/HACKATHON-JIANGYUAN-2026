import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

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

/** Represents the saved result of a finished quiz. */
class QuizAttempt {
    private final LocalDateTime finishedAt;
    private final String level;
    private final int correct;
    private final int total;
    private final long seconds;

    public QuizAttempt(LocalDateTime finishedAt, String level, int correct, int total, long seconds) {
        if ((!QuestionBank.BEGINNER.equals(level) && !QuestionBank.ADVANCED.equals(level))
                || total < 1 || total > 50 || correct < 0 || correct > total || seconds < 0) {
            throw new IllegalArgumentException("Invalid quiz result.");
        }
        this.finishedAt = finishedAt;
        this.level = level;
        this.correct = correct;
        this.total = total;
        this.seconds = seconds;
    }

    /** Compares whole numbers so scores around 70% are never rounded into a pass. */
    public boolean unlocksAdvanced() {
        return QuestionBank.BEGINNER.equals(level) && correct * 100 >= total * 70;
    }

    public String getLevel() {
        return level;
    }

    public double getPercent() {
        return 100.0 * correct / total;
    }

    public String describe() {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format(Locale.ROOT, "%s  %-8s  %d/%d (%.0f%%)  %d s",
                finishedAt.format(format), level, correct, total, getPercent(), seconds);
    }

    public String toFileLine() {
        return finishedAt + "|" + level + "|" + correct + "|" + total + "|" + seconds;
    }

    public static QuizAttempt fromFileLine(String line) {
        String[] fields = line.split("\\|", -1);
        if (fields.length != 5) {
            throw new IllegalArgumentException("Invalid quiz result row.");
        }
        return new QuizAttempt(LocalDateTime.parse(fields[0]), fields[1],
                Integer.parseInt(fields[2]), Integer.parseInt(fields[3]), Long.parseLong(fields[4]));
    }
}
