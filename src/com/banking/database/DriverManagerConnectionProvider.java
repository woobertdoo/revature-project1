package com.banking.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;

public final class DriverManagerConnectionProvider implements ConnectionProvider {
	private final String url;
	private final String username;
	private final String password;

	public DriverManagerConnectionProvider() {
		this(System.getenv()
				.getOrDefault("BANKING_DB_URL", "jdbc:mysql://localhost:3306/banking_database?useSSL=false"),
				Objects.requireNonNull(System.getenv("BANKING_DB_USERNAME"), "Set BANKING_DB_USERNAME"),
				Objects.requireNonNull(System.getenv("BANKING_DB_PASSWORD"), "Set BANKING_DB_PASSWORD"));
	}

	public DriverManagerConnectionProvider(String url, String username, String password) {
		this.url = Objects.requireNonNull(url);
		this.username = Objects.requireNonNull(username);
		this.password = Objects.requireNonNull(password);
	}

	@Override
	public Connection getConnection() throws SQLException {
		return DriverManager.getConnection(url, username, password);
	}
}
