package com.example.acl.service;

import com.example.acl.model.Document;
import com.example.acl.repo.DocumentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PostFilter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.acls.domain.ObjectIdentityImpl;
import org.springframework.security.acls.domain.PrincipalSid;
import org.springframework.security.acls.jdbc.JdbcMutableAclService;
import org.springframework.security.acls.model.MutableAcl;
import org.springframework.security.acls.model.ObjectIdentity;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DocumentService {

	@Autowired
    private DocumentRepository repo;
	
	@Autowired
    private JdbcMutableAclService aclService;

    @Transactional
    public Document create(Document doc, Authentication auth) {
        Document saved = repo.save(doc);

        // Create ACL record and grant owner permissions (READ, WRITE, ADMIN)
        ObjectIdentity oi = new ObjectIdentityImpl(Document.class, saved.getId());
        MutableAcl acl = aclService.createAcl(oi);
        var owner = new PrincipalSid(auth.getName());
        acl.insertAce(acl.getEntries().size(), BasePermission.READ, owner, true);
        acl.insertAce(acl.getEntries().size(), BasePermission.WRITE, owner, true);
        acl.insertAce(acl.getEntries().size(), BasePermission.ADMINISTRATION, owner, true);
        aclService.updateAcl(acl);

        return saved;
    }

    @PostFilter("hasPermission(filterObject, 'READ')")
    public List<Document> findAll() {
        // Domain-level example: you could also filter by domainKey here if needed
        return repo.findAll();
    }

    @PreAuthorize("hasPermission(#id, 'com.example.acl.model.Document', 'READ')")
    public Document findById(Long id) {
        return repo.findById(id).orElseThrow();
    }

    @Transactional
    @PreAuthorize("hasPermission(#id, 'com.example.acl.model.Document', 'WRITE')")
    public Document update(Long id, String title, String content) {
        Document d = repo.findById(id).orElseThrow();
        d.setTitle(title);
        d.setContent(content);
        return repo.save(d);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasPermission(#id, 'com.example.acl.model.Document', 'ADMINISTRATION')")
    public void grant(Long id, String username, Permission permission) {
        ObjectIdentity oi = new ObjectIdentityImpl(Document.class, id);
        MutableAcl acl = (MutableAcl) aclService.readAclById(oi);
        var sid = new PrincipalSid(username);
        acl.insertAce(acl.getEntries().size(), permission, sid, true);
        aclService.updateAcl(acl);
    }
}
