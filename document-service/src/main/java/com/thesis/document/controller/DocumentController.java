package com.thesis.document.controller;

import com.thesis.document.model.Document;
import com.thesis.document.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService service;

    @GetMapping("/health")
    public ResponseEntity<Map<String,String>> health() {
        return ResponseEntity.ok(Map.of("status","UP","service","document-service"));
    }

    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('STUDENT','SUPERVISOR','ADMIN')")
    public ResponseEntity<Document> upload(
            @RequestParam("file")        MultipartFile file,
            @RequestParam("ownerId")     Long ownerId,
            @RequestParam("category")    Document.Category category,
            @RequestParam(value="thesisId",    required=false) Long thesisId,
            @RequestParam(value="description", required=false) String description,
            @RequestParam(value="tags",        required=false) String tags,
            @RequestParam(value="version",     required=false) String version,
            @RequestParam(value="isPublic",    defaultValue="false") boolean isPublic
    ) throws IOException {
        return ResponseEntity.ok(service.upload(file, ownerId, thesisId,
                category, description, tags, version, isPublic));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(
            @PathVariable Long id,
            @RequestParam Long requesterId,
            @RequestParam(defaultValue="false") boolean isAdmin) throws IOException {
        Path path = service.getFilePath(id, requesterId, isAdmin);
        Resource resource = new UrlResource(path.toUri());
        if (!resource.exists()) return ResponseEntity.notFound().build();
        Document doc = service.getById(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + doc.getOriginalFileName() + "\"")
                .contentType(MediaType.parseMediaType(doc.getFileType()))
                .body(resource);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Document> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT','ADMIN')")
    public ResponseEntity<Map<String,String>> delete(
            @PathVariable Long id,
            @RequestParam Long requesterId,
            @RequestParam(defaultValue="false") boolean isAdmin) {
        service.delete(id, requesterId, isAdmin);
        return ResponseEntity.ok(Map.of("message","Document deleted"));
    }

    @PutMapping("/{id}/metadata")
    @PreAuthorize("hasAnyRole('STUDENT','SUPERVISOR','ADMIN')")
    public ResponseEntity<Document> updateMetadata(
            @PathVariable Long id,
            @RequestParam Long requesterId,
            @RequestParam(required=false) String description,
            @RequestParam(required=false) String tags,
            @RequestParam(required=false) String version,
            @RequestParam(defaultValue="false") boolean isPublic) {
        return ResponseEntity.ok(service.updateMetadata(id, requesterId, description, tags, version, isPublic));
    }

    @PostMapping("/{id}/link-thesis")
    public ResponseEntity<Document> linkThesis(@PathVariable Long id, @RequestParam Long thesisId) {
        return ResponseEntity.ok(service.linkToThesis(id, thesisId));
    }

    @GetMapping("/my/{ownerId}")
    public ResponseEntity<List<Document>> myDocs(@PathVariable Long ownerId) {
        return ResponseEntity.ok(service.getByOwner(ownerId));
    }

    @GetMapping("/thesis/{thesisId}")
    public ResponseEntity<List<Document>> byThesis(@PathVariable Long thesisId) {
        return ResponseEntity.ok(service.getByThesis(thesisId));
    }

    @GetMapping("/templates")
    public ResponseEntity<List<Document>> templates() {
        return ResponseEntity.ok(service.getTemplates());
    }

    @GetMapping("/public")
    public ResponseEntity<List<Document>> publicDocs() {
        return ResponseEntity.ok(service.getPublic());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Document>> search(@RequestParam String keyword) {
        return ResponseEntity.ok(service.search(keyword));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Document>> all() {
        return ResponseEntity.ok(service.getAll());
    }
}
