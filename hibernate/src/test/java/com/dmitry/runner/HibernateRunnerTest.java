package com.dmitry.runner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.persistence.Column;
import javax.persistence.Table;

import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.dmitry.entity.Company;
import com.dmitry.entity.Profile;
import com.dmitry.entity.User;
import com.dmitry.util.Database;
import com.dmitry.util.HibernateUtil;

import lombok.Cleanup;

/* Описание (2026): тесты курса (уроки 6, 27-28, 30-34) на настоящей базе PostgreSQL.
 * fix 2026: в 2022 они работали только с базой автора: брали компании с id 8 и 5 (deleteCompany, oneToMany),
 * вставляли одни и те же username/name (второй запуск падал на уникальности) и ничего не проверяли (assert'ов
 * не было). Теперь перед каждым тестом таблицы очищаются (Database.reset), каждый тест сам создаёт нужные
 * данные, а в конце проверяет результат. Код тестов 2022 года сохранён, изменения помечены. Нужна база:
 * ./run.sh test (поднимает её в Docker), адрес - hibernate.cfg.xml или -Dhibernate.connection.url=... */
public class HibernateRunnerTest {

    private static SessionFactory sessionFactory;

    @BeforeAll
    static void createSessionFactory() {
        sessionFactory = HibernateUtil.buildSessionFactory();
    }

    @AfterAll
    static void closeSessionFactory() {
        sessionFactory.close();
    }

    @BeforeEach
    void emptyTables() {
        Database.reset(sessionFactory);
    }

    @Test
    public void checkOneToOne() {
        // fix 2026: SessionFactory общий на класс (раньше - свой в каждом тесте)
        try (var session = sessionFactory.openSession()) {
            session.beginTransaction();

//            var user = session.get(User.class, 9L);
//            System.out.println(user);

            var user = User.builder()
                    .username("test4@gmail.com")
                    .build();
            var profile = Profile.builder()
                    .language("ru")
                    .street("Kolasa 18")
                    .build();

            profile.setUser(user);
            session.save(user);

//            profile.setUser(user);
//            session.save(profile);

            session.getTransaction().commit();

            // 2026: проверка - профиль сохранился каскадом от пользователя и ссылается на него
            assertNotNull(profile.getId());
        }
        try (var session = sessionFactory.openSession()) {
            var saved = session.createQuery("from User where username = 'test4@gmail.com'", User.class).getSingleResult();
            assertEquals("Kolasa 18", saved.getProfile().getStreet());
            assertEquals(saved.getId(), saved.getProfile().getUser().getId());
        }
    }

    @Test
    public void deleteCompany() {
        // fix 2026: было session.get(Company.class, 8) - компания из базы автора; в другой базе get возвращал
        // null, и delete(null) падал с IllegalArgumentException. Теперь компания с двумя сотрудниками создаётся здесь
        Integer companyId = Database.companyWithUsers(sessionFactory, "Deleted Inc", "anna@gmail.com", "oleg@gmail.com");

        @Cleanup var session = sessionFactory.openSession();
        session.beginTransaction();

        var company = session.get(Company.class, companyId);
        session.delete(company);

        session.getTransaction().commit();

        // 2026: Company.users - cascade ALL: вместе с компанией удаляются и её сотрудники
        assertNull(session.get(Company.class, companyId));
        assertEquals(0L, Database.count(sessionFactory, "users"));
    }

    @Test
    public void addUserToNewCompany() {
        @Cleanup var session = sessionFactory.openSession();
        session.beginTransaction();

        var company = Company.builder()
                .name("Facebook")
                .build();

        var user = User.builder()
                .username("sveta@gmail.com")
                .build();
//        user.setCompany(company);
//        company.getUsers().add(user)
        company.addUser(user);

        session.save(company);

        session.getTransaction().commit();

        // 2026: проверка - пользователь сохранён каскадом от компании и ссылается на неё
        assertNotNull(user.getId());
        assertEquals(1L, Database.count(sessionFactory, "users where company_id = " + company.getId()));
    }



	@Test
	public void oneToMany() {
	        // fix 2026: было session.get(Company.class, 5) - компания из базы автора (в другой базе null
	        // и NullPointerException на getUsers()). Теперь создаётся здесь
	        Integer companyId = Database.companyWithUsers(sessionFactory, "Google", "ivan@gmail.com", "petr@gmail.com");

	        @Cleanup var session = sessionFactory.openSession();
	        session.beginTransaction();

	        var company = session.get(Company.class, companyId);
	        System.out.println(company.getUsers());

	        session.getTransaction().commit();

	        // 2026: проверка
	        assertEquals(2, company.getUsers().size());
	    }
	@Test
	public void checkReflectionApi() throws SQLException, IllegalArgumentException, IllegalAccessException {
		User user = User.builder()
				.build();

		String sql = "insert into %s (%s) values (%s)";

		String tableName = Optional.ofNullable(user.getClass().getAnnotation(Table.class))
				.map(tableAnnotation -> tableAnnotation.schema() + "." + tableAnnotation.name())
				.orElse(user.getClass().getName());

		// fix 2026: опечатка columNames -> columnNames
		String columnNames = Arrays.stream(user.getClass().getDeclaredFields())
				// fix 2026: + filter - у @Column(unique = true) имя не задано (""), и колонка username
				// попадала в insert пустым местом: "(id, personalInfo, , role, ...)"
				.map(field -> Optional.ofNullable(field.getAnnotation(Column.class))
						.map(Column::name)
						.filter(name -> !name.isEmpty())
						.orElse(field.getName()))
				.collect(Collectors.joining(", "));

		String columnValues = Arrays.stream(user.getClass().getDeclaredFields())
				.map(field -> "?")
				.collect(Collectors.joining(", "));

//		System.out.println(sql.format(sql, tableName, columnNames, columnValues));

//		Connection connection = null;
//		PreparedStatement prepareStatement = connection.prepareStatement(sql.format(sql, tableName, columnNames, columnValues));
//		Field[] declaredFields = user.getClass().getDeclaredFields();
//		for (Field declaredField : declaredFields) {
//			declaredField.setAccessible(true);
//			prepareStatement.setObject(1, declaredField.get(user));
//		}

		// 2026: проверка - так (упрощённо) Hibernate строит insert по аннотациям: таблица из @Table,
		// колонки - из @Column или имена полей. Настоящий Hibernate ещё переводит имена в snake_case
		// и раскрывает personalInfo в три колонки - этого упрощённый пример не делает
		assertEquals("insert into public.users (id, personalInfo, username, role, info, company, profile) values (?, ?, ?, ?, ?, ?, ?)",
				String.format(sql, tableName, columnNames, columnValues));
	}
}
