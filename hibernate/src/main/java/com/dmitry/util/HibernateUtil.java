package com.dmitry.util;

import org.hibernate.SessionFactory;
import org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy;
import org.hibernate.cfg.Configuration;
import com.dmitry.converter.BirthdayConverter;
import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import lombok.experimental.UtilityClass;

/* Описание (2026): создаёт SessionFactory - один на приложение, дорогой объект: читает hibernate.cfg.xml,
 * строит метаданные всех сущностей и пул соединений. Здесь же общие настройки курса: имена колонок
 * в snake_case (CamelCaseToUnderscoresNamingStrategy, урок 2), конвертер Birthday (урок 8) и тип JSON (урок 9).
 * Появился на уроке 14, до этого то же самое было в каждом main. */
@UtilityClass
public class HibernateUtil {

	public static SessionFactory buildSessionFactory() {

		Configuration configuration = new Configuration();
		configuration.setPhysicalNamingStrategy(new CamelCaseToUnderscoresNamingStrategy());
		configuration.addAttributeConverter(new BirthdayConverter(), true);
		configuration.registerTypeOverride(new JsonBinaryType());
		configuration.configure();
		// 2026: -Dhibernate.connection.url=... (и любые другие hibernate.*) перекрывают hibernate.cfg.xml -
		// так тесты, CI и ./run.sh подключаются к своей базе без правки файла
		System.getProperties().stringPropertyNames().stream()
				.filter(name -> name.startsWith("hibernate."))
				.forEach(name -> configuration.setProperty(name, System.getProperty(name)));

		return configuration.buildSessionFactory();
	}
}
