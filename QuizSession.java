import java.time.LocalDateTime;

/** Runs a quiz and keeps wrong answers available for review until the program exits. */
public abstract class QuizSession {
    private final String level;
    private final QuestionBank bank;
    private final Question[] missedQuestions;
    private final int[] missedChoices;
    private final long started = System.nanoTime();
    private int answered;
    private int correct;
    private int missedCount;

    protected QuizSession(String level, QuestionBank bank) {
        this.level = level;
        this.bank = bank;
        missedQuestions = new Question[bank.getCount(level)];
        missedChoices = new int[missedQuestions.length];
    }

    public abstract boolean canStart(AttemptStore history);

    public String getLevel() {
        return level;
    }

    public int getTotalQuestions() {
        return missedQuestions.length;
    }

    public int getQuestionNumber() {
        return answered + 1;
    }

    public boolean hasNextQuestion() {
        return answered < getTotalQuestions();
    }

    public Question getCurrentQuestion() {
        return bank.getQuestion(level, answered);
    }

    public boolean answer(int selected) {
        Question question = getCurrentQuestion();
        boolean right = question.isCorrect(selected);
        if (right) {
            correct++;
        } else {
            missedQuestions[missedCount] = question;
            missedChoices[missedCount] = selected;
            missedCount++;
        }
        answered++;
        return right;
    }

    public QuizAttempt finish() {
        long seconds = (System.nanoTime() - started) / 1_000_000_000;
        return new QuizAttempt(LocalDateTime.now().withNano(0), level, correct, getTotalQuestions(), seconds);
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
