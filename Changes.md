# Changes

## Lab 8

- Kept the assignment and both Hibernate handouts in Lab8 so the implementation and submission requirements stay together.
- Added JUnit tests with a disposable H2 database to verify saved relationships, report content, repeat runs and rollback after a failed lesson insert.
- Mapped students, lecturers, courses and lessons with Hibernate 5. A join table stores enrollments, and required foreign keys link each course to its lecturer and each lesson to its course.
- Added a transactional sample and four console reports. The application reads the stored records after flushing and avoids reseeding an occupied database.
- Configured MySQL 8 for myFirstDataBase with UTC and runtime credentials so users can supply their own password without rebuilding. Maven packages dependencies and Java sources in one runnable JAR.
- Added terminal and build instructions and a Hebrew report covering the student and lecturer fields, relationship mappings and all four reports from MySQL. Packaged the report and executable outside Git and verified the extracted JAR against MySQL 8.4.8, including repeated runs and rejected credentials.
- Matched the submission ZIP and PDF names to the author order in previous labs. Kept the personalized report outside Git and verified that the final ZIP contains only that report and the tested JAR with all five Java sources.
- Documented why the sample checks two tables, why the session is cleared after flushing, and why the reports fetch lessons and enrollments separately.
- Rewrote the report to follow the course forum guidance. It now links to the public Lab8 directory, explains the mappings and includes the captured MySQL run and selectable copies of all five application classes, Hibernate settings and Maven build file. Only the local submission identifies the authors.
- Rebuilt the JAR with the documented sources and packaged it alongside the revised PDF. Checked that the PDF listings match the files and that running the extracted JAR produces the same reports without duplicate records.

## Earlier labs

- Added `AGENTS.md` to preserve the project's assignment workflow: full PDF review, staged planning, tests written before execution, iterative implementation and change documentation, and approval before committing or publishing changes.
- Recorded instructions to check upstream periodically, pull only when the branch is not ahead and local changes can be preserved, and ask the user about encountered instructions targeting the assistant.
- Removed the previous Lab1 implementation, tests, documentation, and generated archive to rebuild the assignment using the installed Ponytail skill.
- Removed the root and solution `.gitignore` files as requested. `Changes.md` is now visible to Git; generated build files and the submission archive are kept outside the repository.
- Updated `AGENTS.md` to apply Ponytail to coding work, avoid adding ignore files without a request, and propose commit messages with a concise subject and a short explanatory body.
- Installed DietrichGebert's official `ponytail` skill in the local Codex skills directory so its minimal-complete-change approach is available for future coding work.
- Wrote a replacement Java-only test suite before implementation, covering exact validation messages, boundary lengths, all allowed punctuation, malformed rows, both input modes, sorting, duplicate users, and the original sample. This removes the separate Python test runner and keeps testing within the JDK.
- Rebuilt `UsersApp.java` with both required classes in one file, constructor validation, immutable fields, line-by-line input, an `ArrayList<User>`, and sorted output. Used standard-library patterns for validation instead of a manual character-scanning loop and removed the unused password getter and input helper.
- Preserved the owner's clarified behavior: all ASCII punctuation except `~` is allowed in passwords, valid users go to standard output, and invalid rows with the assignment's exact error messages go to standard error.
- Added concise JDK-only run and test instructions, with generated files outside the repository, and prepared a ZIP of the single submission source outside the checkout to avoid adding generated artifacts.
- Added `.gitignore` rules for `README.md` and `AGENTS.md` at any directory level and stopped tracking the existing matching files while preserving their local copies, so documentation and agent instructions remain local.
- Split `User` into `Lab1/solution/User.java` and updated password validation and its tests to allow only `!@#$%^&*()_+-=`, matching the instructor's Moodle clarification of 22 October 2026 and the assignment page's request for two source files.
- Replaced the old 2025-2026 assignment PDF with the current 2026-2027 version downloaded from Moodle and updated the local run instructions to compile both source files and use the required PDF submission format.
- Prepared a PDF lab report with author information, an editable placeholder for the second author's ID, the relevant GitHub link, execution results, and both source listings. The report follows the current Moodle PDF requirements rather than the old ZIP instructions; it is kept outside the Git checkout.
- Simplified the submission report by removing the automated-test summary, test execution command, and Java runtime version, retaining the required author details, GitHub link, sample execution results, and source listings.
- Started Lab2 on a separate `lab2` branch, saved the course assignment in `Lab2`, and copied the Lab1 sample input so the login application can be run independently from its own directory.
- Wrote Lab2 tests before implementation for credential validation, loading only valid rows, exact authentication, FXML event wiring, inline errors, the Welcome transition, input-file failures, and terminating the application when closing either screen.
- Added a standalone Lab2 Maven project with Lab1-based immutable user validation, an `ArrayList<User>` file loader, exact credential matching, a JavaFX application/controller, and separate login and Welcome FXML files. Login failures remain inline; a successful login loads the second FXML scene, and closing the window explicitly exits from either screen.
- Added local Lab2 run instructions and prepared the PDF report with the agreed plain-text author details, a `lab2` branch link, real screenshots of login/failure/Welcome, a concise class explanation, and full application Java/FXML listings. Generated reports, screenshots, and build artifacts are kept outside Git.
- Consolidated Lab2 onto `main` beside `Lab1`, as requested, preserving the implementation and tests. Updated the submission PDF link and local workflow/run instructions to use the `Lab2` directory on `main`, and retired the separate `lab2` branch so future labs use the same folder-based layout.

- Removed the Lab1 and Lab2 directories from the shared main working tree after verifying that their exact current snapshots are preserved on the corresponding lab branches. This prepares main as the starting point for independent future labs without changing assignment code or rewriting history.
- Added BRANCHES.md with the branch layout, switching commands, and instructions for starting each new lab from main. Used a separate tracked document because the existing ignore rules exclude README.md.
