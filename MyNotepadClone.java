import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * A small desktop text editor built with Java Swing.
 * File content is read and written as UTF-8.
 */
public class MyNotepadClone {
    private final JFrame frame;
    private final JTextArea textArea;
    private Path currentFile;
    private boolean dirty;

    public MyNotepadClone() {
        frame = new JFrame("My Notepad Clone");
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.setMinimumSize(new Dimension(520, 360));
        frame.setSize(800, 560);
        frame.setLocationRelativeTo(null);

        textArea = new JTextArea();
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setTabSize(4);
        textArea.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { markDirty(); }
            public void removeUpdate(DocumentEvent e) { markDirty(); }
            public void changedUpdate(DocumentEvent e) { markDirty(); }
        });

        frame.add(new JScrollPane(textArea), BorderLayout.CENTER);
        frame.setJMenuBar(createMenuBar());
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) { exitApp(); }
        });
        updateTitle();
        frame.setVisible(true);
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");
        addItem(file, "New", KeyEvent.VK_N, this::newFile);
        addItem(file, "Open…", KeyEvent.VK_O, this::openFile);
        addItem(file, "Save", KeyEvent.VK_S, this::saveFile);
        addItem(file, "Save As…", KeyEvent.VK_S, this::saveFileAs, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK);
        file.addSeparator();
        addItem(file, "Exit", KeyEvent.VK_Q, this::exitApp);
        bar.add(file);

        JMenu edit = new JMenu("Edit");
        addItem(edit, "Cut", KeyEvent.VK_X, textArea::cut);
        addItem(edit, "Copy", KeyEvent.VK_C, textArea::copy);
        addItem(edit, "Paste", KeyEvent.VK_V, textArea::paste);
        edit.addSeparator();
        addItem(edit, "Select All", KeyEvent.VK_A, textArea::selectAll);
        bar.add(edit);

        JMenu format = new JMenu("Format");
        addItem(format, "Text Color…", -1, this::changeTextColor);
        addItem(format, "Background Color…", -1, this::changeBackgroundColor);
        addItem(format, "Font Size…", -1, this::changeFontSize);
        addItem(format, "Font Style…", -1, this::changeFontStyle);
        bar.add(format);

        JMenu help = new JMenu("Help");
        addItem(help, "About", -1, () -> JOptionPane.showMessageDialog(
                frame, "My Notepad Clone\nA simple Java Swing text editor.", "About",
                JOptionPane.INFORMATION_MESSAGE));
        bar.add(help);
        return bar;
    }

    private void addItem(JMenu menu, String label, int key, Runnable action) {
        addItem(menu, label, key, action, InputEvent.CTRL_DOWN_MASK);
    }

    private void addItem(JMenu menu, String label, int key, Runnable action, int modifiers) {
        JMenuItem item = new JMenuItem(label);
        if (key >= 0) item.setAccelerator(KeyStroke.getKeyStroke(key, modifiers));
        item.addActionListener(e -> action.run());
        menu.add(item);
    }

    private void markDirty() {
        if (!dirty) {
            dirty = true;
            updateTitle();
        }
    }

    private void updateTitle() {
        String name = currentFile == null ? "Untitled" : currentFile.getFileName().toString();
        frame.setTitle((dirty ? "*" : "") + name + " — My Notepad Clone");
    }

    private boolean confirmSaveChanges() {
        if (!dirty) return true;
        int choice = JOptionPane.showConfirmDialog(frame,
                "Save changes before continuing?", "Unsaved Changes",
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.CANCEL_OPTION || choice == JOptionPane.CLOSED_OPTION) return false;
        return choice == JOptionPane.NO_OPTION || saveFile();
    }

    private void newFile() {
        if (!confirmSaveChanges()) return;
        textArea.setText("");
        currentFile = null;
        dirty = false;
        updateTitle();
    }

    private void openFile() {
        if (!confirmSaveChanges()) return;
        JFileChooser chooser = createChooser();
        if (chooser.showOpenDialog(frame) != JFileChooser.APPROVE_OPTION) return;
        Path selected = chooser.getSelectedFile().toPath();
        try {
            textArea.setText(new String(Files.readAllBytes(selected), StandardCharsets.UTF_8));
            currentFile = selected;
            dirty = false;
            updateTitle();
        } catch (IOException ex) {
            showFileError("open", ex);
        }
    }

    private boolean saveFile() {
        if (currentFile == null) return saveFileAs();
        return writeTo(currentFile);
    }

    private boolean saveFileAs() {
        JFileChooser chooser = createChooser();
        if (chooser.showSaveDialog(frame) != JFileChooser.APPROVE_OPTION) return false;
        Path selected = chooser.getSelectedFile().toPath();
        if (Files.exists(selected)) {
            int overwrite = JOptionPane.showConfirmDialog(frame,
                    "The file already exists. Replace it?", "Confirm Save",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (overwrite != JOptionPane.YES_OPTION) return false;
        }
        if (!writeTo(selected)) return false;
        currentFile = selected;
        updateTitle();
        return true;
    }

    private boolean writeTo(Path path) {
        try {
            Files.write(path, textArea.getText().getBytes(StandardCharsets.UTF_8));
            currentFile = path;
            dirty = false;
            updateTitle();
            return true;
        } catch (IOException ex) {
            showFileError("save", ex);
            return false;
        }
    }

    private JFileChooser createChooser() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Text files (*.txt)", "txt"));
        return chooser;
    }

    private void showFileError(String operation, IOException ex) {
        JOptionPane.showMessageDialog(frame,
                "Could not " + operation + " the file.\n" + ex.getMessage(),
                "File Error", JOptionPane.ERROR_MESSAGE);
    }

    private void exitApp() {
        if (confirmSaveChanges()) frame.dispose();
    }

    private void changeTextColor() {
        Color color = JColorChooser.showDialog(frame, "Choose Text Color", textArea.getForeground());
        if (color != null) textArea.setForeground(color);
    }

    private void changeBackgroundColor() {
        Color color = JColorChooser.showDialog(frame, "Choose Background Color", textArea.getBackground());
        if (color != null) textArea.setBackground(color);
    }

    private void changeFontSize() {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(textArea.getFont().getSize(), 8, 72, 1));
        if (JOptionPane.showConfirmDialog(frame, spinner, "Font Size",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            Font old = textArea.getFont();
            textArea.setFont(old.deriveFont(((Integer) spinner.getValue()).floatValue()));
        }
    }

    private void changeFontStyle() {
        String[] styles = {"Plain", "Bold", "Italic", "Bold Italic"};
        int selected = JOptionPane.showOptionDialog(frame, "Select Font Style", "Font Style",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, styles, styles[0]);
        if (selected >= 0) {
            int[] values = {Font.PLAIN, Font.BOLD, Font.ITALIC, Font.BOLD | Font.ITALIC};
            Font old = textArea.getFont();
            textArea.setFont(old.deriveFont(values[selected]));
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MyNotepadClone::new);
    }
}
