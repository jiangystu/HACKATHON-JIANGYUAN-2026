import java.io.IOException;
import java.util.Locale;

/** Presents the four student actions and coordinates their work. */
public class ConsoleMenu {
    private final ConsoleInput input;
    private final QuestionBank bank;
    private final AttemptStore history;
    private final ProgressReport progress;
    private final AIHelper ai;
    private QuizSession lastQuiz;

    public ConsoleMenu(ConsoleInput input, QuestionBank bank, AttemptStore history,
            ProgressReport progress, AIHelper ai) {
        this.input = input;
        this.bank = bank;
        this.history = history;
        this.progress = progress;
        this.ai = ai;
    }

    public void run() {
        while (true) {
            System.out.println("\n=== Java Quiz Coach ===");
            System.out.println("1. Start beginner quiz");
            System.out.println("2. Start advanced quiz");
            System.out.println("3. View and save progress report");
            System.out.println("4. Review a wrong answer with AI");
            System.out.println("0. Exit");

            int option = input.readNumber("Choose: ", 0, 4);
            if (option <= 0) {
                System.out.println("Goodbye!");
                return;
            }

            switch (option) {
                case 1:
                    startQuiz(QuestionBank.BEGINNER);
                    break;
                case 2:
                    if (history.isAdvancedUnlocked()) {
                        startQuiz(QuestionBank.ADVANCED);
                    } else {
                        System.out.println("Advanced quiz is locked. Score at least 70% in Beginner.");
                    }
                    break;
                case 3:
                    showProgress();
                    break;
                case 4:
                    reviewWrongAnswer();
                    break;
                default:
                    break;
            }
        }
    }

    private void startQuiz(String level) {
        QuizSession session = new QuizSession(level, bank);
        QuizAttempt result = session.play(input);
        if (result == null) {
            return;
        }

        lastQuiz = session;
        System.out.printf(Locale.ROOT, "\nScore: %.0f%%.\n", result.getPercent());
        try {
            boolean wasUnlocked = history.isAdvancedUnlocked();
            history.save(result);
            System.out.println("Attempt saved.");
            if (!wasUnlocked && result.unlocksAdvanced()) {
                System.out.println("Advanced quiz is now unlocked!");
            }
        } catch (IOException e) {
            System.out.println("Could not save the attempt. Check that data/ is writable.");
        }
    }

    private void showProgress() {
        String report = progress.build(history);
        System.out.println("\n" + report);
        try {
            progress.save(report);
            System.out.println("Report saved to data/progress_report.txt.");
        } catch (IOException e) {
            System.out.println("Could not save the report. Check that data/ is writable.");
        }
    }

    private void reviewWrongAnswer() {
        if (lastQuiz == null || lastQuiz.getMissedCount() == 0) {
            System.out.println("There are no wrong answers from the last completed quiz in this session.");
            return;
        }

        for (int i = 0; i < lastQuiz.getMissedCount(); i++) {
            System.out.println("\nReview item " + (i + 1));
            lastQuiz.getMissedQuestion(i).print();
        }
        int number = input.readNumber("Review item (0 to go back): ", 0, lastQuiz.getMissedCount());
        if (number <= 0) {
            return;
        }

        Question question = lastQuiz.getMissedQuestion(number - 1);
        int selected = lastQuiz.getMissedChoice(number - 1);
        System.out.println("Getting an explanation...");
        try {
            String reply = ai.ask(question.makeReviewPrompt(selected));
            System.out.println("AI explanation: " + reply);
        } catch (AIServiceException e) {
            System.out.println("AI explanation unavailable. " + e.getMessage());
            System.out.println("Correct answer: " + question.getCorrectAnswer());
            System.out.println("Built-in explanation: " + question.getTip());
        }
    }
}
