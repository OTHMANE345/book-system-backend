package com.book.storage;

import org.springframework.core.io.Resource;

/** Fichier prêt à être renvoyé au client. */
public record StoredFile(Resource resource, String contentType, long size, long lastModified) {}
