package com.doma_assist.voice;

import java.text.Normalizer;
import java.util.Locale;

public class VoiceCommandHelper {

    public enum Command {
        MESSAGES,
        INSTRUCTIONS,
        ALERTS,
        SETTINGS,
        TEST_AUDIO,
        HELP,
        UNKNOWN
    }

    public static Command interpret(String speech) {

        if (speech == null || speech.trim().isEmpty()) {
            return Command.UNKNOWN;
        }

        String text = normalize(speech);

        // Help
        if (containsAny(text,
                "ajuda",
                "comandos disponiveis",
                "o que voce faz",
                "como funciona")) {

            return Command.HELP;
        }

        // Audio test
        if (containsAny(text,
                "testar audio",
                "teste de audio",
                "testar som",
                "teste de som",
                "testar voz")) {

            return Command.TEST_AUDIO;
        }

        // Security alerts
        if (containsAny(text,
                "alerta",
                "alertas",
                "emergencia",
                "seguranca",
                "aviso de seguranca")) {

            return Command.ALERTS;
        }

        // Instructions
        if (containsAny(text,
                "instrucao",
                "instrucoes",
                "orientacao",
                "orientacoes",
                "treinamento")) {

            return Command.INSTRUCTIONS;
        }

        // Messages
        if (containsAny(text,
                "mensagem",
                "mensagens",
                "comunicado",
                "comunicados",
                "notificacao",
                "notificacoes",
                "lembrete",
                "lembretes")) {

            return Command.MESSAGES;
        }

        // Audio settings
        if (containsAny(text,
                "configuracao",
                "configuracoes",
                "bluetooth",
                "fone",
                "alto falante")) {

            return Command.SETTINGS;
        }

        return Command.UNKNOWN;
    }

    private static String normalize(String text) {

        String normalized = Normalizer.normalize(
                text,
                Normalizer.Form.NFD
        );

        normalized = normalized
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();

        return normalized;
    }

    private static boolean containsAny(
            String text,
            String... keywords) {

        String paddedText = " " + text + " ";

        for (String keyword : keywords) {

            if (paddedText.contains(" " + keyword + " ")) {
                return true;
            }
        }

        return false;
    }
}