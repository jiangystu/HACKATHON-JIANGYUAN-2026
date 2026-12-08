import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/** Builds the same progress summary for the screen and for the exported report. */
public class ProgressReport {
    private final Path file;

    public ProgressReport(Path file) {
        this.file = file;
    }

    public String build(AttemptStore history) {
        StringBuilder report = new StringBuilder("JAVA QUIZ COACH - PROGRESS\n");
        report.append("Saved attempts: ").append(history.getCount()).append('\n');
        appendBestScore(report, history, QuestionBank.BEGINNER);
        appendBestScore(report, history, QuestionBank.ADVANCED);
        report.append("Advanced quiz: ");
        report.append(history.isAdvancedUnlocked() ? "unlocked" : "locked (70% beginner score needed)");
        report.append('\n');

        if (history.getCount() > 0) {
            report.append("\nAttempt history (newest saved first)\n");
            for (int i = history.getCount() - 1; i >= 0; i--) {
                report.append(history.getAttempt(i).describe()).append('\n');
            }
        }
        return report.toString();
    }

    private void appendBestScore(StringBuilder report, AttemptStore history, String level) {
        double best = -1;
        for (int i = 0; i < history.getCount(); i++) {
            QuizAttempt attempt = history.getAttempt(i);
            if (level.equals(attempt.getLevel()) && attempt.getPercent() > best) {
                best = attempt.getPercent();
            }
        }
        report.append(level).append(" best: ");
        report.append(best < 0 ? "No attempts" : String.format(Locale.ROOT, "%.0f%%", best));
        report.append('\n');
    }

    public void save(String report) throws IOException {
        Files.writeString(file, report);
    }
}
