import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

public class QuizGUI extends JPanel {
    private static final long serialVersionUID = 1L;

    private final QuestionBank bank;
    private final AttemptStore history;
    private final ProgressReport progress;
    private final AIHelper ai;

    private final JButton beginnerButton = new JButton("Beginner Quiz");
    private final JButton advancedButton = new JButton("Advanced Quiz");
    private final JButton reportButton = new JButton("Progress Report");
    private final JButton reviewButton = new JButton("Review with AI");
    private final JButton cancelButton = new JButton("Cancel Quiz");
    private final JButton[] answerButtons = new JButton[4];
    private final JTextArea output = new JTextArea(15, 62);
    private final JLabel status = new JLabel("Choose a quiz to begin.");

    private QuizSession currentQuiz;
    private QuizSession lastQuiz;

    public QuizGUI(QuestionBank bank, AttemptStore history, ProgressReport progress, AIHelper ai) {
        super(new BorderLayout(0, 10));
        this.bank = bank;
        this.history = history;
        this.progress = progress;
        this.ai = ai;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel menu = new JPanel(new GridLayout(2, 2, 8, 6));
        menu.add(beginnerButton);
        menu.add(advancedButton);
        menu.add(reportButton);
        menu.add(reviewButton);
        add(menu, BorderLayout.NORTH);

        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        output.setMargin(new java.awt.Insets(10, 10, 10, 10));
        add(new JScrollPane(output), BorderLayout.CENTER);

        JPanel answers = new JPanel(new GridLayout(1, 5, 6, 0));
        for (int i = 0; i < answerButtons.length; i++) {
            int choice = i + 1;
            JButton button = new JButton(String.valueOf(choice));
            button.addActionListener(event -> answer(choice));
            answerButtons[i] = button;
            answers.add(button);
        }
        answers.add(cancelButton);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.add(answers, BorderLayout.NORTH);
        bottom.add(status, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        beginnerButton.addActionListener(event -> startQuiz(new BeginnerQuiz(bank)));
        advancedButton.addActionListener(event -> startQuiz(new AdvancedQuiz(bank)));
        reportButton.addActionListener(event -> showReport());
        reviewButton.addActionListener(event -> reviewAnswer());
        cancelButton.addActionListener(event -> {
            currentQuiz = null;
            setQuizControls(false);
            showText("Quiz cancelled. No attempt was saved.");
            status.setText("Choose a quiz to begin.");
        });

        setQuizControls(false);
        showText("Choose Beginner Quiz to practise Java.\n\n"
                + "A saved Beginner score of at least 70% unlocks Advanced.\n"
                + "Progress Report shows and saves your results.\n"
                + "Review with AI explains a mistake from your last completed quiz.");
    }

    private void startQuiz(QuizSession quiz) {
        if (!quiz.canStart(history)) {
            showText("Advanced quiz is locked. Score at least 70% in Beginner.");
            return;
        }
        currentQuiz = quiz;
        setQuizControls(true);
        status.setText("Choose the number of your answer.");
        showQuestion("");
    }

    private void showQuestion(String feedback) {
        showText(feedback + currentQuiz.getLevel() + " quiz\n"
                + "Question " + currentQuiz.getQuestionNumber() + " of "
                + currentQuiz.getTotalQuestions() + "\n\n"
                + currentQuiz.getCurrentQuestion().format());
    }

    private void answer(int choice) {
        Question question = currentQuiz.getCurrentQuestion();
        String feedback = currentQuiz.answer(choice) ? "Correct."
                : "Correct answer: " + question.getCorrectAnswer() + "\nTip: " + question.getTip();
        if (currentQuiz.hasNextQuestion()) {
            showQuestion(feedback + "\n\n");
            return;
        }
        finishQuiz(feedback);
    }

    private void finishQuiz(String feedback) {
        QuizAttempt result = currentQuiz.finish();
        lastQuiz = currentQuiz;
        currentQuiz = null;
        setQuizControls(false);

        String score = String.format(Locale.ROOT, "Score: %.0f%%.", result.getPercent());
        try {
            boolean wasUnlocked = history.isAdvancedUnlocked();
            history.save(result);
            String message = "Attempt saved.";
            if (!wasUnlocked && result.unlocksAdvanced()) {
                message += " Advanced quiz is now unlocked!";
            }
            showText(feedback + "\n\n" + score + "\n" + message);
        } catch (IOException e) {
            showText(feedback + "\n\n" + score + "\nCould not save the attempt.");
        }
        status.setText("Choose another quiz, view progress, or review a mistake.");
    }

    private void showReport() {
        String report = progress.build(history);
        showText(report);
        try {
            progress.save(report);
            status.setText("Report saved to data/progress_report.txt.");
        } catch (IOException e) {
            status.setText("Could not save the report. Check that data/ is writable.");
        }
    }

    private void reviewAnswer() {
        if (lastQuiz == null || lastQuiz.getMissedCount() == 0) {
            showText("There are no wrong answers from the last completed quiz in this session.");
            return;
        }

        int reviewIndex = 0;
        if (lastQuiz.getMissedCount() > 1) {
            String[] missed = new String[lastQuiz.getMissedCount()];
            for (int i = 0; i < missed.length; i++) {
                missed[i] = (i + 1) + ". " + lastQuiz.getMissedQuestion(i).getText();
            }
            JComboBox<String> list = new JComboBox<>(missed);
            int action = JOptionPane.showConfirmDialog(this, list, "Choose a wrong answer",
                    JOptionPane.OK_CANCEL_OPTION);
            if (action != JOptionPane.OK_OPTION) {
                return;
            }
            reviewIndex = list.getSelectedIndex();
        }

        Question question = lastQuiz.getMissedQuestion(reviewIndex);
        int choice = lastQuiz.getMissedChoice(reviewIndex);
        setMenuEnabled(false);
        showText(question.format() + "\nGetting an explanation...");
        status.setText("Review in progress.");

        SwingWorker<String, Void> review = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                try {
                    return "AI explanation: " + ai.ask(question.makeReviewPrompt(choice));
                } catch (AIServiceException e) {
                    return "AI explanation unavailable. " + e.getMessage()
                            + "\nCorrect answer: " + question.getCorrectAnswer()
                            + "\nBuilt-in explanation: " + question.getTip();
                }
            }

            @Override
            protected void done() {
                try {
                    showText(question.format() + "\n" + get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showText("Review interrupted.");
                } catch (ExecutionException e) {
                    showText("Could not finish the review.");
                } finally {
                    setMenuEnabled(true);
                    status.setText("Choose a quiz or review another mistake.");
                }
            }
        };
        review.execute();
    }

    private void showText(String text) {
        output.setText(text);
        output.setCaretPosition(0);
    }

    private void setQuizControls(boolean active) {
        setMenuEnabled(!active);
        for (JButton button : answerButtons) {
            button.setEnabled(active);
        }
        cancelButton.setEnabled(active);
    }

    private void setMenuEnabled(boolean enabled) {
        beginnerButton.setEnabled(enabled);
        advancedButton.setEnabled(enabled);
        reportButton.setEnabled(enabled);
        reviewButton.setEnabled(enabled);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                QuestionBank bank = new QuestionBank();
                bank.load(Path.of("questions.txt"));
                Path data = Files.createDirectories(Path.of("data"));
                AttemptStore history = new AttemptStore(data.resolve("attempts.txt"));
                history.load();

                JFrame window = new JFrame("Java Quiz Coach");
                window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                window.setContentPane(new QuizGUI(bank, history,
                        new ProgressReport(data.resolve("progress_report.txt")),
                        new AIHelper(Path.of("config.txt"), data.resolve("ai_log.txt"))));
                window.pack();
                window.setMinimumSize(window.getSize());
                window.setLocationRelativeTo(null);
                window.setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Could not start Java Quiz Coach. " + e.getMessage(),
                        "Java Quiz Coach", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
