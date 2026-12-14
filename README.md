# NotepadClone

A lightweight desktop text editor built with **Java Swing**.

## Features

- Create, open, save, and save-as text documents.
- UTF-8 file reading and writing.
- Warn before discarding unsaved changes.
- Confirm before overwriting an existing file.
- Cut, copy, paste, and select all.
- Customize text color, background color, font size, and font style.
- Keyboard shortcuts for common file and edit actions.
- File errors are shown in the UI instead of being silently ignored.

## Requirements

- JDK 8 or later
- Any Java IDE (VS Code with the Extension Pack for Java, IntelliJ IDEA, or Eclipse)

## Run

From the repository directory:

```bash
javac MyNotepadClone.java
java MyNotepadClone
```

The application uses only the Java standard library; no external dependencies are required.

## Notes

Documents are saved to the location selected by the user. The application does not upload or synchronize files.
