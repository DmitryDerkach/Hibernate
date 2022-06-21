package com.dmitry.dao;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.dmitry.entity.BaseEntity;

public interface Repository<K extends Serializable, E extends BaseEntity<K>> {
	
	E save(E entity);
	void delete(K key);
	void update (E entity);
	default Optional<E> findById(K id) {
		return findById(id, Collections.emptyMap());
	}
	Optional<E> findById(K id, Map<String, Object> properties);
	List<E> findAll();

}
