package com.dmitry.dao;

import javax.persistence.EntityManager;

import org.hibernate.SessionFactory;

import com.dmitry.entity.Company;

public class CompanyRepository extends RepositoryBase<Integer, Company> {

	public CompanyRepository(EntityManager entityManager) {
		super(Company.class, entityManager);
	}

}
