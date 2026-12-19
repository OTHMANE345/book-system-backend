package com.book.storage;

import java.util.Arrays;
import java.util.Map;

/**
 * Types de fichiers acceptés, avec leur taille maximale et leurs signatures binaires ("magic numbers").
 * On vérifie le CONTENU réel du fichier, pas seulement le Content-Type envoyé par le client (falsifiable).
 */
public enum FileKind {

    PDF(50L * 1024 * 1024, Map.of("application/pdf", "pdf")),
    IMAGE(5L * 1024 * 1024, Map.of("image/jpeg", "jpg", "image/png", "png", "image/webp", "webp"));

    private final long maxSizeBytes;
    private final Map<String, String> extensionsByMimeType;

    FileKind(long maxSizeBytes, Map<String, String> extensionsByMimeType) {
        this.maxSizeBytes = maxSizeBytes;
        this.extensionsByMimeType = extensionsByMimeType;
    }

    public long maxSizeBytes() {
        return maxSizeBytes;
    }

    /** Détecte le type MIME à partir des premiers octets ; null si non reconnu pour ce type de fichier. */
    public String detectMimeType(byte[] header) {
        return switch (this) {
            case PDF -> startsWith(header, 0x25, 0x50, 0x44, 0x46) ? "application/pdf" : null; // %PDF
            case IMAGE -> {
                if (startsWith(header, 0xFF, 0xD8, 0xFF)) yield "image/jpeg";
                if (startsWith(header, 0x89, 0x50, 0x4E, 0x47)) yield "image/png";
                if (startsWith(header, 0x52, 0x49, 0x46, 0x46) && header.length >= 12
                        && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P') {
                    yield "image/webp";
                }
                yield null;
            }
        };
    }

    public String extensionFor(String mimeType) {
        return extensionsByMimeType.get(mimeType);
    }

    private static boolean startsWith(byte[] data, int... signature) {
        if (data.length < signature.length) return false;
        return Arrays.equals(
                Arrays.copyOf(data, signature.length),
                toBytes(signature)
        );
    }

    private static byte[] toBytes(int... values) {
        byte[] bytes = new byte[values.length];
        for (int i = 0; i < values.length; i++) bytes[i] = (byte) values[i];
        return bytes;
    }
}
