# Java Quiz Coach

A WIX1002 project for Track 1, Student Learning & Education. A first-year student can practise Java offline and ask for a short explanation of a wrong answer. The project supports SDG 4 by making introductory programming practice reusable outside class.

## Run

Use JDK 11 or later. On Windows, extract the project and double-click `RunQuizGUI.bat` to open the Swing window. In VS Code, open the whole project folder and click **Run** above `main` in `QuizGUI.java`.

From a terminal in the project folder:

    javac -encoding UTF-8 -d build -sourcepath . QuizGUI.java
    java -cp build QuizGUI

Use `RunQuiz.bat` or run `Main.java` for the console version:

    javac -encoding UTF-8 -d build -sourcepath . Main.java
    java -cp build Main

Start with Beginner. A saved score of at least 70% unlocks Advanced. Both versions use the same question bank and saved attempts. Progress Report exports your results. Review with AI uses the mistakes from the last quiz completed in the current session.

## Inheritance and polymorphism

`BeginnerQuiz` and `AdvancedQuiz` extend `QuizSession`. They both override `canStart`. The menu and the Swing window call that method on a `QuizSession` reference. Beginner can start immediately, while Advanced checks the saved results.

## AI setup

Copy `config.example.txt` to `config.txt` in the project folder. Set the key, endpoint, and model for the AI service you use. Keep `config.txt` local. Complete a quiz with at least one wrong answer and choose **Review with AI** (option 4 in the console). A missing key or service error displays the built-in explanation.

## Text files

Files use UTF-8. questions.txt contains one question per line, with fields separated by a vertical bar: level, prompt, four options, correct option number (1 to 4), and explanation. Lines starting with # are comments.

The program creates data/ on startup. Each attempts.txt row stores the local date and time, level, correct answers, question count and elapsed seconds, separated by vertical bars. On restart the program reloads these scores. progress_report.txt contains the latest exported summary. ai_log.txt stores each displayed AI explanation with its timestamp.
