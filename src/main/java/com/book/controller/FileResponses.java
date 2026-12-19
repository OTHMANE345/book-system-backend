package com.book.controller;

import com.book.storage.StoredFile;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.WebRequest;

/** Construction des réponses HTTP pour les fichiers servis par l'API. */
final class FileResponses {

    private FileResponses() {}

    /**
     * Image affichée inline. "no-cache" + Last-Modified : le navigateur garde l'image en cache
     * mais revalide à chaque fois (réponse 304 sans corps si elle n'a pas changé).
     */
    static ResponseEntity<Resource> inline(StoredFile file, WebRequest webRequest) {
        if (webRequest.checkNotModified(file.lastModified())) {
            return ResponseEntity.status(HttpStatus.NOT_MODIFIED).build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .contentLength(file.size())
                .lastModified(file.lastModified())
                .cacheControl(CacheControl.noCache().cachePrivate())
                .header("X-Content-Type-Options", "nosniff")
                .body(file.resource());
    }
}
