import java.time.LocalDateTime;

/** Runs a quiz and keeps wrong answers available for review until the program exits. */
public class QuizSession {
    private final String level;
    private final QuestionBank bank;
    private final Question[] missedQuestions;
    private final int[] missedChoices;
    private int missedCount;

    public QuizSession(String level, QuestionBank bank) {
        this.level = level;
        this.bank = bank;
        missedQuestions = new Question[bank.getCount(level)];
        missedChoices = new int[missedQuestions.length];
    }

    /** Returns null when the user quits before finishing. */
    public QuizAttempt play(ConsoleInput input) {
        int total = bank.getCount(level);
        int correct = 0;
        long started = System.nanoTime();
        System.out.println("\n" + level + " quiz. Enter 0 to return without saving.");

        for (int i = 0; i < total; i++) {
            Question question = bank.getQuestion(level, i);
            System.out.println("\nQuestion " + (i + 1) + " of " + total);
            question.print();
            int selected = input.readNumber("Answer: ", 0, 4);
            if (selected <= 0) {
                System.out.println("Quiz cancelled. No attempt was saved.");
                return null;
            }

            if (question.isCorrect(selected)) {
                System.out.println("Correct.");
                correct++;
            } else {
                System.out.println("Correct answer: " + question.getCorrectAnswer());
                System.out.println("Tip: " + question.getTip());
                missedQuestions[missedCount] = question;
                missedChoices[missedCount] = selected;
                missedCount++;
            }
        }

        long seconds = (System.nanoTime() - started) / 1_000_000_000;
        return new QuizAttempt(LocalDateTime.now().withNano(0), level, correct, total, seconds);
    }

    public int getMissedCount() {
        return missedCount;
    }

    public Question getMissedQuestion(int index) {
        return missedQuestions[index];
    }

    public int getMissedChoice(int index) {
        return missedChoices[index];
    }
}
