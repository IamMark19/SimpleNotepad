package com.notepad.project.simplenotepad;

import javax.swing.*;
import javax.swing.undo.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class SimpleNotepad extends JFrame implements ActionListener {
    JTextArea textArea;
    JFrame frame;
    File currentFile = null;
    boolean isSaved = true;
    UndoManager undoManager = new UndoManager();

    public SimpleNotepad() {
        frame = this;
        setTitle("Simple Notepad");
        setSize(600, 400);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        textArea = new JTextArea();
        textArea.getDocument().addUndoableEditListener(undoManager);
        textArea.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                isSaved = false;
            }
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                isSaved = false;
            }
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                isSaved = false;
            }
        });
        add(new JScrollPane(textArea));

        JMenuBar menuBar = new JMenuBar();

        // File menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem newFile = new JMenuItem("New");
        JMenuItem open = new JMenuItem("Open");
        JMenuItem save = new JMenuItem("Save");
        JMenuItem saveAs = new JMenuItem("Save As");
        JMenuItem exit = new JMenuItem("Exit");

        newFile.addActionListener(this);
        open.addActionListener(this);
        save.addActionListener(this);
        saveAs.addActionListener(this);
        exit.addActionListener(this);

        fileMenu.add(newFile);
        fileMenu.add(open);
        fileMenu.add(save);
        fileMenu.add(saveAs);
        fileMenu.addSeparator();
        fileMenu.add(exit);

        // Edit menu
        JMenu editMenu = new JMenu("Edit");
        JMenuItem undo = new JMenuItem("Undo");
        JMenuItem cut = new JMenuItem("Cut");
        JMenuItem copy = new JMenuItem("Copy");
        JMenuItem paste = new JMenuItem("Paste");
        JMenuItem selectAll = new JMenuItem("Select All");
        JMenuItem find = new JMenuItem("Find");

        undo.addActionListener(this);
        cut.addActionListener(this);
        copy.addActionListener(this);
        paste.addActionListener(this);
        selectAll.addActionListener(this);
        find.addActionListener(this);

        editMenu.add(undo);
        editMenu.addSeparator();
        editMenu.add(cut);
        editMenu.add(copy);
        editMenu.add(paste);
        editMenu.addSeparator();
        editMenu.add(selectAll);
        editMenu.addSeparator();
        editMenu.add(find);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        setJMenuBar(menuBar);

        // Window close confirmation
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (confirmSaveIfNeeded()) {
                    System.exit(0);
                }
            }
        });

        setVisible(true);
    }

    private boolean confirmSaveIfNeeded() {
        if (!isSaved) {
            int result = JOptionPane.showConfirmDialog(this,
                    "You have unsaved changes. Do you want to save before exiting?",
                    "Unsaved Changes",
                    JOptionPane.YES_NO_CANCEL_OPTION);

            if (result == JOptionPane.YES_OPTION) {
                return saveFile();
            } else if (result == JOptionPane.NO_OPTION) {
                return true;  // Exit without saving
            } else {
                return false; // Cancel exit
            }
        }
        return true;
    }

    private boolean saveFile() {
        if (currentFile == null) {
            return saveFileAs();
        } else {
            try {
                BufferedWriter writer = new BufferedWriter(new FileWriter(currentFile));
                textArea.write(writer);
                writer.close();
                isSaved = true;
                return true;
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Could not save file!");
                return false;
            }
        }
    }

    private boolean saveFileAs() {
        JFileChooser fileChooser = new JFileChooser();
        int option = fileChooser.showSaveDialog(this);

        if (option == JFileChooser.APPROVE_OPTION) {
            currentFile = fileChooser.getSelectedFile();
            return saveFile();
        }
        return false;
    }

    private void openFile() {
        if (!confirmSaveIfNeeded()) {
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        int option = fileChooser.showOpenDialog(this);

        if (option == JFileChooser.APPROVE_OPTION) {
            currentFile = fileChooser.getSelectedFile();
            try {
                BufferedReader reader = new BufferedReader(new FileReader(currentFile));
                textArea.read(reader, null);
                reader.close();
                isSaved = true;
                undoManager.discardAllEdits();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Could not open file!");
            }
        }
    }

    private void newFile() {
        if (!confirmSaveIfNeeded()) {
            return;
        }
        textArea.setText("");
        currentFile = null;
        isSaved = true;
        undoManager.discardAllEdits();
        setTitle("Simple Notepad");
    }

    private void findText() {
        String toFind = JOptionPane.showInputDialog(this, "Enter text to find:");
        if (toFind == null || toFind.isEmpty()) {
            return;
        }

        String content = textArea.getText();
        int index = content.indexOf(toFind, textArea.getCaretPosition());
        if (index == -1) {
            // Try from beginning
            index = content.indexOf(toFind);
        }

        if (index != -1) {
            textArea.requestFocus();
            textArea.select(index, index + toFind.length());
        } else {
            JOptionPane.showMessageDialog(this, "Text not found");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        switch (command) {
            case "New":
                newFile();
                break;
            case "Open":
                openFile();
                break;
            case "Save":
                saveFile();
                break;
            case "Save As":
                saveFileAs();
                break;
            case "Exit":
                if (confirmSaveIfNeeded()) {
                    System.exit(0);
                }
                break;
            case "Undo":
                if (undoManager.canUndo()) {
                    undoManager.undo();
                }
                break;
            case "Cut":
                textArea.cut();
                break;
            case "Copy":
                textArea.copy();
                break;
            case "Paste":
                textArea.paste();
                break;
            case "Select All":
                textArea.selectAll();
                break;
            case "Find":
                findText();
                break;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SimpleNotepad::new);
    }
}
