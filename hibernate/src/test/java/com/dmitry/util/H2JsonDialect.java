package com.dmitry.util;

import java.sql.Types;

import org.hibernate.dialect.H2Dialect;

/**
 * 2026: the H2 dialect of the tests. The column of User.info is mapped with JsonBinaryType (the SQL type OTHER), and
 * the dialect of Hibernate 5.6 has no column type for it ("No Dialect mapping for JDBC type: 1111"). In H2 2.x
 * that column is a JSON column.
 */
public class H2JsonDialect extends H2Dialect {

    public H2JsonDialect() {
        registerColumnType(Types.OTHER, "json");
    }
}
