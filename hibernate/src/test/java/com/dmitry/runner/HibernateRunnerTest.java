package com.dmitry.runner;

import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.persistence.Column;
import javax.persistence.Query;
import javax.persistence.Table;

import org.hibernate.service.spi.Manageable;
import org.junit.Test;

import com.dmitry.entity.Birthday;
import com.dmitry.entity.Chat;
import com.dmitry.entity.Company;
import com.dmitry.entity.Language;
import com.dmitry.entity.LocaleInfo;
//import com.dmitry.entity.Manager;
import com.dmitry.entity.PersonalInfo;
import com.dmitry.entity.Profile;
//import com.dmitry.entity.Programmer;
import com.dmitry.entity.User;
import com.dmitry.entity.UserChat;
import com.dmitry.util.HibernateUtil;

import lombok.Cleanup;

public class HibernateRunnerTest {
	
	@Test
	public void checkHQL() {
        try (var sessionFactory = HibernateUtil.buildSessionFactory();
                var session = sessionFactory.openSession()) {
               session.beginTransaction();   
               
               Query query = session.createQuery("select u from User u where u.personalInfo.firstname = 'Ivan' ");
               //Получаем List Object-ов, а не User-ов
               List resultList = query.getResultList();
               
               System.out.println("РАЗДЕЛИТЕЛЬ");
               
               String name = "Ivan";
               //Query queryWithParam = session.createQuery("select u from User u where u.personalInfo.firstname = ?1 ", User.class);
               Query queryWithParam = session.createQuery("select u from User u where u.personalInfo.firstname = :firstname", User.class);
               queryWithParam.setParameter("firstname", name);

               List userList = queryWithParam.getResultList();

               session.getTransaction().commit();
           }
	}
	
//	@Test
//	public void checkInheritance() {
//        try (var sessionFactory = HibernateUtil.buildSessionFactory();
//                var session = sessionFactory.openSession()) {
//            session.beginTransaction();
//
//            var google = Company.builder()
//                    .name("Google")
//                    .build();
//            session.save(google);
//
//            Programmer programmer = Programmer.builder()
//                    .username("ivan@gmail.com")
//                    .language(Language.JAVA)
//                    .company(google)
//                    .build();
//            session.save(programmer);
//
//            Manager manager = Manager.builder()
//                    .username("sveta@gmail.com")
//                    .projectName("Starter")
//                    .company(google)
//                    .build();
//            session.save(manager);
//            session.flush();
//
//            session.clear();
//
//            var programmer1 = session.get(Programmer.class, 1L);
//            var manager1 = session.get(User.class, 2L);
//            System.out.println();
//
//
//            session.getTransaction().commit();
//           }
//	}

	@Test
	public void checkH2() {
        try (var sessionFactory = HibernateUtil.buildSessionFactory();
                var session = sessionFactory.openSession()) {
               session.beginTransaction();

               Company company = Company.builder()
            		   .name("Google")
            		   .build();
               session.save(company);        

               session.getTransaction().commit();
           }
	}
	
    @Test
    public void mapCheck() {
        try (var sessionFactory = HibernateUtil.buildSessionFactory();
             var session = sessionFactory.openSession()) {
            session.beginTransaction();
  
            Company setCompany = Company.builder()
         		   .name("Google")
         		   .build();
            
            
            User firstUser = User.builder()
            		.username("Dima")
            		.company(setCompany)
            		.build();
            
            User secondUser = User.builder()
            		.username("Petya")
            		.company(setCompany)
            		.build();
            
            setCompany.addUser(firstUser);
            setCompany.addUser(secondUser);
            
            session.save(setCompany);

            Company getCompany = session.get(Company.class, setCompany.getId());
            
            //getCompany.getUsers().forEach((user) -> System.out.println(user.getUsername()));

            getCompany.getUsers().forEach((k, v) -> System.out.println(v));

            session.getTransaction().commit();
        }
    }
	
//	@Test
//	public void checkOrdering() {
//        try (var sessionFactory = HibernateUtil.buildSessionFactory();
//                var session = sessionFactory.openSession()) {
//               session.beginTransaction();
//               
//               Company company = session.get(Company.class, 1);
//               
//               User user = User.builder()
//            		   .company(session.get(Company.class, 1))
//            		   .personalInfo(new PersonalInfo("Dima", "Derkach", new Birthday(LocalDate.of(2000, 12, 12))))
//            		   .build();
//              
//               session.merge(user);
//               
//               System.out.println(company.getUsers());
//               
//               session.getTransaction().commit();
//           }
//	}
	
	@Test
	public void localeInfo() {
        try (var sessionFactory = HibernateUtil.buildSessionFactory();
                var session = sessionFactory.openSession()) {
               session.beginTransaction();
               
               Company company = session.get(Company.class, 1);
//               List<LocaleInfo> locales = company.getLocales();
//               locales.add(new LocaleInfo("ru", "Описание на русском"));
//               locales.add(new LocaleInfo("en", "English description"));
               
               session.getTransaction().commit();
           }
	}
	
	
//    @Test
//    public void checkManyToMany() {
//        try (var sessionFactory = HibernateUtil.buildSessionFactory();
//             var session = sessionFactory.openSession()) {
//            session.beginTransaction();
//            
//            //Получаем из БД пользователя и чат
//            var user = session.get(User.class, 13L);
//            var chat = session.get(Chat.class, 1L);
//            
//            //Создаем UserChat сущность
//            UserChat userChat = UserChat.builder()
//            		.createdAt(Instant.now())
//            		.createdBy(user.getUsername())
//            		.build();
//            userChat.setUser(user);
//            userChat.setChat(chat);
//            
//            session.save(userChat);
//
//            session.getTransaction().commit();
//        }
//    }
    
    @Test
    public void checkOneToOne() {
        try (var sessionFactory = HibernateUtil.buildSessionFactory();
             var session = sessionFactory.openSession()) {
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
	
    @Test
    public void deleteCompany() {
        @Cleanup var sessionFactory = HibernateUtil.buildSessionFactory();
        @Cleanup var session = sessionFactory.openSession();
        session.beginTransaction();

        // fix 2026: the test deleted the company with id 8 of the author's database (an empty database has none):
        // the company is saved here first
        var company = Company.builder().name("To delete").build();
        session.save(company);
        session.flush();
        assertNotNull(session.get(Company.class, company.getId()));
        session.delete(company);
        session.flush();
        assertNull(session.get(Company.class, company.getId()));

        session.getTransaction().commit();
    }
    
    @Test
    public void addUserToNewCompany() {
        @Cleanup var sessionFactory = HibernateUtil.buildSessionFactory();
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
	
	
	
	@Test
	public void oneToMany() {
	        @Cleanup var sessionFactory = HibernateUtil.buildSessionFactory();
	        @Cleanup var session = sessionFactory.openSession();
	        session.beginTransaction();

	        // fix 2026: the test read the company with id 5 of the author's database; now it saves its own and reads it back
	        var saved = Company.builder().name("Google").build();
	        saved.addUser(User.builder().username("ivan@gmail.com").build());
	        session.save(saved);
	        session.flush();
	        session.clear();

	        var company = session.get(Company.class, saved.getId());
	        System.out.println(company.getUsers());
	        assertEquals(1, company.getUsers().size());

	        session.getTransaction().commit();
	    }
	@Test
	public void checkReflectionApi() throws SQLException, IllegalArgumentException, IllegalAccessException {
		User user = User.builder()
				.build();
		
		String sql = "insert into %s (%s) values (%s)";
		
		String tableName = Optional.ofNullable(user.getClass().getAnnotation(Table.class))
				.map(tableAnnotation -> tableAnnotation.schema() + "." + tableAnnotation.name())
				.orElse(user.getClass().getName());
		
		String columNames = Arrays.stream(user.getClass().getDeclaredFields())
				.map(field -> Optional.ofNullable(field.getAnnotation(Column.class))
						.map(Column::name)
						.orElse(field.getName()))
				.collect(Collectors.joining(", "));
		
		String columnValues = Arrays.stream(user.getClass().getDeclaredFields())
				.map(field -> "?")
				.collect(Collectors.joining(", "));
		
//		System.out.println(sql.format(sql, tableName, columNames, columnValues));
		
//		Connection connection = null;
//		PreparedStatement prepareStatement = connection.prepareStatement(sql.format(sql, tableName, columNames, columnValues));
//		Field[] declaredFileds = user.getClass().getDeclaredFields();	
//		for (Field declaredFiled : declaredFileds) {
//			declaredFiled.setAccessible(true);
//			prepareStatement.setObject(1, declaredFiled.get(user));
//		}
	}
}
