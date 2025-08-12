package com.example.app.ui;

import com.example.app.model.Message;
import com.example.app.util.IconLoader;
import com.example.app.util.MessageHistory;
import com.example.app.util.UIMessages;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

/** Tela 2: Resumo do envio. */
public class SummaryPanel extends JPanel {

    private final JLabel lblUser = new JLabel();
    private final JLabel lblMail = new JLabel();
    private final JTextArea txtSummary = new JTextArea(8, 28);
    private final JButton btnBack = new JButton(UIMessages.BUTTON_BACK);
    private final JButton btnSave = new JButton(UIMessages.BUTTON_SAVE);
    private final JButton btnHistory = new JButton(UIMessages.BUTTON_VIEW_HISTORY);

    private Message currentMessage;
    private final MessageHistory history = MessageHistory.getInstance();

    public SummaryPanel() {
        super(new BorderLayout(10,10));

        // Topo com ícones e dados básicos
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        ImageIcon userIcon = IconLoader.load("/icons/user.png", 20);
        ImageIcon mailIcon = IconLoader.load("/icons/mail.png", 20);
        if (userIcon != null) lblUser.setIcon(userIcon);
        if (mailIcon != null) lblMail.setIcon(mailIcon);
        lblUser.setText("—");
        lblMail.setText("—");
        top.add(lblUser);
        top.add(lblMail);

        // Área de resumo
        txtSummary.setEditable(false);
        txtSummary.setLineWrap(true);
        txtSummary.setWrapStyleWord(true);
        JScrollPane sp = new JScrollPane(txtSummary);

        // Rodapé com botões
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        // Configurar botões
        setupButtons();

        bottom.add(btnHistory);
        bottom.add(btnSave);
        bottom.add(btnBack);

        add(top, BorderLayout.NORTH);
        add(sp, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private void setupButtons() {
        // Botão Voltar
        btnBack.setMnemonic('V');

        // Botão Salvar com menu de opções
        btnSave.setMnemonic('S');
        setupSaveButton();

        // Botão Histórico
        btnHistory.setMnemonic('H');
        btnHistory.addActionListener(e -> showHistoryDialog());

        // Inicialmente desabilitar botões que dependem de mensagem
        btnSave.setEnabled(false);
    }

    private void setupSaveButton() {
        JPopupMenu saveMenu = new JPopupMenu();

        JMenuItem exportTxt = new JMenuItem(UIMessages.MENU_EXPORT_TXT);
        exportTxt.addActionListener(e -> exportCurrentMessage("txt"));

        JMenuItem exportJson = new JMenuItem(UIMessages.MENU_EXPORT_JSON);
        exportJson.addActionListener(e -> exportCurrentMessage("json"));

        saveMenu.add(exportTxt);
        saveMenu.add(exportJson);

        btnSave.addActionListener(e -> {
            saveMenu.show(btnSave, 0, btnSave.getHeight());
        });
    }

    public void updateSummary(Message m) {
        this.currentMessage = m;

        // Adicionar ao histórico
        history.addMessage(m);

        // Atualizar interface
        lblUser.setText(" " + m.getName());
        lblMail.setText(" " + m.getEmail());
        String ts = m.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        txtSummary.setText(UIMessages.SENT_AT + ts + "\n\n" + m.getBody());
        txtSummary.setCaretPosition(0);

        // Habilitar botão salvar
        btnSave.setEnabled(true);
    }

    public void setOnBack(ActionListener al) {
        // Remover listeners existentes
        for (var l : btnBack.getActionListeners()) {
            btnBack.removeActionListener(l);
        }
        btnBack.addActionListener(al);
    }

    private void exportCurrentMessage(String format) {
        if (currentMessage == null) {
            JOptionPane.showMessageDialog(this,
                    "Nenhuma mensagem para exportar.",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle(UIMessages.SAVE_FILE_TITLE);

        if ("txt".equals(format)) {
            fileChooser.setFileFilter(new FileNameExtensionFilter(UIMessages.TXT_FILE_DESC, "txt"));
            fileChooser.setSelectedFile(new File("resumo_envio.txt"));
        } else {
            fileChooser.setFileFilter(new FileNameExtensionFilter(UIMessages.JSON_FILE_DESC, "json"));
            fileChooser.setSelectedFile(new File("resumo_envio.json"));
        }

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();

            // Garantir extensão correta
            if (!file.getName().toLowerCase().endsWith("." + format)) {
                file = new File(file.getAbsolutePath() + "." + format);
            }

            try {
                if ("txt".equals(format)) {
                    history.exportMessageToTxt(currentMessage, file);
                } else {
                    history.exportMessageToJson(currentMessage, file);
                }

                JOptionPane.showMessageDialog(this,
                        UIMessages.EXPORT_SUCCESS,
                        "Sucesso",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        UIMessages.EXPORT_ERROR + ex.getMessage(),
                        "Erro",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showHistoryDialog() {
        if (history.getMessageCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    UIMessages.NO_HISTORY,
                    UIMessages.HISTORY_TITLE,
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Criar dialog customizado para o histórico
        JDialog historyDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                UIMessages.HISTORY_TITLE, true);
        historyDialog.setLayout(new BorderLayout(10, 10));
        historyDialog.setSize(600, 500);
        historyDialog.setLocationRelativeTo(this);

        // Área de texto para mostrar o histórico
        JTextArea historyArea = new JTextArea();
        historyArea.setText(history.getFormattedHistory());
        historyArea.setEditable(false);
        historyArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(historyArea);

        // Botões do dialog
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton exportHistoryTxt = new JButton("Exportar TXT");
        exportHistoryTxt.addActionListener(e -> exportHistory("txt"));

        JButton exportHistoryJson = new JButton("Exportar JSON");
        exportHistoryJson.addActionListener(e -> exportHistory("json"));

        JButton clearHistory = new JButton("Limpar Histórico");
        clearHistory.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(historyDialog,
                    "Tem certeza que deseja limpar todo o histórico?",
                    "Confirmar",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                history.clearHistory();
                historyArea.setText(UIMessages.NO_HISTORY);
            }
        });

        JButton closeButton = new JButton("Fechar");
        closeButton.addActionListener(e -> historyDialog.dispose());

        buttonPanel.add(exportHistoryTxt);
        buttonPanel.add(exportHistoryJson);
        buttonPanel.add(clearHistory);
        buttonPanel.add(closeButton);

        historyDialog.add(scrollPane, BorderLayout.CENTER);
        historyDialog.add(buttonPanel, BorderLayout.SOUTH);

        historyDialog.setVisible(true);
    }

    private void exportHistory(String format) {
        if (history.getMessageCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    UIMessages.NO_HISTORY,
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Exportar Histórico");

        if ("txt".equals(format)) {
            fileChooser.setFileFilter(new FileNameExtensionFilter(UIMessages.TXT_FILE_DESC, "txt"));
            fileChooser.setSelectedFile(new File("historico_envios.txt"));
        } else {
            fileChooser.setFileFilter(new FileNameExtensionFilter(UIMessages.JSON_FILE_DESC, "json"));
            fileChooser.setSelectedFile(new File("historico_envios.json"));
        }

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();

            // Garantir extensão correta
            if (!file.getName().toLowerCase().endsWith("." + format)) {
                file = new File(file.getAbsolutePath() + "." + format);
            }

            try {
                if ("txt".equals(format)) {
                    history.exportHistoryToTxt(file);
                } else {
                    history.exportHistoryToJson(file);
                }

                JOptionPane.showMessageDialog(this,
                        UIMessages.EXPORT_SUCCESS,
                        "Sucesso",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        UIMessages.EXPORT_ERROR + ex.getMessage(),
                        "Erro",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}