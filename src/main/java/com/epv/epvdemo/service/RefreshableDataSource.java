package com.epv.epvdemo.service;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.datasource.AbstractDataSource;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Slf4j
@Component
public class RefreshableDataSource extends AbstractDataSource {

    private final EpvPasswordProvider passwordProvider;
    private volatile HikariDataSource hikariDataSource;

    public RefreshableDataSource(EpvPasswordProvider passwordProvider) {
        this.passwordProvider = passwordProvider;
        this.hikariDataSource = createDataSource();
    }

    private HikariDataSource createDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:oracle:thin:@//dbhost:1521/serviceName");
        config.setUsername("dbUser");
        config.setPassword(passwordProvider.getPassword("myApp", "myDB", "dbhost"));
        config.setMaximumPoolSize(10);
        config.setConnectionTestQuery("SELECT 1 FROM DUAL");
        return new HikariDataSource(config);
    }

    @Override
    public Connection getConnection() throws SQLException {
        try {
            return hikariDataSource.getConnection();
        } catch (SQLException ex) {
            if (ex.getMessage().contains("ORA-01017")) {
                log.warn("Detected password change. Refreshing DataSource...");
                refreshDataSource();
                return hikariDataSource.getConnection();
            }
            throw ex;
        }
    }

    private synchronized void refreshDataSource() {
        HikariDataSource old = this.hikariDataSource;
        this.hikariDataSource = createDataSource();
        old.close();
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        return getConnection();
    }
}

