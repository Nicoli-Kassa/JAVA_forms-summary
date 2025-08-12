package com.example.app.util;

import com.example.app.model.Message;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Gerenciador de histórico de mensagens com funcionalidades de exportação.
 */
public class MessageHistory {
    private static MessageHistory instance;
    private final List<Message> messages = new ArrayList<>();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private MessageHistory() {}

    public static synchronized MessageHistory getInstance() {
        if (instance == null) {
            instance = new MessageHistory();
        }
        return instance;
    }

    /**
     * Adiciona uma mensagem ao histórico.
     */
    public void addMessage(Message message) {
        messages.add(message);
    }

    /**
     * Retorna a lista de mensagens do histórico.
     */
    public List<Message> getMessages() {
        return new ArrayList<>(messages);
    }

    /**
     * Limpa todo o histórico.
     */
    public void clearHistory() {
        messages.clear();
    }

    /**
     * Retorna o número de mensagens no histórico.
     */
    public int getMessageCount() {
        return messages.size();
    }

    /**
     * Exporta uma mensagem específica para formato TXT.
     */
    public void exportMessageToTxt(Message message, File file) throws IOException {
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("=== RESUMO DO ENVIO ===\n\n");
            writer.write("Nome: " + message.getName() + "\n");
            writer.write("E-mail: " + message.getEmail() + "\n");
            writer.write("Data/Hora: " + message.getCreatedAt().format(formatter) + "\n\n");
            writer.write("Mensagem:\n");
            writer.write(message.getBody());
        }
    }

    /**
     * Exporta uma mensagem específica para formato JSON.
     */
    public void exportMessageToJson(Message message, File file) throws IOException {
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("{\n");
            writer.write("  \"name\": \"" + escapeJson(message.getName()) + "\",\n");
            writer.write("  \"email\": \"" + escapeJson(message.getEmail()) + "\",\n");
            writer.write("  \"body\": \"" + escapeJson(message.getBody()) + "\",\n");
            writer.write("  \"createdAt\": \"" + message.getCreatedAt().toString() + "\"\n");
            writer.write("}");
        }
    }

    /**
     * Exporta todo o histórico para formato TXT.
     */
    public void exportHistoryToTxt(File file) throws IOException {
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("=== HISTÓRICO DE ENVIOS ===\n\n");
            writer.write("Total de envios: " + messages.size() + "\n\n");

            for (int i = 0; i < messages.size(); i++) {
                Message msg = messages.get(i);
                writer.write("--- ENVIO " + (i + 1) + " ---\n");
                writer.write("Nome: " + msg.getName() + "\n");
                writer.write("E-mail: " + msg.getEmail() + "\n");
                writer.write("Data/Hora: " + msg.getCreatedAt().format(formatter) + "\n");
                writer.write("Mensagem: " + msg.getBody() + "\n");
                writer.write("\n");
            }
        }
    }

    /**
     * Exporta todo o histórico para formato JSON.
     */
    public void exportHistoryToJson(File file) throws IOException {
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("[\n");
            for (int i = 0; i < messages.size(); i++) {
                Message msg = messages.get(i);
                writer.write("  {\n");
                writer.write("    \"name\": \"" + escapeJson(msg.getName()) + "\",\n");
                writer.write("    \"email\": \"" + escapeJson(msg.getEmail()) + "\",\n");
                writer.write("    \"body\": \"" + escapeJson(msg.getBody()) + "\",\n");
                writer.write("    \"createdAt\": \"" + msg.getCreatedAt().toString() + "\"\n");
                writer.write("  }");

                // Adicionar vírgula se não for o último item
                if (i < messages.size() - 1) {
                    writer.write(",");
                }
                writer.write("\n");
            }
            writer.write("]");
        }
    }

    /**
     * Escapa caracteres especiais para JSON.
     */
    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    /**
     * Gera uma string formatada com o histórico completo.
     */
    public String getFormattedHistory() {
        if (messages.isEmpty()) {
            return UIMessages.NO_HISTORY;
        }

        StringBuilder sb = new StringBuilder();
        sb.append(UIMessages.HISTORY_HEADER);
        sb.append("Total de envios: ").append(messages.size()).append("\n\n");

        for (int i = 0; i < messages.size(); i++) {
            Message msg = messages.get(i);
            sb.append("--- ENVIO ").append(i + 1).append(" ---\n");
            sb.append("Nome: ").append(msg.getName()).append("\n");
            sb.append("E-mail: ").append(msg.getEmail()).append("\n");
            sb.append("Data/Hora: ").append(msg.getCreatedAt().format(formatter)).append("\n");
            sb.append("Mensagem: ").append(msg.getBody()).append("\n\n");
        }

        return sb.toString();
    }
}