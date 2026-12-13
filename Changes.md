# Changes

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

## Lab 7
- Adapted the client, server and entities modules from https://github.com/DorKovachi/OCSFwarningApp (c20855b) with the original OCSF sources. Added the assignment and design-pattern slides to keep the requirements beside the implementation.
- Added game and socket tests for turn ownership, illegal moves, victory, draws, stale requests, a full game and replacement players.
- Made the server assign marks and starting turns independently and validate moves against a versioned board so clients cannot overwrite each other's moves.
- Connected the JavaFX address form and game board to OCSF via EventBus. Each client receives its own mark and displays the shared game state on the JavaFX thread.
- Configured Maven to package client.jar and server.jar with their dependencies for standalone use. The client includes Windows JavaFX libraries.
- Added regression tests for pasted connection details and for interrupted, invalid and stalled handshakes so a connection check cannot silently disable the game.
- Isolated failed OCSF handshakes in a connection factory and closed silent sockets after five seconds so the listener can accept the next player. The framework sources remain unchanged.
- Changed both defaults to TCP 7300 to avoid conflicts with the previous server. Added a copyable address list on double-click, labeled the Tailscale interface, and let the JavaFX client accept a pasted host and port.
- Added a ten-second login deadline and specific connection errors so players can retry, and limited deserialization in each executable to the expected game message when no JVM filter is already configured.
- Rebuilt the Windows client and server JARs and added START-HERE.txt with separate host and guest steps, connection checks and an optional private TCP forward for restrictive networks.
- Added tests for invitation parsing, encrypted frames, direction checks and altered or malformed data to protect games carried by a shared relay.
- Added private L7 invites and an encrypted MQTT relay over TLS so the guest can join from another network without configuring a VPN or router. Packaged Eclipse Paho in both JARs, retained direct play and carried OCSF through loopback sockets.
- Grouped small serialization writes before forwarding them to reduce move latency, disabled the unused port for invite joins and replaced the VPN guide with host and guest startup instructions.
