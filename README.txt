Smart Quiz & Study Tutor - Java backend (Track 1)

Compile (from this folder):
  javac -d out src/smartquiz/*.java
Test the backend only:
  java -cp out smartquiz.BackendTest
(data/ folder with users.txt, questions.txt, results.txt is created on first run;
 default logins: Admin A001 / admin123, Student S001 / pass123)

Rules followed: Java only, no java.util imports, plain arrays + counters,
inheritance (User -> Student/Admin), custom exceptions, text-file I/O.
