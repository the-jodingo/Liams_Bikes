package com.liam.bikes.dao;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/** Looks up the container-managed connection pool declared in META-INF/context.xml. */
public final class Database {
    private Database() {}

    public static DataSource lookup() {
        try {
            Context env = (Context) new InitialContext().lookup("java:comp/env");
            return (DataSource) env.lookup("jdbc/BikeDB");
        } catch (NamingException e) {
            throw new IllegalStateException("JNDI DataSource jdbc/BikeDB not found. Check META-INF/context.xml", e);
        }
    }
}
