package com.dmitry.runner;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.persistence.Column;
import javax.persistence.Table;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import com.dmitry.entity.Birthday;
import com.dmitry.entity.Company;
import com.dmitry.entity.PersonalInfo;
import com.dmitry.entity.Profile;
import com.dmitry.entity.Role;
import com.dmitry.entity.User;
import com.dmitry.util.Database;
import com.dmitry.util.HibernateUtil;

import lombok.Cleanup;
import lombok.extern.slf4j.Slf4j;

/* Описание (2026): весь курс одной программой. В 2022 HibernateRunner.main переписывался на каждом уроке, и демо
 * прежних уроков остались только в ветках Lesson_N. Здесь они собраны обратно: каждый урок - метод с кодом
 * и комментариями из своей ветки. Запуск:
 *   ./run.sh                  все уроки по порядку
 *   ./run.sh lesson14         один урок (список: ./run.sh list)
 * Что изменено, чтобы старый код работал на итоговых сущностях (Lesson_30), помечено "2026:":
 *  - в уроках 2-13 Configuration собирался прямо в main; теперь один SessionFactory из HibernateUtil (урок 14)
 *    на весь курс, а урок получает готовую сессию;
 *  - до урока 19 у User были поля firstname/lastname/birthDate/age, @Id был username; теперь это PersonalInfo
 *    и числовой id, поэтому session.get(User.class, "ivan@gmail.com") стал session.get(User.class, 1L);
 *  - перед каждым уроком таблицы очищаются (Database.reset): id снова начинаются с 1, уроки не мешают друг
 *    другу (username и название компании уникальны), а вывод одинаковый при каждом запуске.
 * SQL, который пишет Hibernate, печатается сам (show_sql и format_sql в hibernate.cfg.xml). */
@Slf4j
public class CourseRunner {

	private static final Map<String, Lesson> LESSONS = new LinkedHashMap<>();

	static {
		add("lesson2", "Lesson 2: the first entity - session.save", CourseRunner::lesson2);
		add("lesson6", "Lesson 6: how an ORM builds SQL - the Reflection API", sf -> lesson6());
		add("lesson7", "Lesson 7: an enum column - @Enumerated(EnumType.STRING)", CourseRunner::lesson7);
		add("lesson8", "Lesson 8: AttributeConverter - Birthday <-> date", CourseRunner::lesson8);
		add("lesson9", "Lesson 9: a custom type - JSON in a jsonb column", CourseRunner::lesson9);
		add("lesson10", "Lesson 10: session.get - read by id", CourseRunner::lesson10);
		add("lesson12", "Lesson 12: the first-level cache, dirty checking, flush", CourseRunner::lesson12);
		add("lesson14", "Lesson 14: entity states - transient, persistent, detached; refresh", CourseRunner::lesson14);
		add("lesson15", "Lessons 15-18: logging the states with slf4j + log4j", CourseRunner::lesson15);
		add("lesson19", "Lesson 19: @Embeddable PersonalInfo", CourseRunner::lesson19);
		add("lesson20", "Lesson 20: a generated id - @GeneratedValue(IDENTITY)", CourseRunner::lesson20);
		add("lesson21", "Lesson 21: a composite key - @EmbeddedId (only in the branch Lesson_21)", CourseRunner::lesson21);
		add("lesson23", "Lessons 22-23: @ManyToOne - a user and their company", CourseRunner::lesson23);
		add("lesson24", "Lesson 24: fetch - what session.get loads with the user", CourseRunner::lesson24);
		add("lesson26", "Lessons 25-26: cascade - the company is saved with the user", CourseRunner::lesson26);
		add("lesson27", "Lessons 27-28: @OneToMany(mappedBy) - the company and its users", CourseRunner::lesson27);
		add("lesson29", "Lesson 29: equals, hashCode, toString of linked entities", CourseRunner::lesson29);
		add("lesson30", "Lessons 30-34: @OneToOne - a user and their profile", CourseRunner::lesson30);
		add("fixes2026", "2026: two bugs of the final code - cascade on @ManyToOne and an extra UPDATE", CourseRunner::fixes2026);
	}

	private interface Lesson {
		void run(SessionFactory sessionFactory) throws Exception;
	}

	private static void add(String key, String title, Lesson lesson) {
		LESSONS.put(key, new Lesson() {
			@Override
			public void run(SessionFactory sessionFactory) throws Exception {
				System.out.println();
				System.out.println("=".repeat(100));
				System.out.println(title);
				System.out.println("=".repeat(100));
				Database.reset(sessionFactory);
				lesson.run(sessionFactory);
			}
		});
	}

	public static void main(String[] args) throws Exception {
		if (args.length > 0 && args[0].equals("list")) {
			LESSONS.keySet().forEach(System.out::println);
			return;
		}
		if (args.length > 0 && !LESSONS.containsKey(args[0])) {
			System.out.println("Unknown lesson: " + args[0] + " (./run.sh list shows them)");
			System.exit(2);
		}
		try (SessionFactory sessionFactory = HibernateUtil.buildSessionFactory()) {
			if (args.length > 0) {
				LESSONS.get(args[0]).run(sessionFactory);
			} else {
				for (Lesson lesson : LESSONS.values()) {
					lesson.run(sessionFactory);
				}
			}
		}
	}

	/* 2026: saves a user in its own session (the data a lesson starts from) */
	private static void given(SessionFactory sessionFactory, Object... entities) {
		try (Session session = sessionFactory.openSession()) {
			session.beginTransaction();
			for (Object entity : entities) {
				session.save(entity);
			}
			session.getTransaction().commit();
		}
		System.out.println("-- (2026: the lesson starts here; the inserts above prepared its data)");
	}

	private static void show(SessionFactory sessionFactory, String sql) {
		try (Session session = sessionFactory.openSession()) {
			String rows = ((java.util.List<?>) session.createNativeQuery(sql).getResultList()).stream()
					.map(row -> row instanceof Object[] ? Arrays.toString((Object[]) row) : String.valueOf(row))
					.collect(Collectors.joining(", "));
			System.out.println("-- 2026, plain SQL: " + sql + "\n   -> " + rows);
		}
	}

	private static User ivan() {
		return User.builder()
				.username("ivan@gmail.com")
				.personalInfo(PersonalInfo.builder()
						.firstname("Ivan")
						.lastname("Ivanov")
						.build())
				.build();
	}

	// ---------------------------------------------------------------- lesson 2 (branch Lesson_1)

	static void lesson2(SessionFactory sessionFactory) {
		// 2026: в уроке здесь собирался Configuration (configure(), CamelCaseToUnderscoresNamingStrategy) -
		// теперь это HibernateUtil, а SessionFactory один на весь курс
		try (Session session = sessionFactory.openSession()) {

			session.beginTransaction();
			User user = User.builder()
					.username("ivan@gmail.com")
					// 2026: firstname/lastname/birthDate были полями User, с урока 19 - PersonalInfo;
					// поля age больше нет (урок 8: возраст считает Birthday.getAge())
					.personalInfo(PersonalInfo.builder()
							.firstname("Ivan")
							.lastname("Ivanov")
							.birthDate(new Birthday(LocalDate.of(2000, 1, 19)))
							.build())
					.build();
			//Сохраняем сущность в БД
			session.save(user);
			session.getTransaction().commit();
		}
	}

	// ---------------------------------------------------------------- lesson 6 (test checkReflectionApi)

	static void lesson6() {
		User user = User.builder()
				.build();

		String sql = "insert into %s (%s) values (%s)";

		String tableName = Optional.ofNullable(user.getClass().getAnnotation(Table.class))
				.map(tableAnnotation -> tableAnnotation.schema() + "." + tableAnnotation.name())
				.orElse(user.getClass().getName());

		// 2026: в тесте опечатка columNames; + filter - у @Column(unique = true) имя пустое
		String columnNames = Arrays.stream(user.getClass().getDeclaredFields())
				.map(field -> Optional.ofNullable(field.getAnnotation(Column.class))
						.map(Column::name)
						.filter(name -> !name.isEmpty())
						.orElse(field.getName()))
				.collect(Collectors.joining(", "));

		String columnValues = Arrays.stream(user.getClass().getDeclaredFields())
				.map(field -> "?")
				.collect(Collectors.joining(", "));

		System.out.println(String.format(sql, tableName, columnNames, columnValues));
		// 2026: a simplified ORM - the real Hibernate below also turns names into snake_case and
		// expands the embedded personalInfo into three columns
	}

	// ---------------------------------------------------------------- lesson 7

	static void lesson7(SessionFactory sessionFactory) {
		try (Session session = sessionFactory.openSession()) {

			session.beginTransaction();
			User user = User.builder()
					.username("ivan@gmail.com")
					.personalInfo(PersonalInfo.builder()
							.firstname("Ivan")
							.lastname("Ivanov")
							.build())
					.role(Role.ADMIN)
					.build();
			//Сохраняем сущность в БД
			session.save(user);
			session.getTransaction().commit();
		}
		show(sessionFactory, "select username, role from users");
	}

	// ---------------------------------------------------------------- lesson 8

	static void lesson8(SessionFactory sessionFactory) {
		User user = User.builder()
				.username("ivan@gmail.com")
				.personalInfo(PersonalInfo.builder()
						.firstname("Ivan")
						.lastname("Ivanov")
						.birthDate(new Birthday(LocalDate.of(2000, 1, 19)))
						.build())
				.role(Role.ADMIN)
				.build();
		try (Session session = sessionFactory.openSession()) {

			session.beginTransaction();
			//Сохраняем сущность в БД
			session.save(user);
			session.getTransaction().commit();
		}
		show(sessionFactory, "select username, birth_date from users");
		System.out.println("-- 2026: Birthday.getAge() = " + user.getPersonalInfo().getBirthDate().getAge() + " (not stored, computed)");
	}

	// ---------------------------------------------------------------- lesson 9

	static void lesson9(SessionFactory sessionFactory) {
		try (Session session = sessionFactory.openSession()) {

			session.beginTransaction();
			User user = User.builder()
					.username("ivan2@gmail.com")
					.personalInfo(PersonalInfo.builder()
							.firstname("Ivan")
							.lastname("Ivanov")
							.birthDate(new Birthday(LocalDate.of(2000, 1, 19)))
							.build())
					.info("{\r\n"
							+ "    \"glossary\": {\r\n"
							+ "        \"title\": \"example glossary\",\r\n"
							+ "		\"GlossDiv\": {\r\n"
							+ "            \"title\": \"S\",\r\n"
							+ "			\"GlossList\": {\r\n"
							+ "                \"GlossEntry\": {\r\n"
							+ "                    \"ID\": \"SGML\",\r\n"
							+ "					\"SortAs\": \"SGML\",\r\n"
							+ "					\"GlossTerm\": \"Standard Generalized Markup Language\",\r\n"
							+ "					\"Acronym\": \"SGML\",\r\n"
							+ "					\"Abbrev\": \"ISO 8879:1986\",\r\n"
							+ "					\"GlossDef\": {\r\n"
							+ "                        \"para\": \"A meta-markup language, used to create markup languages such as DocBook.\",\r\n"
							+ "						\"GlossSeeAlso\": [\"GML\", \"XML\"]\r\n"
							+ "                    },\r\n"
							+ "					\"GlossSee\": \"markup\"\r\n"
							+ "                }\r\n"
							+ "            }\r\n"
							+ "        }\r\n"
							+ "    }\r\n"
							+ "}")
					.role(Role.ADMIN)
					.build();
			//Сохраняем сущность в БД
			session.save(user);
			session.getTransaction().commit();
		}
		// 2026: jsonb is real JSON for PostgreSQL - it can look inside
		show(sessionFactory, "select info -> 'glossary' -> 'GlossDiv' ->> 'title' from users");
	}

	// ---------------------------------------------------------------- lesson 10 (= lesson 11)

	static void lesson10(SessionFactory sessionFactory) {
		given(sessionFactory, ivan());
		try (Session session = sessionFactory.openSession()) {

			session.beginTransaction();
			// 2026: в уроке @Id был username - session.get(User.class, "ivan@gmail.com"); теперь id - число
			User user = session.get(User.class, 1L);
			System.out.println(user);
			session.getTransaction().commit();
		}
	}

	// ---------------------------------------------------------------- lesson 12 (= lesson 13)

	static void lesson12(SessionFactory sessionFactory) {
		given(sessionFactory, ivan());
		try (Session session = sessionFactory.openSession()) {

			session.beginTransaction();
			// 2026: в уроке session.get(User.class, "ivan@gmail.com") и user1.setLastname(...)
			User user1 = session.get(User.class, 1L);
			user1.getPersonalInfo().setLastname("Petrov");
			session.flush();

			//User user2 = session.get(User.class, "ivan@gmail.com");
			// 2026: the same get again - no select in the log: the user comes from the first-level cache
			User user2 = session.get(User.class, 1L);
			System.out.println("-- 2026: user1 == user2: " + (user1 == user2));

//			session.evict(user1);
//			session.clear();
//			session.close();

			session.getTransaction().commit();
		}
	}

	// ---------------------------------------------------------------- lesson 14

	static void lesson14(SessionFactory sessionFactory) {
		given(sessionFactory, User.builder()
				.username("ivan@gmail.com")
				.personalInfo(PersonalInfo.builder().lastname("Ivanov").firstname("Ivan").build())
				.build());
		//По отношению к любой из сессий User нах-ся в состоянии Transient
		User user = User.builder()
			// 2026: в уроке @Id был username, и объект с тем же username был "той же" строкой таблицы.
			// Теперь строку определяет id; опечатка "ivan@gamil.com" исправлена
			.id(1L)
			.username("ivan@gmail.com")
			.personalInfo(PersonalInfo.builder()
					.lastname("Ivanov")
					.firstname("Ivan")
					.build())
			.build();

//		try (SessionFactory sessionFactory = HibernateUtil.buildSessionFactory();
//			 Session session1 = sessionFactory.openSession()) {
//			session1.beginTransaction();
//			//В 30 строчке User будет в Persistent состоянии по отношению к session1, но все еще в состоянии transient по отношению
//			//к session 2, потому что не был никак проассоциирован с этой сессией
//			session1.saveOrUpdate(user);
//
//			//Закрываем сессию - сессия перестает существовать
//			session1.getTransaction().commit();
//		}

		try (Session session2 = sessionFactory.openSession()) {
				//Смотря в дебаге на session2 мы видим, что PC = null
				session2.beginTransaction();
				user.getPersonalInfo().setFirstname("Sveta");
				System.out.println("-- 2026: before refresh: " + user.getPersonalInfo().getFirstname());
				//В кэше появляется user
				//session2.delete(user);
				//session2.refresh(user);
				//session2.merge(user);
				session2.refresh(user);
				System.out.println("-- 2026: after refresh (the row in the database wins): " + user.getPersonalInfo().getFirstname());

				//Транзакция завершается, user переходит в состояние removed по отношению к session2
				// 2026: это комментарий к варианту с delete; в коде - refresh
				session2.getTransaction().commit();
		}
	}

	// ---------------------------------------------------------------- lessons 15-18

	static void lesson15(SessionFactory sessionFactory) {
		//По отношению к любой из сессий User нах-ся в состоянии Transient
		User user = User.builder()
			.username("ivan@gmail.com")
			.personalInfo(PersonalInfo.builder()
					.lastname("Ivanov")
					.firstname("Ivan")
					.build())
			.build();
		log.info("User entity in transient state, object: {}", user);

		Session session1 = sessionFactory.openSession();
		try(session1) {
			var transaction = session1.beginTransaction();
			log.info("Transaction is created, {}", transaction);

			session1.saveOrUpdate(user);
			log.info("User is in persistent state: {}, session {}", user, session1);

			session1.getTransaction().commit();
		}

		log.warn("User is in detached state: {}, session is closed {}", user, session1 );
	}

	// ---------------------------------------------------------------- lesson 19

	static void lesson19(SessionFactory sessionFactory) {
		//По отношению к любой из сессий User нах-ся в состоянии Transient
		User user = User.builder()
			.username("peter@gmail.com")
			.personalInfo(PersonalInfo.builder()
					.lastname("Petrov")
					.firstname("Peter")
					.build())
			.build();
		log.info("User entity in transient state, object: {}", user);

		Session session1 = sessionFactory.openSession();
		try(session1) {
			var transaction = session1.beginTransaction();
			log.info("Transaction is created, {}", transaction);

			session1.saveOrUpdate(user);
			log.info("User is in persistent state: {}, session {}", user, session1);

			session1.getTransaction().commit();
		}
		show(sessionFactory, "select firstname, lastname from users");
	}

	// ---------------------------------------------------------------- lesson 20

	static void lesson20(SessionFactory sessionFactory) {
		User user = User.builder()
			.username("peter2@gmail.com")
			.personalInfo(PersonalInfo.builder()
					.lastname("Petrov")
					.firstname("Peter")
					.build())
			.build();
		log.info("User entity in transient state, object: {}", user);

		Session session1 = sessionFactory.openSession();
		try(session1) {
			var transaction = session1.beginTransaction();
			session1.saveOrUpdate(user);
			session1.getTransaction().commit();
		}
		// 2026: IDENTITY - the insert has no id column; the database gives the id, Hibernate reads it back
		log.info("Generated id: {}", user.getId());
	}

	// ---------------------------------------------------------------- lesson 21

	static void lesson21(SessionFactory sessionFactory) {
		// 2026: в ветке Lesson_21 PersonalInfo был @EmbeddedId - составным ключом (firstname + lastname + birth_date),
		// поэтому дата рождения стала обязательной. Итоговые сущности снова с числовым id, и этот урок
		// здесь просто сохраняет пользователя; ключ из трёх колонок - только в ветке Lesson_21
		User user = User.builder()
			.username("peter3@gmail.com")
			.personalInfo(PersonalInfo.builder()
					.lastname("Petrov")
					.firstname("Peter")
					.birthDate(new Birthday(LocalDate.of(2000, 1, 1)))
					.build())
			.build();
		Session session1 = sessionFactory.openSession();
		try(session1) {
			session1.beginTransaction();
			session1.saveOrUpdate(user);
			session1.getTransaction().commit();
		}
	}

	// ---------------------------------------------------------------- lessons 22-23

	static void lesson23(SessionFactory sessionFactory) {
        Company company = Company.builder()
                .name("Google")
                .build();
        User user = User.builder()
                .username("petr@gmail.com")
                .personalInfo(PersonalInfo.builder()
                        .lastname("Petrov")
                        .firstname("Petr")
                        .birthDate(new Birthday(LocalDate.of(2000, 1, 2)))
                        .build())
                .company(company)
                .build();

        Session session1 = sessionFactory.openSession();
        try (session1) {
            Transaction transaction = session1.beginTransaction();

            session1.save(company);
            session1.save(user);

            session1.getTransaction().commit();
        }
	}

	// ---------------------------------------------------------------- lesson 24

	static void lesson24(SessionFactory sessionFactory) {
		Company google = Company.builder().name("Google").build();
		User petr = User.builder().username("petr@gmail.com").company(google).build();
		given(sessionFactory, google, petr);
        Session session1 = sessionFactory.openSession();
        try (session1) {
            Transaction transaction = session1.beginTransaction();

            User user1 = session1.get(User.class, 1L);
            // 2026: в ветке Lesson_24 было @ManyToOne(optional = false, fetch = LAZY) - компания приходила
            // прокси-объектом и загружалась отдельным select при первом обращении. Итог курса - EAGER:
            // один select с join, и компания - настоящий объект
            System.out.println("-- 2026: company class: " + user1.getCompany().getClass().getSimpleName());

            session1.getTransaction().commit();
        }
	}

	// ---------------------------------------------------------------- lessons 25-26 (= HibernateRunner)

	static void lesson26(SessionFactory sessionFactory) {
        Company company = Company.builder()
                .name("Amazon")
                .build();
        User user = User.builder()
                .username("ivan@gmail.com")
                .personalInfo(PersonalInfo.builder()
                        .lastname("Petrov")
                        .firstname("Petr")
                        .birthDate(new Birthday(LocalDate.of(2000, 1, 2)))
                        .build())
                .company(company)
                .build();

        Session session1 = sessionFactory.openSession();
        try (session1) {
            Transaction transaction = session1.beginTransaction();

            // 2026: only the user is saved - the cascade on User.company inserts the new company first
            session1.save(user);

            session1.getTransaction().commit();
        }
	}

	// ---------------------------------------------------------------- lessons 27-28 (tests addUserToNewCompany, oneToMany, deleteCompany)

	static void lesson27(SessionFactory sessionFactory) {
        {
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
        }
        {
	        @Cleanup var session = sessionFactory.openSession();
	        session.beginTransaction();

	        // 2026: в тесте session.get(Company.class, 5) - id из базы автора; здесь это компания выше
	        var company = session.get(Company.class, 1);
	        System.out.println(company.getUsers());

	        session.getTransaction().commit();
        }
        {
        @Cleanup var session = sessionFactory.openSession();
        session.beginTransaction();

        // 2026: в тесте session.get(Company.class, 8)
        var company = session.get(Company.class, 1);
        session.delete(company);

        session.getTransaction().commit();
        }
        // 2026: Company.users is cascade ALL - the company's users are deleted with it
        show(sessionFactory, "select count(*) from users");
	}

	// ---------------------------------------------------------------- lesson 29

	static void lesson29(SessionFactory sessionFactory) {
		// 2026: в уроке менялись только аннотации: @ToString(exclude = ...) и @EqualsAndHashCode(of = "username"/"name").
		// Без exclude toString шёл бы по кругу user -> company -> users -> user... (StackOverflowError),
		// а hashCode по всем полям менялся бы после save (появляется id) - объект "терялся" в HashSet
		Integer companyId = Database.companyWithUsers(sessionFactory, "Google", "anna@gmail.com", "oleg@gmail.com");
		try (Session session = sessionFactory.openSession()) {
			Company company = session.get(Company.class, companyId);
			System.out.println("-- 2026: " + company + " has " + company.getUsers());
		}
	}

	// ---------------------------------------------------------------- lessons 30-34 (test checkOneToOne)

	static void lesson30(SessionFactory sessionFactory) {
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
        }
	}

	// ---------------------------------------------------------------- 2026

	static void fixes2026(SessionFactory sessionFactory) {
		// 1. Deleting one user. In 2022 User.company was cascade ALL (REMOVE included): this delete removed
		//    the company, and through Company.users (cascade ALL) - oleg too
		Integer companyId = Database.companyWithUsers(sessionFactory, "Google", "anna@gmail.com", "oleg@gmail.com");
		try (Session session = sessionFactory.openSession()) {
			session.beginTransaction();
			User anna = session.createQuery("from User where username = 'anna@gmail.com'", User.class).getSingleResult();
			session.delete(anna);
			session.getTransaction().commit();
		}
		show(sessionFactory, "select (select count(*) from company), (select string_agg(username, ', ') from users)");
		// 2. A user with a birthday is one INSERT. In 2022 Birthday had no equals, the dirty check always saw a
		//    change, and an UPDATE of the same row followed (look for "update" right after this insert: there is none)
		Database.reset(sessionFactory);
		try (Session session = sessionFactory.openSession()) {
			session.beginTransaction();
			session.save(User.builder().username("ivan@gmail.com")
					.personalInfo(PersonalInfo.builder().birthDate(new Birthday(LocalDate.of(2000, 1, 19))).build())
					.build());
			session.getTransaction().commit();
		}
	}
}
