package com.example.acl.web;

import com.example.acl.model.Document;
import com.example.acl.service.DocumentService;
import com.example.acl.web.dto.CreateDocumentRequest;
import com.example.acl.web.dto.GrantRequest;
import com.example.acl.web.dto.UpdateDocumentRequest;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

	@Autowired
    private DocumentService service;

    @PostMapping
    public ResponseEntity<Document> create(@RequestBody CreateDocumentRequest req, Authentication auth) {
    	
    	Document doc = new Document();
    	doc.setTitle(req.title());
    	doc.setContent(req.content());
    	doc.setDomainKey(req.domainKey() == null ? "PUBLIC" : req.domainKey());

        return ResponseEntity.ok(service.create(doc, auth));
    }

    @GetMapping
    public ResponseEntity<List<Document>> all() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Document> byId(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Document> update(@PathVariable Long id, @RequestBody UpdateDocumentRequest req) {
        return ResponseEntity.ok(service.update(id, req.title(), req.content()));
    }

    @PostMapping("/{id}/acl/grant")
    public ResponseEntity<Map<String, Object>> grant(@PathVariable Long id, @RequestBody GrantRequest req) {
        Permission p = switch (req.permission().toUpperCase()) {
            case "READ" -> BasePermission.READ;
            case "WRITE" -> BasePermission.WRITE;
            case "ADMIN", "ADMINISTRATION" -> BasePermission.ADMINISTRATION;
            default -> throw new IllegalArgumentException("Unknown permission: " + req.permission());
        };
        service.grant(id, req.username(), p);
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
