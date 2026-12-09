# Java Quiz Coach

A WIX1002 console project for Track 1, Student Learning & Education. A first-year student can practise Java offline and ask for a short explanation of a wrong answer. The project supports SDG 4 by making introductory programming practice reusable outside class.

## Run

Open the repository folder in VS Code. In its terminal, run these commands with JDK 11 or later.

    javac -encoding UTF-8 -d build -sourcepath . Main.java
    java -cp build Main

Start with the beginner quiz. A saved score of at least 7/10 unlocks Advanced. Enter 0 during a quiz to cancel it. Option 3 exports your progress. Option 4 reviews mistakes from the last quiz completed in the current session.

## AI setup

Copy config.example.txt to config.txt beside Main.java. Enter your own API key and a model enabled for that key. Keep config.txt local. The default endpoint uses ILMU chat completions. Complete a quiz with a wrong answer and choose option 4 to try it. A missing key or service error displays the built-in explanation and returns you to the menu.

## Text files

Files use UTF-8. questions.txt contains one question per line, with fields separated by a vertical bar: level, prompt, four options, correct option number (1 to 4), and explanation. Lines starting with # are comments.

The program creates data/ on startup. Each attempts.txt row stores the local date and time, level, correct answers, question count and elapsed seconds, separated by vertical bars. On restart the program reloads these scores. progress_report.txt contains the latest exported summary. ai_log.txt stores each displayed AI explanation with its timestamp.
