package com.thesis.document.repository;

import com.thesis.document.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByOwnerId(Long ownerId);
    List<Document> findByThesisId(Long thesisId);
    List<Document> findByCategory(Document.Category category);
    List<Document> findByIsTemplateTrue();
    List<Document> findByIsPublicTrue();

    // Metadata search by tag or description keyword
    @Query("SELECT d FROM Document d WHERE d.tags LIKE %:keyword% OR d.description LIKE %:keyword%")
    List<Document> searchByKeyword(@Param("keyword") String keyword);

    List<Document> findByOwnerIdAndCategory(Long ownerId, Document.Category category);
}
