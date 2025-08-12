package com.example.app.ui;

import com.example.app.util.UIMessages;
import com.example.app.util.Validation;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

public class CustomInputVerifiers {

    private static final Color ERROR_COLOR = new Color(255, 235, 235); // Rosa claro
    private static final Color NORMAL_COLOR = Color.WHITE;
    private static final Border ERROR_BORDER = BorderFactory.createLineBorder(Color.RED, 1);
    private static final Border NORMAL_BORDER = UIManager.getBorder("TextField.border");

    // Verifica se o campo não está vazio.

    public static class NotBlankVerifier extends InputVerifier {
        private final String errorTooltip;

        public NotBlankVerifier(String errorTooltip) {
            this.errorTooltip = errorTooltip;
        }

        @Override
        public boolean verify(JComponent input) {
            if (input instanceof JTextField) {
                JTextField field = (JTextField) input;
                boolean isValid = Validation.notBlank(field.getText());
                updateFieldAppearance(field, isValid, errorTooltip);
                return isValid;
            }
            return true;
        }
    }

    // Verifica se o e-mail é válido.

    public static class EmailVerifier extends InputVerifier {
        @Override
        public boolean verify(JComponent input) {
            if (input instanceof JTextField) {
                JTextField field = (JTextField) input;
                String text = field.getText().trim();
                boolean isValid = text.isEmpty() || Validation.isEmail(text);
                updateFieldAppearance(field, isValid, UIMessages.TOOLTIP_EMAIL_ERROR);
                return isValid;
            }
            return true;
        }
    }

    // Verifica se a área de texto não está vazia.

    public static class TextAreaNotBlankVerifier extends InputVerifier {
        @Override
        public boolean verify(JComponent input) {
            if (input instanceof JTextArea) {
                JTextArea area = (JTextArea) input;
                boolean isValid = Validation.notBlank(area.getText());
                updateTextAreaAppearance(area, isValid);
                return isValid;
            }
            return true;
        }

        private void updateTextAreaAppearance(JTextArea area, boolean isValid) {
            if (isValid) {
                area.setBackground(NORMAL_COLOR);
                area.setToolTipText(null);
                // Para JTextArea dentro de JScrollPane, precisamos atualizar o border do ScrollPane
                Container parent = area.getParent();
                if (parent != null && parent.getParent() instanceof JScrollPane) {
                    JScrollPane scrollPane = (JScrollPane) parent.getParent();
                    scrollPane.setBorder(NORMAL_BORDER);
                }
            } else {
                area.setBackground(ERROR_COLOR);
                area.setToolTipText(UIMessages.TOOLTIP_MESSAGE_ERROR);
                Container parent = area.getParent();
                if (parent != null && parent.getParent() instanceof JScrollPane) {
                    JScrollPane scrollPane = (JScrollPane) parent.getParent();
                    scrollPane.setBorder(ERROR_BORDER);
                }
            }
        }
    }

    // Atualiza a aparência visual do campo baseado na validação.

    private static void updateFieldAppearance(JTextField field, boolean isValid, String errorTooltip) {
        if (isValid) {
            field.setBackground(NORMAL_COLOR);
            field.setBorder(NORMAL_BORDER);
            field.setToolTipText(null);
        } else {
            field.setBackground(ERROR_COLOR);
            field.setBorder(ERROR_BORDER);
            field.setToolTipText(errorTooltip);
        }
    }
}