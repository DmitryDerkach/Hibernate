package com.dmitry.runner;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

/* Описание (2026): весь курс (CourseRunner без аргументов) проходит без ошибок, и каждый урок показывает то,
 * ради чего он написан. Вывод - то, что печатает программа (SQL Hibernate + строки "-- 2026"). */
class CourseRunnerTest {

	private static String runCourse(String... args) throws Exception {
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		PrintStream original = System.out;
		System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
		try {
			CourseRunner.main(args);
		} finally {
			System.setOut(original);
		}
		return output.toString(StandardCharsets.UTF_8);
	}

	private static void has(String out, String text) {
		assertTrue(out.contains(text), "expected: " + text);
	}

	@Test
	void theWholeCourse() throws Exception {
		String out = runCourse();
		has(out, "insert into public.users (id, personalInfo, username, role, info, company, profile)");
		has(out, "-> [ivan@gmail.com, ADMIN]");
		has(out, "-> [ivan@gmail.com, 2000-01-19]");
		has(out, "-> S");
		has(out, "User(id=1, personalInfo=PersonalInfo(firstname=Ivan, lastname=Ivanov");
		has(out, "user1 == user2: true");
		has(out, "after refresh (the row in the database wins): Ivan");
		has(out, "company class: Company");
		has(out, "[User(id=1, personalInfo=null, username=sveta@gmail.com");
		has(out, "Company(id=1, name=Google) has [");
		// the fixes: the company and oleg survive anna's delete
		has(out, "-> [1, oleg@gmail.com]");
		// lesson 27: deleting the company deletes its users (Company.users, cascade ALL)
		has(out, "select count(*) from users\n   -> 0");
	}

	@Test
	void oneLessonIsRepeatable() throws Exception {
		// the database is reset before every lesson: the same insert works every time
		has(runCourse("lesson26"), "insert");
		has(runCourse("lesson26"), "insert");
	}
}
