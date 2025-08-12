package com.example.app.ui;

import com.example.app.model.Message;
import com.example.app.util.IconLoader;
import com.example.app.util.UIMessages;
import com.example.app.util.Validation;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

/** Tela 1: Formulário. */
public class FormPanel extends JPanel {

    private final JTextField txtName = new JTextField(20);
    private final JTextField txtEmail = new JTextField(20);
    private final JTextArea  txtBody = new JTextArea(6, 20);
    private final JButton btnSend   = new JButton(UIMessages.BUTTON_SEND);
    private final JScrollPane scroll;

    private Consumer<Message> onSubmit = m -> {};

    public FormPanel() {
        super(new BorderLayout(10, 10));

        // Centro: formulário com GridBagLayout
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6,6,6,6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JLabel lblName = new JLabel(UIMessages.LABEL_NAME);
        JLabel lblEmail = new JLabel(UIMessages.LABEL_EMAIL);
        JLabel lblMsg = new JLabel(UIMessages.LABEL_MESSAGE);

        txtBody.setLineWrap(true);
        txtBody.setWrapStyleWord(true);
        scroll = new JScrollPane(txtBody);

        gbc.gridx=0; gbc.gridy=0; gbc.weightx=0; form.add(lblName, gbc);
        gbc.gridx=1; gbc.gridy=0; gbc.weightx=1; form.add(txtName, gbc);

        gbc.gridx=0; gbc.gridy=1; gbc.weightx=0; form.add(lblEmail, gbc);
        gbc.gridx=1; gbc.gridy=1; gbc.weightx=1; form.add(txtEmail, gbc);

        gbc.gridx=0; gbc.gridy=2; gbc.weightx=0; form.add(lblMsg, gbc);
        gbc.gridx=1; gbc.gridy=2; gbc.weightx=1; form.add(scroll, gbc);

        // Aplicar InputVerifiers aos campos
        setupInputVerifiers();

        // Rodapé: botão enviar com ícone, tooltip, mnemonic e atalho Ctrl+Enter
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        ImageIcon sendIcon = IconLoader.load("/icons/send.png", 18);
        if (sendIcon != null) btnSend.setIcon(sendIcon);
        btnSend.setToolTipText(UIMessages.TOOLTIP_SEND);
        btnSend.setMnemonic('E');
        footer.add(btnSend);

        // Ação do botão
        btnSend.addActionListener(e -> trySubmit());

        // Atalho Ctrl+Enter
        getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke("ctrl ENTER"), "send");
        getActionMap().put("send", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { trySubmit(); }
        });

        add(form, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    // Configura os verificadores de entrada para validação em tempo real.

    private void setupInputVerifiers() {
        // Verificador para o campo nome
        txtName.setInputVerifier(new CustomInputVerifiers.NotBlankVerifier(UIMessages.TOOLTIP_NAME_ERROR));

        // Verificador para o campo e-mail
        txtEmail.setInputVerifier(new CustomInputVerifiers.EmailVerifier());

        // Verificador para a área de mensagem
        txtBody.setInputVerifier(new CustomInputVerifiers.TextAreaNotBlankVerifier());
    }

    public void setOnSubmit(java.util.function.Consumer<Message> onSubmit) {
        this.onSubmit = onSubmit != null ? onSubmit : m -> {};
    }

    public void prefillName(String name) {
        txtName.setText(name == null ? "" : name);
        // Revalidar após preencher
        if (txtName.getInputVerifier() != null) {
            txtName.getInputVerifier().verify(txtName);
        }
    }

    private void trySubmit() {
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String body = txtBody.getText().trim();

        // Forçar validação visual de todos os campos antes de submeter
        boolean nameValid = txtName.getInputVerifier().verify(txtName);
        boolean emailValid = txtEmail.getInputVerifier().verify(txtEmail);
        boolean bodyValid = txtBody.getInputVerifier().verify(txtBody);

        if (!nameValid || !emailValid || !bodyValid) {
            JOptionPane.showMessageDialog(this,
                    UIMessages.VALIDATION_MESSAGE,
                    UIMessages.VALIDATION_TITLE,
                    JOptionPane.WARNING_MESSAGE);

            // Focar no primeiro campo inválido
            if (!nameValid) {
                txtName.requestFocus();
            } else if (!emailValid) {
                txtEmail.requestFocus();
            } else if (!bodyValid) {
                txtBody.requestFocus();
            }
            return;
        }

        Message m = new Message(name, email, body);
        onSubmit.accept(m);

        // Limpeza dos campos
        clearMessageField();
        // Mantém nome e e-mail (útil em apps reais). Para limpar tudo, descomente:
        // clearAllFields();
    }

    //Limpa apenas o campo de mensagem e remove destaque visual de erro.

    private void clearMessageField() {
        txtBody.setText("");
        // Remover destaque de erro se existir
        if (txtBody.getInputVerifier() != null) {
            txtBody.getInputVerifier().verify(txtBody);
        }
    }

    // Limpa todos os campos e remove destaques visuais de erro.

    private void clearAllFields() {
        txtName.setText("");
        txtEmail.setText("");
        txtBody.setText("");

        // Remover destaques de erro
        if (txtName.getInputVerifier() != null) {
            txtName.getInputVerifier().verify(txtName);
        }
        if (txtEmail.getInputVerifier() != null) {
            txtEmail.getInputVerifier().verify(txtEmail);
        }
        if (txtBody.getInputVerifier() != null) {
            txtBody.getInputVerifier().verify(txtBody);
        }
    }

    // Força a validação visual de todos os campos.

    public void validateAllFields() {
        if (txtName.getInputVerifier() != null) {
            txtName.getInputVerifier().verify(txtName);
        }
        if (txtEmail.getInputVerifier() != null) {
            txtEmail.getInputVerifier().verify(txtEmail);
        }
        if (txtBody.getInputVerifier() != null) {
            txtBody.getInputVerifier().verify(txtBody);
        }
    }
}