package com.book.storage;

import com.book.exception.InvalidFileException;
import com.book.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.PathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Stockage des fichiers sur disque local.
 * <ul>
 *     <li>La base ne contient que des chemins RELATIFS : on peut déplacer le dossier racine sans migration.</li>
 *     <li>Les noms de fichiers sont générés côté serveur (UUID) : aucun nom fourni par le client n'est utilisé.</li>
 *     <li>Chaque chemin est vérifié pour rester dans le dossier racine (protection path traversal).</li>
 *     <li>Les écritures/suppressions sont synchronisées avec la transaction en cours.</li>
 * </ul>
 */
@Slf4j
@Service
public class FileStorageService {

    private static final int HEADER_SIZE = 12;

    private final Path root;

    public FileStorageService(@Value("${application.storage.root:uploads}") String rootDir) {
        this.root = Path.of(rootDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de créer le dossier de stockage " + root, e);
        }
    }

    /**
     * Valide puis enregistre le fichier dans {@code directory} (relatif à la racine).
     * Si la transaction courante est annulée, le fichier est supprimé automatiquement.
     *
     * @return le chemin relatif du fichier enregistré
     */
    public String store(MultipartFile file, FileKind kind, String directory) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("Le fichier est vide.");
        }
        try {
            return store(file.getBytes(), kind, directory);
        } catch (IOException e) {
            throw new InvalidFileException("Lecture du fichier impossible.");
        }
    }

    /** Même chose à partir d'octets (utilisé par l'upload et par les données de démo). */
    public String store(byte[] content, FileKind kind, String directory) {
        if (content == null || content.length == 0) {
            throw new InvalidFileException("Le fichier est vide.");
        }
        if (content.length > kind.maxSizeBytes()) {
            throw new InvalidFileException("Le fichier dépasse la taille maximale de "
                    + (kind.maxSizeBytes() / (1024 * 1024)) + " Mo.");
        }

        String mimeType = kind.detectMimeType(Arrays.copyOf(content, Math.min(content.length, HEADER_SIZE)));
        if (mimeType == null) {
            throw new InvalidFileException(kind == FileKind.PDF
                    ? "Le fichier doit être un PDF valide."
                    : "L'image doit être au format JPEG, PNG ou WEBP.");
        }

        String relativePath = directory + "/" + UUID.randomUUID() + "." + kind.extensionFor(mimeType);
        Path target = resolveSafely(relativePath);
        try {
            Files.createDirectories(target.getParent());
            Files.write(target, content);
        } catch (IOException e) {
            throw new UncheckedIOException("Échec de l'enregistrement du fichier", e);
        }

        deleteOnRollback(relativePath);
        return relativePath;
    }

    public StoredFile load(String relativePath) {
        if (relativePath == null) {
            throw new ResourceNotFoundException("Fichier introuvable.");
        }
        Path path = resolveSafely(relativePath);
        if (!Files.isReadable(path)) {
            throw new ResourceNotFoundException("Fichier introuvable.");
        }
        try {
            String contentType = Files.probeContentType(path);
            return new StoredFile(new PathResource(path),
                    contentType != null ? contentType : "application/octet-stream",
                    Files.size(path),
                    Files.getLastModifiedTime(path).toMillis());
        } catch (IOException e) {
            throw new UncheckedIOException("Lecture du fichier impossible", e);
        }
    }

    /** Supprime le fichier une fois la transaction validée (rien n'est perdu si elle échoue). */
    public void deleteAfterCommit(String relativePath) {
        if (relativePath == null) return;
        runAfterCommit(() -> deleteQuietly(resolveSafely(relativePath)));
    }

    /** Supprime récursivement un dossier une fois la transaction validée. */
    public void deleteDirectoryAfterCommit(String relativeDirectory) {
        runAfterCommit(() -> {
            Path dir = resolveSafely(relativeDirectory);
            if (!Files.exists(dir)) return;
            try (Stream<Path> walk = Files.walk(dir)) {
                walk.sorted(Comparator.reverseOrder()).forEach(this::deleteQuietly);
            } catch (IOException e) {
                log.warn("Suppression du dossier {} impossible", dir, e);
            }
        });
    }

    // ------------------------------------------------------------------

    private void deleteOnRollback(String relativePath) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) return;
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_COMMITTED) {
                    deleteQuietly(resolveSafely(relativePath));
                }
            }
        });
    }

    private void runAfterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }

    private Path resolveSafely(String relativePath) {
        Path resolved = root.resolve(relativePath).normalize();
        if (!resolved.startsWith(root)) {
            throw new InvalidFileException("Chemin de fichier invalide.");
        }
        return resolved;
    }

    /** Lit le contenu complet d'un fichier stocké (ex : PDF à filigraner). */
    public byte[] readBytes(String relativePath) {
        try {
            return Files.readAllBytes(load(relativePath).resource().getFile().toPath());
        } catch (IOException e) {
            throw new UncheckedIOException("Lecture du fichier impossible", e);
        }
    }

    private void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            log.warn("Suppression du fichier {} impossible", path, e);
        }
    }
}
