package com.banking.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;

class DBConnectionTest {

	private Connection connection;
	private DBConnection repository;

	@BeforeEach
	void setUp() throws SQLException {
		connection = mock(Connection.class);
		repository = new DBConnection(() -> connection);
	}

	@Test
	void insertCustomerBindsCustomerFields() throws SQLException {
		System.out.println("INSERT CUSTOMER TEST");
		PreparedStatement statement = mock(PreparedStatement.class);
		Customer customer = new Customer("Ada", "ada@example.com", "555-0100");

		when(
				connection.prepareStatement(
						"INSERT INTO customers (customer_id, customer_name, email, phone) VALUES (?, ?, ?, ?)"))
				.thenReturn(statement);
		when(statement.executeUpdate()).thenReturn(1);

		repository.insertCustomer(customer);

		verify(statement).setLong(1, customer.getId());
		verify(statement).setString(2, "Ada");
		verify(statement).setString(3, "ada@example.com");
		verify(statement).setString(4, "555-0100");
		verify(statement).executeUpdate();
		verify(statement).close();
		verify(connection).close();
		System.out.println("INSERT CUSTOMER TEST FINISHED");
	}

	@Test
	void insertAccountBindsAllAccountFields() throws SQLException {
		System.out.println("INSERT ACCOUNT TEST");
		PreparedStatement statement = mock(PreparedStatement.class);
		Account account = new Account();
		account.setAccountNumber(100123L);
		account.setOwnerId(100001L);
		account.setAccountType("SAVINGS");
		account.setBalance(250.75);

		when(
				connection.prepareStatement(
						"INSERT INTO accounts (account_number, customer_id, account_type, balance, created_date) "
								+ "VALUES (?, ?, ?, ?, ?)"))
				.thenReturn(statement);
		when(statement.executeUpdate()).thenReturn(1);

		repository.insertAccount(account);

		verify(statement).setLong(1, 100123L);
		verify(statement).setLong(2, 100001L);
		verify(statement).setString(3, "SAVINGS");
		verify(statement).setDouble(4, 250.75);
		verify(statement).setDate(5, java.sql.Date.valueOf(LocalDate.now()));
		verify(statement).executeUpdate();
		System.out.println("INSERT ACCOUNT TEST COMPLETED");
	}

	@Test
	void getAccountFromNumberMapsResultSet() throws Exception {
		System.out.println("GET ACCOUNT TEST");
		PreparedStatement statement = mock(PreparedStatement.class);
		ResultSet resultSet = mock(ResultSet.class);

		when(connection.prepareStatement("SELECT * FROM accounts WHERE account_number=?")).thenReturn(statement);
		when(statement.executeQuery()).thenReturn(resultSet);
		when(resultSet.next()).thenReturn(true);
		when(resultSet.getString("account_type")).thenReturn("CHECKING");
		when(resultSet.getDouble("balance")).thenReturn(500.25);
		when(resultSet.getLong("customer_id")).thenReturn(100001L);
		when(resultSet.getDate("created_date")).thenReturn(java.sql.Date.valueOf(LocalDate.of(2026, 1, 15)));

		Account account = repository.getAccountFromNum(100123L);

		assertEquals(100123L, account.getAccountNumber());
		assertEquals("CHECKING", account.getAccountType());
		assertEquals(500.25, account.getBalance(), 0.001);
		assertEquals(100001L, account.getOwnerId());
		assertEquals(LocalDate.of(2026, 1, 15), account.getCreatedDate());
		verify(statement).setLong(1, 100123L);
		System.out.println("GET ACCOUNT TEST COMPLETED");
	}

	@Test
	void getAccountFromNumberThrowsForMissingAccount() throws SQLException {
		System.out.println("GET ACCOUNT MISSING TEST");
		PreparedStatement statement = mock(PreparedStatement.class);
		ResultSet resultSet = mock(ResultSet.class);

		when(connection.prepareStatement("SELECT * FROM accounts WHERE account_number=?")).thenReturn(statement);
		when(statement.executeQuery()).thenReturn(resultSet);
		when(resultSet.next()).thenReturn(false);

		assertThrows(InvalidAccountException.class, () -> repository.getAccountFromNum(999999L));
		System.out.println("GET ACCOUNT MISSING TEST COMPLETED");
	}

	@Test
	void getCustomerFromIdMapsResultSet() throws Exception {
		System.out.println("GET CUSTOMER TEST");
		PreparedStatement statement = mock(PreparedStatement.class);
		ResultSet resultSet = mock(ResultSet.class);

		when(connection.prepareStatement("SELECT * FROM customers WHERE customer_id=?")).thenReturn(statement);
		when(statement.executeQuery()).thenReturn(resultSet);
		when(resultSet.next()).thenReturn(true);
		when(resultSet.getString("customer_name")).thenReturn("Ada");
		when(resultSet.getString("email")).thenReturn("ada@example.com");
		when(resultSet.getString("phone")).thenReturn("555-0100");

		Customer customer = repository.getCustomerFromId(100001L);

		assertEquals("Ada", customer.getName());
		assertEquals("ada@example.com", customer.getEmail());
		assertEquals("555-0100", customer.getPhoneNumber());
		System.out.println("GET CUSTOMER TEST COMPLETED");
	}

	@Test
	void depositUpdatesBalanceAndCreatesTransaction() throws SQLException {
		System.out.println("DEPOSIT TEST");
		PreparedStatement updateStatement = mock(PreparedStatement.class);
		PreparedStatement transactionStatement = mock(PreparedStatement.class);

		when(connection.prepareStatement("UPDATE accounts SET balance=? WHERE account_number=?"))
				.thenReturn(updateStatement);
		when(updateStatement.executeUpdate()).thenReturn(1);

		when(
				connection.prepareStatement(
						"INSERT INTO transactions "
								+ "(transaction_id, account_number, transaction_type, transaction_direction, amount, transaction_ref, transaction_time)"
								+ "VALUES (?, ?, ?, ?, ?, ?, ?)"))
				.thenReturn(transactionStatement);
		when(transactionStatement.executeUpdate()).thenReturn(1);

		repository.depositIntoAccount(100123L, 600.25, 100.25);

		verify(connection).setAutoCommit(false);
		verify(updateStatement).setDouble(1, 600.25);
		verify(updateStatement).setLong(2, 100123L);
		verify(transactionStatement).setLong(eq(2), eq(100123L));
		verify(transactionStatement).setString(eq(3), eq("DEPOSIT"));
		verify(transactionStatement).setString(eq(4), eq("IN"));
		verify(transactionStatement).setDouble(eq(5), eq(100.25));
		verify(transactionStatement).setTimestamp(eq(7), any(Timestamp.class));
		verify(connection).commit();
		verify(connection, never()).rollback();
		System.out.println("DEPOSIT TEST COMPLETED");
	}

	@Test
	void withdrawalRollsBackWhenBalanceUpdateFails() throws SQLException {
		PreparedStatement updateStatement = mock(PreparedStatement.class);
		System.out.println("WITHDRAWL ROLLBACK TEST");

		when(connection.prepareStatement("UPDATE accounts SET balance=? WHERE account_number=?"))
				.thenReturn(updateStatement);
		when(updateStatement.executeUpdate()).thenReturn(0);

		repository.withdrawFromAccount(100123L, 400.00, 100.00);

		verify(connection).setAutoCommit(false);
		verify(connection).rollback();
		verify(connection, never()).commit();
		verify(connection, never()).prepareStatement(org.mockito.ArgumentMatchers.contains("INSERT INTO transactions"));
		System.out.println("WITHDRAWL ROLLBACK TEST COMPLETED");
	}

	@Test
	void transferCommitsBothBalancesAndBothTransactions() throws SQLException {
		System.out.println("TRANSFER TEST");
		PreparedStatement balanceStatement = mock(PreparedStatement.class);
		PreparedStatement transactionStatement = mock(PreparedStatement.class);

		Account sender = new Account();
		sender.setAccountNumber(100123L);
		sender.setBalance(500.00);

		Account receiver = new Account();
		receiver.setAccountNumber(100124L);
		receiver.setBalance(200.00);

		when(connection.prepareStatement("UPDATE accounts SET balance=? WHERE account_number=?"))
				.thenReturn(balanceStatement);
		when(balanceStatement.executeUpdate()).thenReturn(1);

		when(
				connection.prepareStatement(
						"INSERT INTO transactions "
								+ "(transaction_id, account_number, transaction_type, transaction_direction, amount, transaction_ref, transaction_time)"
								+ "VALUES (?, ?, ?, ?, ?, ?, ?)"))
				.thenReturn(transactionStatement);
		when(transactionStatement.executeUpdate()).thenReturn(1);

		repository.transferBetweenAccounts(sender, receiver, 75.00);

		verify(balanceStatement).setDouble(1, 275.00);
		verify(balanceStatement).setLong(2, 100124L);
		verify(balanceStatement).setDouble(1, 425.00);
		verify(balanceStatement).setLong(2, 100123L);
		verify(transactionStatement, org.mockito.Mockito.times(2)).executeUpdate();
		verify(connection).commit();
		verify(connection, never()).rollback();
		System.out.println("TRANSFER TEST COMPLETED");
	}

	@Test
	void getTransactionHistoryMapsAllRows() throws SQLException {
		System.out.println("GET TRANSACTIONS TEST");
		PreparedStatement statement = mock(PreparedStatement.class);
		ResultSet resultSet = mock(ResultSet.class);
		LocalDateTime timestamp = LocalDateTime.of(2026, 12, 15, 10, 30);

		when(connection.prepareStatement("SELECT * FROM transactions WHERE account_number=?")).thenReturn(statement);
		when(statement.executeQuery()).thenReturn(resultSet);
		when(resultSet.next()).thenReturn(true, true, false);
		when(resultSet.getLong("transaction_id")).thenReturn(200001L, 200002L);
		when(resultSet.getLong("account_number")).thenReturn(100123L, 100123L);
		when(resultSet.getDouble("amount")).thenReturn(50.0, 25.0);
		when(resultSet.getString("transaction_direction")).thenReturn("IN", "OUT");
		when(resultSet.getTimestamp("transaction_time"))
				.thenReturn(Timestamp.valueOf(timestamp), Timestamp.valueOf(timestamp));
		when(resultSet.getString("transaction_type")).thenReturn("DEPOSIT", "WITHDRAWL");
		when(resultSet.getString("transaction_ref"))
				.thenReturn("4abf5d4e-3b3d-4d5d-9238-9a5f1b7e31cc", "13a7a8ee-ead4-4f0d-8e7e-3ed9f44ca5dd");

		List<Transaction> transactions = repository.getTransactionHistory(100123L);

		assertEquals(2, transactions.size());
		assertEquals(
				200001L,
				transactions.get(0)
						.getTransactionID());
		assertEquals(
				"DEPOSIT",
				transactions.get(0)
						.getTransactionType());
		assertEquals(
				"WITHDRAWL",
				transactions.get(1)
						.getTransactionType());
		System.out.println("GET TRANSACTIONS TEST COMPLETED");
	}
}
