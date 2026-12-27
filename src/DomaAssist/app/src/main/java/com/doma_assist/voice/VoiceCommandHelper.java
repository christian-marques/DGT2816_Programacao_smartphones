package com.doma_assist.voice;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Classifica frases reconhecidas em comandos do aplicativo por meio de palavras-
 * chave normalizadas.
 */
public class VoiceCommandHelper {

    /** Comandos suportados pelo interpretador. */
    public enum Command {
        MESSAGES,
        INSTRUCTIONS,
        ALERTS,
        SETTINGS,
        TEST_AUDIO,
        HELP,
        UNKNOWN
    }

    /**
     * Classifica a frase conforme as palavras-chave reconhecidas e a ordem de
     * prioridade das regras.
     *
     * @param speech Texto retornado pelo reconhecedor de fala.
     * @return Comando identificado ou UNKNOWN quando não há correspondência.
     */
    public static Command interpret(String speech) {

        if (speech == null || speech.trim().isEmpty()) {
            return Command.UNKNOWN;
        }

        String text = normalize(speech);

        if (containsAny(text,
                "ajuda",
                "comandos disponiveis",
                "o que voce faz",
                "como funciona")) {

            return Command.HELP;
        }

        if (containsAny(text,
                "testar audio",
                "teste de audio",
                "testar som",
                "teste de som",
                "testar voz")) {

            return Command.TEST_AUDIO;
        }

        if (containsAny(text,
                "alerta",
                "alertas",
                "emergencia",
                "seguranca",
                "aviso de seguranca")) {

            return Command.ALERTS;
        }

        if (containsAny(text,
                "instrucao",
                "instrucoes",
                "orientacao",
                "orientacoes",
                "treinamento")) {

            return Command.INSTRUCTIONS;
        }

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

    // Remove acentos e pontuação para reduzir variações na interpretação.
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