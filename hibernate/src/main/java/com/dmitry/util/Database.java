package com.dmitry.util;

import org.hibernate.SessionFactory;

import com.dmitry.entity.Company;
import com.dmitry.entity.User;

import lombok.experimental.UtilityClass;

/* Описание (2026): помощник для курса и тестов, добавлен в 2026. reset очищает все таблицы - каждый урок
 * CourseRunner и каждый тест начинается с пустой базы и даёт одинаковый результат при любом запуске
 * (в 2022 уроки и тесты зависели от того, что уже лежало в базе автора). */
@UtilityClass
public class Database {

	/* empty tables, ids start from 1 again */
	public static void reset(SessionFactory sessionFactory) {
		try (var session = sessionFactory.openSession()) {
			session.beginTransaction();
			session.createNativeQuery("truncate table profile, users, company restart identity cascade").executeUpdate();
			session.getTransaction().commit();
		}
	}

	/* a company with users, saved in its own session; returns the company id */
	public static Integer companyWithUsers(SessionFactory sessionFactory, String name, String... usernames) {
		try (var session = sessionFactory.openSession()) {
			session.beginTransaction();
			var company = Company.builder().name(name).build();
			for (String username : usernames) {
				company.addUser(User.builder().username(username).build());
			}
			session.save(company);
			session.getTransaction().commit();
			return company.getId();
		}
	}

	/* select count(*) from <table and optional where> */
	public static long count(SessionFactory sessionFactory, String tableAndWhere) {
		try (var session = sessionFactory.openSession()) {
			return ((Number) session.createNativeQuery("select count(*) from " + tableAndWhere).getSingleResult()).longValue();
		}
	}
}
