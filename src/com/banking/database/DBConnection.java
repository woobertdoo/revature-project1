package com.banking.database;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;

public class DBConnection {
	public Connection getConnection() {
		String dbUrl = "jdbc:mysql://localhost:3306/banking_database?useSSL=false";
		String dbUsername = "woobertdoo";
		String dbPass = "W0byeWoob!";

		try {
			Connection conn = DriverManager.getConnection(dbUrl, dbUsername, dbPass);

			if (conn != null) {
				return conn;
			} else {
				System.out.println("Incorrect credentials");
				return null;
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return null;
	}

	public void insertCustomer(Customer customer) {
		String sql = "INSERT INTO customers (customer_id, customer_name, email, phone) VALUES (?, ?, ?, ?)";

		try (Connection conn = getConnection(); PreparedStatement statement = conn.prepareStatement(sql)) {
			statement.setLong(1, customer.getId());
			statement.setString(2, customer.getName());
			statement.setString(3, customer.getEmail());
			statement.setString(4, customer.getPhoneNumber());

			int rowsAffected = statement.executeUpdate();
			if (rowsAffected != 1) {
				System.err.println("Incorrect number of rows affected");
			} else {
				System.out.println("Added Customer");
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void insertAccount(Account account) {
		String sql = "INSERT INTO accounts (account_number, customer_id, account_type, balance, created_date) "
				+ "VALUES (?, ?, ?, ?, ?)";
		try (Connection conn = getConnection(); PreparedStatement statement = conn.prepareStatement(sql)) {
			statement.setLong(1, account.getAccountNumber());
			statement.setLong(2, account.getOwnerId());
			statement.setString(3, account.getAccountType());
			statement.setDouble(4, account.getBalance());
			statement.setDate(5, Date.valueOf(LocalDate.now()));

			int rowsAffected = statement.executeUpdate();
			if (rowsAffected != 1) {
				System.err.println("Incorrect number of rows affected");
			} else {
				System.out.println("Created Account Number " + account.getAccountNumber());
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public Account getAccountFromNum(long accountNum) throws InvalidAccountException {
		String sql = "SELECT * FROM accounts WHERE account_number=?";
		Account acc = new Account();

		try (Connection conn = getConnection(); PreparedStatement statement = conn.prepareStatement(sql);) {
			statement.setLong(1, accountNum);

			try (ResultSet res = statement.executeQuery()) {
				if (res.next()) {
					acc.setAccountNumber(accountNum);
					acc.setAccountType(res.getString("account_type"));
					acc.setBalance(res.getDouble("balance"));
					acc.setOwnerId(res.getLong("customer_id"));
					return acc;
				} else {
					throw new InvalidAccountException("Error: Could not find account number " + accountNum);
				}
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
	}

	public Customer getCustomerFromId(long customer_id) throws InvalidAccountException {
		String sql = "SELECT * FROM customers WHERE customer_id=?";
		Customer cust = new Customer(customer_id);
		try (Connection conn = getConnection(); PreparedStatement statement = conn.prepareStatement(sql);) {
			statement.setLong(1, customer_id);

			try (ResultSet res = statement.executeQuery()) {
				if (res.next()) {
					cust.setName(res.getString("customer_name"));
					cust.setEmail(res.getString("email"));
					cust.setPhoneNumber(res.getString("phone"));
					return cust;
				} else {
					throw new InvalidAccountException("Could not find customer with id " + customer_id);
				}
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return null;
	}
}
