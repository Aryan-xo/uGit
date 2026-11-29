# ugit 🚀

`ugit` is a lightweight, simplified version of Git built entirely from scratch in pure Java. It has absolutely **zero external dependencies** and uses standard Java libraries for file I/O, zlib compression, and SHA-1 hashing. 

It replicates Git's internal object model (`Blob`, `Tree`, `Commit`) and uses a simple, readable JSON file (`.ugit/index.json`) for the staging area instead of Git's complex binary index format.

## Setup & Installation

Since `ugit` is written in Java, you need to compile the source files and run it via the provided `ugit.bat` wrapper script.

1. **Compile the Java files**
   Make sure you have a JDK installed (Java 8+). Run the following command in the project root to compile the classes:
   ```bash
   javac src/ugit/model/*.java src/ugit/storage/*.java src/ugit/commands/*.java src/ugit/Main.java
   ```

2. **Run it**

   macOS / Linux:
   ```bash
   java -cp src ugit.Main init
   # optional: alias ugit="java -cp $(pwd)/src ugit.Main"
   ```

   Windows: use the bundled `ugit.bat` wrapper (see below).

3. **Run ugit from anywhere (Windows)**
   To use `ugit` globally in any project folder:
   - Copy the absolute path to this `ugit` project folder (e.g., `C:\Users\YourName\Documents\ugit`).
   - Add this path to your system's `PATH` environment variable.
   - Now you can open a new terminal in any directory and type `ugit`!

## Commands List

`ugit` supports the core daily Git workflow commands, plus a few internal "plumbing" commands for educational purposes.

### Core Commands

- **`ugit init`**
  Initializes an empty `ugit` repository in the current directory. It creates the hidden `.ugit/` folder structure, including `objects/`, `refs/`, and the `HEAD` pointer.

- **`ugit status`**
  Displays the current state of your working directory. It compares your files on disk against the staging area (`index.json`) and the current commit to elegantly show you:
  - **Untracked files:** New files that haven't been added.
  - **Modified files:** Tracked files that have been changed but not staged.
  - **Staged files:** Changes ready to be committed.

- **`ugit add <file/dir>`**
  Adds a file (or recursively adds a directory) to the staging area. Behind the scenes, it hashes and compresses the file into a `Blob` object and updates `.ugit/index.json`. Use `ugit add .` to add all files in the current directory.

- **`ugit commit -m "Message"`**
  Takes everything currently staged in the index and saves it as a permanent snapshot. It builds a `Tree` of your directory structure, creates a `Commit` object linking to your parent commit, and updates your active branch pointer.

- **`ugit log`**
  Shows the commit history starting from your current `HEAD` and walking backward through the parent commits.

- **`ugit branch`**
  - **`ugit branch`** (no arguments): Lists all local branches and highlights the currently active branch with an asterisk (`*`).
  - **`ugit branch <branch-name>`**: Creates a new branch pointing to your current commit. 

- **`ugit checkout <branch/commit>`**
  Switches your working directory to match the specified branch or commit hash.
  *Warning: In this simplified version, checking out will overwrite and clean your working directory to exactly match the target commit!*

### Internal / Plumbing Commands

These commands expose how `ugit` works under the hood.

- **`ugit hash-object -w <file>`**
  Reads a file, wraps it in a Git Blob format, computes its SHA-1 hash, compresses it, saves it to `.ugit/objects/`, and prints the resulting hash.

- **`ugit cat-file -p <hash>`**
  Finds the compressed object in `.ugit/objects/` by its hash, decompresses it, and prints its raw, readable content to the terminal.

- **`ugit write-tree`**
  Reads the current staging area (`index.json`) and writes nested `Tree` objects into the object database representing the directory structure. Prints the root tree hash.
