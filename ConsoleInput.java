import java.util.Scanner;

/** Reads a whole line so the next menu never receives a leftover newline. */
public class ConsoleInput {
    private final Scanner keyboard;

    public ConsoleInput(Scanner keyboard) {
        this.keyboard = keyboard;
    }

    /** Returns -1 when input closes. Both menus and quizzes can then exit safely. */
    public int readNumber(String label, int min, int max) {
        while (true) {
            System.out.print(label);
            if (!keyboard.hasNextLine()) {
                return -1;
            }

            String line = keyboard.nextLine().trim();
            try {
                int number = Integer.parseInt(line);
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // The same range message below covers numbers and other input.
            }
            System.out.println("Please enter a number from " + min + " to " + max + ".");
        }
    }
}
