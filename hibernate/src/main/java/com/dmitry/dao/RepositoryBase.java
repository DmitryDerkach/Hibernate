package com.dmitry.dao;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.persistence.EntityManager;
import javax.persistence.criteria.CriteriaBuilder;

import org.hibernate.Session;
import org.hibernate.SessionFactory;

import com.dmitry.entity.BaseEntity;
import com.dmitry.entity.Payment;

import lombok.Cleanup;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public abstract class RepositoryBase<K extends Serializable, E extends BaseEntity<K>> implements Repository<K, E>{
	
	private final Class<E> clazz;
	
	//Оба нижеприведенных варианта валидны
	//private final Session session;
	@Getter
	private final EntityManager entityManager;
	
	@Override
	public E save(E entity) {
		entityManager.persist(entity);
		return entity;
	}

	@Override
	public void delete(K key) {
		entityManager.remove(key);
		entityManager.flush();
	}

	@Override
	public void update(E entity) {
		entityManager.merge(entity);
	}

	@Override
	public Optional<E> findById(K id, Map<String, Object> properties) {
		return Optional.ofNullable(entityManager.find(clazz, id, properties)); 
	}

	@Override
	public List<E> findAll() {	
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		var criteria = cb.createQuery(clazz);
		criteria.from(clazz);
		return entityManager.createQuery(criteria)
			.getResultList();
	}
}
