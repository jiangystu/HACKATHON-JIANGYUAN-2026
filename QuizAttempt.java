import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Represents the saved result of a finished quiz. */
public class QuizAttempt {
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
