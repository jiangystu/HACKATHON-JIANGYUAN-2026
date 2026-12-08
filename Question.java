/** Holds one multiple-choice question and its built-in explanation. */
public class Question {
    private final String text;
    private final String[] choices;
    private final int correctChoice;
    private final String tip;

    public Question(String text, String[] choices, int correctChoice, String tip) {
        this.text = text;
        this.choices = choices;
        this.correctChoice = correctChoice;
        this.tip = tip;
    }

    public void print() {
        System.out.println(text);
        for (int i = 0; i < choices.length; i++) {
            System.out.println("  " + (i + 1) + ". " + choices[i]);
        }
    }

    public boolean isCorrect(int selected) {
        return selected == correctChoice;
    }

    public String getCorrectAnswer() {
        return choices[correctChoice - 1];
    }

    public String getTip() {
        return tip;
    }

    /** Sends only quiz content to the service. */
    public String makeReviewPrompt(int selected) {
        return "You are a first-year Java tutor. In plain English and under 80 words, "
                + "explain why the selected answer is wrong, why the correct answer is right, "
                + "and give one short study tip. Use these confirmed quiz facts.\n"
                + "Question: " + text + "\n"
                + "Selected answer: " + choices[selected - 1] + "\n"
                + "Correct answer: " + getCorrectAnswer() + "\n"
                + "Built-in explanation: " + tip;
    }
}
