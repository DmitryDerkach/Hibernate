package com.dmitry.type;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Types;

import org.hibernate.SessionFactory;
import org.hibernate.engine.spi.SessionImplementor;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.dmitry.util.Database;
import com.dmitry.util.HibernateUtil;

/* Описание (2026): тест своего типа JsonType (урок 9). В 2022 класс тестов был пустым, а JsonType -
 * заготовкой IDE. Тип проверяется на настоящей колонке jsonb: записать строку через nullSafeSet,
 * прочитать через nullSafeGet. */
public class JsonTypeTest {

	private static SessionFactory sessionFactory;
	private final JsonType type = new JsonType();

	@BeforeAll
	static void createSessionFactory() {
		sessionFactory = HibernateUtil.buildSessionFactory();
		Database.reset(sessionFactory);
	}

	@AfterAll
	static void closeSessionFactory() {
		sessionFactory.close();
	}

	@Test
	void describesAStringInAnOtherColumn() {
		assertArrayEquals(new int[] {Types.OTHER}, type.sqlTypes());
		assertEquals(String.class, type.returnedClass());
		assertTrue(type.equals("{\"a\": 1}", "{\"a\": 1}"));
		assertEquals("{}", type.deepCopy("{}"));
	}

	@Test
	void writesAndReadsJsonb() throws Exception {
		try (var session = sessionFactory.openSession()) {
			session.doWork(connection -> {
				try (var insert = connection.prepareStatement("insert into users (username, info) values ('json', ?) returning id")) {
					type.nullSafeSet(insert, "{\"city\": \"Minsk\"}", 1, (SessionImplementor) session);
					try (var rs = insert.executeQuery()) {
						rs.next();
					}
				}
				try (var select = connection.prepareStatement("select info, info ->> 'city' as city from users where username = 'json'");
					 var rs = select.executeQuery()) {
					rs.next();
					assertEquals("{\"city\": \"Minsk\"}", type.nullSafeGet(rs, new String[] {"info"}, (SessionImplementor) session, null));
					assertEquals("Minsk", rs.getString("city"));
				}
				try (var insertNull = connection.prepareStatement("insert into users (username, info) values ('no-json', ?)")) {
					type.nullSafeSet(insertNull, null, 1, (SessionImplementor) session);
					insertNull.executeUpdate();
				}
				try (var select = connection.prepareStatement("select info from users where username = 'no-json'");
					 var rs = select.executeQuery()) {
					rs.next();
					assertNull(type.nullSafeGet(rs, new String[] {"info"}, (SessionImplementor) session, null));
				}
			});
		}
	}
}
