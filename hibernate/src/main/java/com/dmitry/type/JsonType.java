package com.dmitry.type;

import java.io.Serializable;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Objects;
import org.hibernate.HibernateException;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.usertype.UserType;

/* Описание (2026): свой тип Hibernate (урок 9) - как хранить строку с JSON в колонке PostgreSQL типа jsonb.
 * Интерфейс UserType: какой SQL-тип (sqlTypes), какой Java-класс (returnedClass), как прочитать из ResultSet
 * (nullSafeGet) и записать в PreparedStatement (nullSafeSet), как сравнивать и копировать значения.
 * В 2022 это была заготовка IDE (все методы возвращали null/false): курс перешёл на готовый JsonBinaryType
 * из библиотеки hibernate-types (он и подключён в HibernateUtil). fix 2026: методы дописаны, тест - JsonTypeTest. */
public class JsonType implements UserType{

	@Override
	public int[] sqlTypes() {
		// fix 2026: было return null - Hibernate не знал бы, какой тип колонки
		return new int[] {Types.OTHER};
	}

	@Override
	public Class returnedClass() {
		// fix 2026: было return null
		return String.class;
	}

	@Override
	public boolean equals(Object x, Object y) throws HibernateException {
		// fix 2026: было return false - значение всегда считалось изменённым (лишние UPDATE)
		return Objects.equals(x, y);
	}

	@Override
	public int hashCode(Object x) throws HibernateException {
		// fix 2026: было return 0
		return Objects.hashCode(x);
	}

	@Override
	public Object nullSafeGet(ResultSet rs, String[] names, SharedSessionContractImplementor session, Object owner)
			throws HibernateException, SQLException {
		// fix 2026: было return null - значение из базы терялось; jsonb читается как текст
		return rs.getString(names[0]);
	}

	@Override
	public void nullSafeSet(PreparedStatement st, Object value, int index, SharedSessionContractImplementor session)
			throws HibernateException, SQLException {
		// fix 2026: метод был пустой - в базу ничего не писалось. Types.OTHER: драйвер PostgreSQL передаёт
		// строку без типа, и сервер сам приводит её к jsonb (с проверкой, что это JSON)
		if (value == null) {
			st.setNull(index, Types.OTHER);
		} else {
			st.setObject(index, value, Types.OTHER);
		}
	}

	@Override
	public Object deepCopy(Object value) throws HibernateException {
		// fix 2026: было return null - String неизменяемый, копия - он сам
		return value;
	}

	@Override
	public boolean isMutable() {
		return false;
	}

	@Override
	public Serializable disassemble(Object value) throws HibernateException {
		// fix 2026: было return null (кэш второго уровня хранил бы пустоту)
		return (Serializable) value;
	}

	@Override
	public Object assemble(Serializable cached, Object owner) throws HibernateException {
		// fix 2026: было return null
		return cached;
	}

	@Override
	public Object replace(Object original, Object target, Object owner) throws HibernateException {
		// fix 2026: было return null - merge затирал бы значение
		return original;
	}

}
