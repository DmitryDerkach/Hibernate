package com.dmitry.entity;

import java.io.Serializable;
import java.time.Instant;

import javax.persistence.EntityListeners;
import javax.persistence.MappedSuperclass;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;

import com.dmitry.listener.AuditableListener;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditableListener.class)
public abstract class AuditableEntity<T extends Serializable> implements BaseEntity<T> {

	private Instant createdAt;
	
	private String createdBy;
	
	private Instant updatedAt;
	
	private String updatedBy;
    
}
