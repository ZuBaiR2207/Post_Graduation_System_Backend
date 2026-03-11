package com.thesis.document.service;

import com.thesis.document.model.Document;
import com.thesis.document.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {

    private final DocumentRepository repo;

    @Value("${file.upload-dir}")
    private String uploadDir;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "image/jpeg", "image/png",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    );

    public Document upload(MultipartFile file, Long ownerId, Long thesisId,
                           Document.Category category, String description,
                           String tags, String version, boolean isPublic) throws IOException {
        // Security: validate file type
        String contentType = file.getContentType();
        if (!ALLOWED_TYPES.contains(contentType))
            throw new RuntimeException("File type not allowed: " + contentType);

        // Security: validate file size (max 20MB)
        if (file.getSize() > 20 * 1024 * 1024)
            throw new RuntimeException("File exceeds maximum size of 20MB");

        // Create upload directory structure: uploads/ownerId/
        Path ownerDir = Paths.get(uploadDir, String.valueOf(ownerId));
        Files.createDirectories(ownerDir);

        String originalName  = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
        String storedName    = UUID.randomUUID() + "_" + originalName;
        Path   targetPath    = ownerDir.resolve(storedName);

        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        log.info("File stored at: {}", targetPath);

        Document doc = Document.builder()
                .ownerId(ownerId)
                .thesisId(thesisId)
                .originalFileName(originalName)
                .storedFileName(storedName)
                .fileType(contentType)
                .fileSize(file.getSize())
                .storagePath(targetPath.toString())
                .category(category)
                .description(description)
                .tags(tags)
                .version(version != null ? version : "v1.0")
                .isTemplate(category == Document.Category.TEMPLATE)
                .isPublic(isPublic)
                .build();

        return repo.save(doc);
    }

    public Path getFilePath(Long id, Long requesterId, boolean isAdmin) {
        Document doc = getById(id);
        // Security: only owner or admin can download private files
        if (!doc.isPublic() && !isAdmin && !doc.getOwnerId().equals(requesterId))
            throw new RuntimeException("Access denied to this document");
        return Paths.get(doc.getStoragePath());
    }

    public Document getById(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Document not found: " + id));
    }

    public void delete(Long id, Long requesterId, boolean isAdmin) {
        Document doc = getById(id);
        if (!isAdmin && !doc.getOwnerId().equals(requesterId))
            throw new RuntimeException("Access denied");
        try { Files.deleteIfExists(Paths.get(doc.getStoragePath())); }
        catch (IOException e) { log.warn("Could not delete file: {}", e.getMessage()); }
        repo.delete(doc);
    }

    public Document updateMetadata(Long id, Long requesterId, String description,
                                   String tags, String version, boolean isPublic) {
        Document doc = getById(id);
        if (!doc.getOwnerId().equals(requesterId))
            throw new RuntimeException("Access denied");
        if (description != null) doc.setDescription(description);
        if (tags        != null) doc.setTags(tags);
        if (version     != null) doc.setVersion(version);
        doc.setPublic(isPublic);
        return repo.save(doc);
    }

    public Document linkToThesis(Long docId, Long thesisId) {
        Document doc = getById(docId);
        doc.setThesisId(thesisId);
        return repo.save(doc);
    }

    public List<Document> getByOwner(Long ownerId)             { return repo.findByOwnerId(ownerId); }
    public List<Document> getByThesis(Long thesisId)           { return repo.findByThesisId(thesisId); }
    public List<Document> getAll()                             { return repo.findAll(); }
    public List<Document> getTemplates()                       { return repo.findByIsTemplateTrue(); }
    public List<Document> getPublic()                          { return repo.findByIsPublicTrue(); }
    public List<Document> search(String keyword)               { return repo.searchByKeyword(keyword); }
    public List<Document> getByCategory(Document.Category cat){ return repo.findByCategory(cat); }
}
