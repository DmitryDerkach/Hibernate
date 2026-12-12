package com.dmitry.runner;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import javax.persistence.LockModeType;
import javax.persistence.Query;
import javax.persistence.QueryHint;
import javax.transaction.Transactional;

import org.hibernate.LockMode;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.annotations.QueryHints;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;
import org.hibernate.graph.SubGraph;
import org.hibernate.jdbc.Work;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dmitry.dao.CompanyRepository;
import com.dmitry.dao.PaymentRepository;
import com.dmitry.dao.UserRepository;
import com.dmitry.dto.UserCreateDto;
import com.dmitry.entity.Birthday;
import com.dmitry.entity.Company;
import com.dmitry.entity.Payment;
import com.dmitry.entity.PersonalInfo;
import com.dmitry.entity.Role;
import com.dmitry.entity.User;
import com.dmitry.entity.UserChat;
import com.dmitry.interceptor.GlobalInterceptor;
import com.dmitry.mapper.CompanyReadMapper;
import com.dmitry.mapper.UserCreateMapper;
import com.dmitry.mapper.UserReadMapper;
import com.dmitry.service.UserService;
import com.dmitry.util.HibernateUtil;
import com.dmitry.util.TestDataImporter;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class HibernateRunner {
	
    @Transactional
    public static void main(String[] args) throws SQLException {
        try (SessionFactory sessionFactory = HibernateUtil.buildSessionFactory()) {
            // fix 2026: the runner used the company and the user with id 1 of the author's database; the demo data of the
            // course (companies, users, chats, payments) is imported first now. hbm2ddl.auto=create gives empty tables on every start
            TestDataImporter.importData(sessionFactory);
            var session = (Session) Proxy.newProxyInstance(SessionFactory.class.getClassLoader(), new Class[]{Session.class},
                    (proxy, method, args1) -> method.invoke(sessionFactory.getCurrentSession(), args1));
            session.beginTransaction();
            
            UserRepository userRepository = new UserRepository(session);
            CompanyRepository companyRepository = new CompanyRepository(session);
            
            CompanyReadMapper companyReadMapper = new CompanyReadMapper();
            UserReadMapper userReadMapper = new UserReadMapper(companyReadMapper);
            UserCreateMapper userCreateMapper = new UserCreateMapper(companyRepository);
                
            UserService userService = new UserService(userRepository, userReadMapper, userCreateMapper);

            userService.findById(1L).ifPresent(user -> System.out.println(user));
            
            //Создаем объект для передачи его в UserService create() метод:
            UserCreateDto userCreateDto = new UserCreateDto(
            		PersonalInfo.builder()
            			.firstname("Liza")
            			.lastname("Stepanova")
            			.birthDate(LocalDate.now())
            			.build(),
            		"liza@gmail.com",
            		null,
            		Role.USER,
            		1
            		);
            userService.create(userCreateDto);

            session.getTransaction().commit();
        }
    }
    
}
       
