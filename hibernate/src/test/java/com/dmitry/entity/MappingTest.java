package com.dmitry.entity;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;

import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.dmitry.util.Database;
import com.dmitry.util.HibernateUtil;

/* Описание (2026): тесты отображения сущностей на таблицы (уроки 7-9, 19-23) и исправлений 2026 года.
 * Значения в базе проверяются обычным SQL - так видно, что именно Hibernate записал. */
class MappingTest {

	private static SessionFactory sessionFactory;

	@BeforeAll
	static void createSessionFactory() {
		sessionFactory = HibernateUtil.buildSessionFactory();
		sessionFactory.getStatistics().setStatisticsEnabled(true);
	}

	@AfterAll
	static void closeSessionFactory() {
		sessionFactory.close();
	}

	@BeforeEach
	void emptyTables() {
		Database.reset(sessionFactory);
		sessionFactory.getStatistics().clear();
	}

	private static User ivan() {
		return User.builder()
				.username("ivan@gmail.com")
				.personalInfo(PersonalInfo.builder()
						.firstname("Ivan")
						.lastname("Ivanov")
						.birthDate(new Birthday(LocalDate.of(2000, 1, 19)))
						.build())
				.role(Role.ADMIN)
				.info("{\"name\": \"Ivan\", \"languages\": [\"ru\", \"en\"]}")
				.build();
	}

	private static Long save(Object entity) {
		try (var session = sessionFactory.openSession()) {
			session.beginTransaction();
			var id = session.save(entity);
			session.getTransaction().commit();
			return ((Number) id).longValue();
		}
	}

	private static Object column(String sql) {
		try (var session = sessionFactory.openSession()) {
			return session.createNativeQuery(sql).getSingleResult();
		}
	}

	@Test
	void columnsAsStoredByHibernate() {
		save(ivan());
		// PersonalInfo is embedded: its fields are columns of users (lesson 19); names in snake_case (lesson 2)
		assertEquals("Ivan Ivanov 2000-01-19", column("select firstname || ' ' || lastname || ' ' || birth_date from users"));
		// @Enumerated(EnumType.STRING): the name of the constant, not its number (lesson 7)
		assertEquals("ADMIN", column("select role from users"));
		// a real jsonb column: PostgreSQL can query inside it (lesson 9)
		assertEquals("en", column("select info -> 'languages' ->> 1 from users"));
	}

	@Test
	void readBackGivesTheSameValues() {
		Long id = save(ivan());
		try (var session = sessionFactory.openSession()) {
			User user = session.get(User.class, id);
			assertEquals(new Birthday(LocalDate.of(2000, 1, 19)), user.getPersonalInfo().getBirthDate());
			assertEquals(Role.ADMIN, user.getRole());
			assertEquals("{\"name\": \"Ivan\", \"languages\": [\"ru\", \"en\"]}", user.getInfo());
		}
	}

	@Test
	void savingAUserWithABirthdayIsOneInsertAndNoUpdate() {
		// 2022: Birthday had no equals - the dirty check always saw a change and made an extra UPDATE
		save(ivan());
		assertEquals(1, sessionFactory.getStatistics().getEntityInsertCount());
		assertEquals(0, sessionFactory.getStatistics().getEntityUpdateCount());
	}

	@Test
	void aNewCompanyIsSavedTogetherWithTheUser() {
		// lesson 23: session.save(user) with a transient company - the cascade on User.company saves it first
		User user = ivan();
		user.setCompany(Company.builder().name("Amazon").build());
		save(user);
		assertEquals("Amazon", column("select c.name from users u join company c on c.id = u.company_id"));
	}

	@Test
	void deletingOneUserKeepsTheCompanyAndTheColleagues() {
		// 2022: cascade = ALL on User.company - deleting anna deleted the company and (through Company.users) oleg
		Integer companyId = Database.companyWithUsers(sessionFactory, "Google", "anna@gmail.com", "oleg@gmail.com");
		try (var session = sessionFactory.openSession()) {
			session.beginTransaction();
			User anna = session.createQuery("from User where username = 'anna@gmail.com'", User.class).getSingleResult();
			session.delete(anna);
			session.getTransaction().commit();
		}
		assertEquals(1L, Database.count(sessionFactory, "company where id = " + companyId));
		assertEquals(1L, Database.count(sessionFactory, "users where username = 'oleg@gmail.com'"));
	}

	@Test
	void deletingAUserDeletesTheProfile() {
		// lessons 30-34: User.profile is cascade ALL - the profile belongs to the user
		User user = ivan();
		Profile.builder().street("Kolasa 18").language("ru").build().setUser(user);
		Long id = save(user);
		try (var session = sessionFactory.openSession()) {
			session.beginTransaction();
			session.delete(session.get(User.class, id));
			session.getTransaction().commit();
		}
		assertEquals(0L, Database.count(sessionFactory, "profile"));
	}

	@Test
	void toStringDoesNotLoop() {
		// lesson 29: without exclude, user -> company -> users -> user... StackOverflowError
		Database.companyWithUsers(sessionFactory, "Google", "anna@gmail.com");
		try (var session = sessionFactory.openSession()) {
			User anna = session.createQuery("from User", User.class).getSingleResult();
			assertDoesNotThrow(() -> anna.toString() + anna.getCompany().toString() + anna.hashCode());
		}
	}

	@Test
	void smallFixes() {
		assertEquals(0, new Birthday().getAge());
		Profile profile = new Profile();
		profile.setUser(null);
		assertNull(profile.getUser());
		assertNotNull(new Birthday(LocalDate.of(2000, 1, 1)).hashCode());
	}
}
