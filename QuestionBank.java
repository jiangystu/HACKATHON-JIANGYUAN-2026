import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Loads the beginner and advanced questions into two plain arrays. */
public class QuestionBank {
    public static final String BEGINNER = "Beginner";
    public static final String ADVANCED = "Advanced";
    private final Question[] beginner = new Question[50];
    private final Question[] advanced = new Question[50];
    private int beginnerCount;
    private int advancedCount;

    /** A question row contains its level, prompt, four choices, answer number and tip. */
    public void load(Path file) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                try {
                    addQuestion(line.split("\\|", -1));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Invalid question on line " + lineNumber + ".", e);
                }
            }
        }

        if (beginnerCount == 0 || advancedCount == 0) {
            throw new IOException("The question file needs questions for both levels.");
        }
    }

    private void addQuestion(String[] fields) {
        if (fields.length != 8) {
            throw new IllegalArgumentException();
        }
        for (int i = 0; i < fields.length; i++) {
            fields[i] = fields[i].trim();
            if (fields[i].isEmpty()) {
                throw new IllegalArgumentException();
            }
        }

        int answer = Integer.parseInt(fields[6]);
        if (answer < 1 || answer > 4) {
            throw new IllegalArgumentException();
        }

        String[] choices = {fields[2], fields[3], fields[4], fields[5]};
        Question question = new Question(fields[1], choices, answer, fields[7]);
        if (BEGINNER.equals(fields[0]) && beginnerCount < beginner.length) {
            beginner[beginnerCount] = question;
            beginnerCount++;
        } else if (ADVANCED.equals(fields[0]) && advancedCount < advanced.length) {
            advanced[advancedCount] = question;
            advancedCount++;
        } else {
            throw new IllegalArgumentException();
        }
    }

    public Question getQuestion(String level, int index) {
        return BEGINNER.equals(level) ? beginner[index] : advanced[index];
    }

    public int getCount(String level) {
        return BEGINNER.equals(level) ? beginnerCount : advancedCount;
    }
}
