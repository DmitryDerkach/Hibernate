package com.dmitry.listener;

import java.time.Instant;

import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;

import com.dmitry.entity.AuditableEntity;

public class AuditableListener {
	
    @PrePersist
    public void prePersist(AuditableEntity<?> entity) {
    	entity.setCreatedAt(Instant.now());
    	
    }
    
    @PreUpdate
    public void preUdate(AuditableEntity<?> entity) {
    	entity.setUpdatedAt(Instant.now());
    	
    }

}
