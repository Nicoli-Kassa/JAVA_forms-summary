package com.example.app.util;

/**
 * Classe centralizada para textos da interface da aplicação.
 * Facilita a internacionalização (i18n) no futuro.
 */
public class UIMessages {

    // Labels do formulário
    public static final String LABEL_NAME = "Nome:";
    public static final String LABEL_EMAIL = "E-mail:";
    public static final String LABEL_MESSAGE = "Mensagem:";

    // Botão e tooltip
    public static final String BUTTON_SEND = "Enviar";
    public static final String TOOLTIP_SEND = "Envia o formulário (Ctrl+Enter)";

    // Mensagens de validação
    public static final String VALIDATION_TITLE = "Validação";
    public static final String VALIDATION_MESSAGE = "Preencha Nome, E-mail válido e Mensagem.";
    public static final String VALIDATION_NAME_REQUIRED = "Nome é obrigatório";
    public static final String VALIDATION_EMAIL_INVALID = "E-mail inválido";
    public static final String VALIDATION_MESSAGE_REQUIRED = "Mensagem é obrigatória";

    // Mensagens de tooltip para campos com erro
    public static final String TOOLTIP_NAME_ERROR = "Por favor, preencha o nome";
    public static final String TOOLTIP_EMAIL_ERROR = "Por favor, insira um e-mail válido";
    public static final String TOOLTIP_MESSAGE_ERROR = "Por favor, preencha a mensagem";

    // SummaryPanel - botões e labels
    public static final String BUTTON_BACK = "Voltar";
    public static final String BUTTON_SAVE = "Salvar";
    public static final String BUTTON_VIEW_HISTORY = "Histórico";
    public static final String MENU_EXPORT_TXT = "Exportar como TXT";
    public static final String MENU_EXPORT_JSON = "Exportar como JSON";

    // SummaryPanel - mensagens
    public static final String SENT_AT = "Enviado em: ";
    public static final String EXPORT_SUCCESS = "Arquivo salvo com sucesso!";
    public static final String EXPORT_ERROR = "Erro ao salvar arquivo: ";
    public static final String HISTORY_TITLE = "Histórico de Envios";
    public static final String NO_HISTORY = "Nenhum envio no histórico.";
    public static final String HISTORY_HEADER = "=== HISTÓRICO DE ENVIOS ===\n\n";

    // File chooser
    public static final String SAVE_FILE_TITLE = "Salvar Resumo";
    public static final String TXT_FILE_DESC = "Arquivo de Texto (*.txt)";
    public static final String JSON_FILE_DESC = "Arquivo JSON (*.json)";
}