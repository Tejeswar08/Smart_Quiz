Smart Quiz & Study Tutor - Track 1 (Java backend + Swing GUI)

Compile (from this folder):
  mkdir out
  javac -d out src/smartquiz/*.java
Run the program (GUI):
  java -cp out smartquiz.Main
(Optional) test backend only:
  java -cp out smartquiz.BackendTest

The data/ folder (users.txt, questions.txt, results.txt) is created on first run.
Default logins: Admin A001 / admin123   Student S001 / pass123

Rules followed: Java backend, Swing GUI, no java.util imports, plain arrays with
counters, inheritance (User -> Student/Admin), custom exceptions, text-file I/O.
