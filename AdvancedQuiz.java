public class AdvancedQuiz extends QuizSession {
    public AdvancedQuiz(QuestionBank bank) {
        super(QuestionBank.ADVANCED, bank);
    }

    @Override
    public boolean canStart(AttemptStore history) {
        return history.isAdvancedUnlocked();
    }
}
