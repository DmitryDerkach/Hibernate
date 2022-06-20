package com.dmitry.dao;

import javax.persistence.EntityManager;

import org.hibernate.SessionFactory;
import com.dmitry.entity.Payment;

public class PaymentRepository extends RepositoryBase<Long, Payment> {

	public PaymentRepository(EntityManager entityManager) {
		super(Payment.class, entityManager);
	}

}
