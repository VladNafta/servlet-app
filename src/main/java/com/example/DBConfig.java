package com.example;

import javax.naming.InitialContext;
import javax.sql.DataSource;
import java.sql.Connection;

public class DBConfig {

    public static Connection getConnection() throws Exception {
        DataSource ds = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/MyDB");
        return ds.getConnection();
    }
}
