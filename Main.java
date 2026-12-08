import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

/** Starts Java Quiz Coach from the project folder. */
public class Main {
    public static void main(String[] args) {
        Path dataFolder = Path.of("data");

        try (Scanner keyboard = new Scanner(System.in)) {
            QuestionBank bank = new QuestionBank();
            bank.load(Path.of("questions.txt"));
            java.nio.file.Files.createDirectories(dataFolder);
            AttemptStore history = new AttemptStore(dataFolder.resolve("attempts.txt"));
            history.load();

            ConsoleMenu menu = new ConsoleMenu(new ConsoleInput(keyboard), bank, history,
                    new ProgressReport(dataFolder.resolve("progress_report.txt")),
                    new AIHelper(Path.of("config.txt"), dataFolder.resolve("ai_log.txt")));
            menu.run();
        } catch (IOException e) {
            System.out.println("Could not start Java Quiz Coach. " + e.getMessage());
            System.out.println("Run the program from the project folder with its data directory.");
        }
    }
}

