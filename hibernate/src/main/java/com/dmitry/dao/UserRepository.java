package com.dmitry.dao;

import javax.persistence.EntityManager;

import org.hibernate.SessionFactory;

import com.dmitry.entity.Company;
import com.dmitry.entity.User;

public class UserRepository extends RepositoryBase<Long, User> {

	public UserRepository(EntityManager entityManager) {
		super(User.class, entityManager);
	}

}
