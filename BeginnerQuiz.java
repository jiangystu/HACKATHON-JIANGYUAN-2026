public class BeginnerQuiz extends QuizSession {
    public BeginnerQuiz(QuestionBank bank) {
        super(QuestionBank.BEGINNER, bank);
    }

    @Override
    public boolean canStart(AttemptStore history) {
        return true;
    }
}
