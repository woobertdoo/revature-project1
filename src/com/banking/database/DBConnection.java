package com.banking.database;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.utility.BankingLogger;
import com.banking.utility.NumberGenerator;

import io.github.cdimascio.dotenv.Dotenv;

public class DBConnection {
	private static Dotenv dotenv = Dotenv.configure()
			.directory("./resources")
			.load();

	private final ConnectionProvider connectionProvider;
	private static final String dbUrl = "jdbc:mysql://localhost:3306/banking_database?useSSL=false";
	private static final String dbUsername = dotenv.get("BANKING_DB_USERNAME");
	private static final String dbPass = dotenv.get("BANKING_DB_PASSWORD");

	DBConnection(ConnectionProvider connectionProvider) {
		this.connectionProvider = connectionProvider;
	}

	public DBConnection() {
		this(() -> DriverManager.getConnection(dbUrl, dbUsername, dbPass));
		setStartingKeys();
	}

	public Connection getConnection() {

		try {
			return connectionProvider.getConnection();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			BankingLogger.LOGGER.error(e.getMessage());
			e.printStackTrace();
			return null;
		}

	}

	// Get the current highest account number, transaction id, and customer id to
	// set the account number generator
	// In case of system shutdown
	public void setStartingKeys() {
		String getCustomerKey = "SELECT customer_id FROM customers ORDER BY customer_id DESC LIMIT 1";
		String getAccountKey = "SELECT account_number FROM accounts ORDER BY account_number DESC LIMIT 1";
		String getTransactionKey = "SELECT transaction_id FROM transactions ORDER BY transaction_id DESC LIMIT 1";

		try (Connection conn = getConnection(); Statement statement = conn.createStatement();) {
			try (ResultSet res = statement.executeQuery(getCustomerKey);) {
				if (res.next())
					NumberGenerator.setStartingCustomerNum(res.getLong("customer_id") + 1);
			}

			try (ResultSet res = statement.executeQuery(getAccountKey)) {
				if (res.next())
					NumberGenerator.setStartingAccountNum(res.getLong("account_number") + 1);
			}
			try (ResultSet res = statement.executeQuery(getTransactionKey)) {
				if (res.next())
					NumberGenerator.setStartingTransactionNum(res.getLong("transaction_id") + 1);
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			BankingLogger.LOGGER.error(e.getMessage());
			e.printStackTrace();
		}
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
			BankingLogger.LOGGER.error(e.getMessage());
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
			BankingLogger.LOGGER.error(e.getMessage());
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
					String accType = (res.getString("account_type"));
					acc.setAccountType(accType);
					acc.setBalance(res.getDouble("balance"));
					acc.setOwnerId(res.getLong("customer_id"));
					acc.setCreatedDate(
							res.getDate("created_date")
									.toLocalDate());
					System.out.println(accType);
					return acc;
				} else {
					throw new InvalidAccountException("Error: Could not find account number " + accountNum);
				}
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			BankingLogger.LOGGER.error(e.getMessage());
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
			BankingLogger.LOGGER.error(e.getMessage());
			e.printStackTrace();
		}

		return null;
	}

	public void withdrawFromAccount(long accountNum, double newBalance, double withdrawAmt) {
		Connection conn = getConnection();
		try {
			conn.setAutoCommit(false);
			if (!updateAccountBalance(accountNum, newBalance, conn)) {
				System.err.println("Error making withdrawl. No funds have been transferred");
				conn.rollback();
				return;
			}
			Transaction trans = new Transaction();
			trans.setAccountNum(accountNum);
			trans.setTransactionAmount(withdrawAmt);
			trans.setTransactionDirection("OUT");
			trans.setTransactionType("WITHDRAWL");
			if (trans.getTransactionType() == null || trans.getTransactionDirection() == null) {
				System.err.println("Error Creating Transaction. No funds have been transferred.");
				conn.rollback();
				return;
			}
			if (!insertTransaction(trans, conn)) {
				System.err.println("Error creating transaction. No funds have been transferred.");
				conn.rollback();
				return;
			}
			conn.commit();
			System.out.println(
					String.format("Withdrawl completed. $%.2f withdrawn. New balance: $%.2f", withdrawAmt, newBalance));
			BankingLogger.LOGGER.info(
					String.format(
							"Account %d withdrew $%.2f. New balance: $%.2f",
							accountNum,
							withdrawAmt,
							newBalance));
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			BankingLogger.LOGGER.error(e.getMessage());
			System.err.println(e.getMessage());
		}
	}

	public void depositIntoAccount(long accountNum, double newBalance, double depositAmt) {
		Connection conn = getConnection();
		try {
			conn.setAutoCommit(false);
			if (!updateAccountBalance(accountNum, newBalance, conn)) {
				System.err.println("Error making deposit. No funds have been transferred");
				conn.rollback();
				return;
			}
			Transaction trans = new Transaction();
			trans.setAccountNum(accountNum);
			trans.setTransactionAmount(depositAmt);
			trans.setTransactionDirection("IN");
			trans.setTransactionType("DEPOSIT");
			if (trans.getTransactionType() == null || trans.getTransactionDirection() == null) {
				System.err.println("Error Creating Transaction. No funds have been transferred.");
				conn.rollback();
				return;
			}
			if (!insertTransaction(trans, conn)) {
				System.err.println("Error creating transaction. No funds have been transferred.");
				conn.rollback();
				return;
			}
			conn.commit();
			System.out.println(
					String.format("Deposit completed. $%.2f deposited. New balance: $%.2f", depositAmt, newBalance));
			BankingLogger.LOGGER.info(
					String.format(
							"Account %d deposited $%.2f. New balance: $%.2f",
							accountNum,
							depositAmt,
							newBalance));
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			BankingLogger.LOGGER.error(e.getMessage());
			System.err.println(e.getMessage());
		}
	}

	public void transferBetweenAccounts(Account sendingAccount, Account receivingAccount, double transferAmount) {
		double senderNewBalance = sendingAccount.getBalance() - transferAmount;
		double receiverNewBalance = receivingAccount.getBalance() + transferAmount;
		try (Connection conn = getConnection()) {
			conn.setAutoCommit(false);
			if (!updateAccountBalance(receivingAccount.getAccountNumber(), receiverNewBalance, conn)) {
				System.err.println("Error making deposit. No funds have been transferred");
				conn.rollback();
				return;
			}
			Transaction receiverTrans = new Transaction();
			System.out.println("Receiver transaction id: " + receiverTrans.getTransactionID());
			String transactionRef = receiverTrans.getTransactionRef()
					.toString();
			receiverTrans.setAccountNum(receivingAccount.getAccountNumber());
			receiverTrans.setTransactionAmount(transferAmount);
			receiverTrans.setTransactionDirection("IN");
			receiverTrans.setTransactionType("TRANSFER");
			if (receiverTrans.getTransactionType() == null || receiverTrans.getTransactionDirection() == null) {
				System.err.println("Error Creating Transaction. No funds have been transferred.");
				conn.rollback();
				return;
			}
			if (!insertTransaction(receiverTrans, conn)) {
				System.err.println("Error creating transaction. No funds have been transferred.");
				conn.rollback();
				return;
			}
			if (!updateAccountBalance(sendingAccount.getAccountNumber(), senderNewBalance, conn)) {
				System.err.println("Error making withdrawal. No funds have been transferred");
				conn.rollback();
				return;
			}
			Transaction senderTrans = new Transaction();
			System.out.println("Sender transaction id: " + senderTrans.getTransactionID());
			senderTrans.setTransactionRef(transactionRef);
			senderTrans.setAccountNum(sendingAccount.getAccountNumber());
			senderTrans.setTransactionAmount(transferAmount);
			senderTrans.setTransactionDirection("OUT");
			senderTrans.setTransactionType("TRANSFER");
			if (senderTrans.getTransactionType() == null || senderTrans.getTransactionDirection() == null) {
				System.err.println("Error Creating Transaction. No funds have been transferred.");
				conn.rollback();
				return;
			}
			if (!insertTransaction(senderTrans, conn)) {
				System.err.println("Error creating transaction. No funds have been transferred.");
				conn.rollback();
				return;
			}
			BankingLogger.LOGGER.info(
					String.format(
							"Account %d sent $%.2f to account %d",
							sendingAccount.getAccountNumber(),
							transferAmount,
							receivingAccount.getAccountNumber()));
			conn.commit();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			BankingLogger.LOGGER.error(e.getMessage());
			System.err.println(e.getMessage());
		}
	}

	// Returns true if the update was successful
	public boolean updateAccountBalance(long accountNum, double newBalance, Connection conn) {
		String sql = "UPDATE accounts SET balance=? WHERE account_number=?";
		try (PreparedStatement statement = conn.prepareStatement(sql)) {
			statement.setDouble(1, newBalance);
			statement.setLong(2, accountNum);

			int rowsAffected = statement.executeUpdate();
			if (rowsAffected != 1) {
				System.err.println("Wrong number of rows updated");
				return false;
			} else {
				System.out.println("Account updated");
				return true;
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			System.err.println(e.getMessage());
			BankingLogger.LOGGER.error(e.getMessage());
			return false;
		}
	}

	public boolean insertTransaction(Transaction transaction, Connection conn) {
		String sql = "INSERT INTO transactions "
				+ "(transaction_id, account_number, transaction_type, transaction_direction, amount, transaction_ref, transaction_time)"
				+ "VALUES (?, ?, ?, ?, ?, ?, ?)";
		try (PreparedStatement statement = conn.prepareStatement(sql)) {
			statement.setLong(1, transaction.getTransactionID());
			statement.setLong(2, transaction.getAccountNum());
			statement.setString(3, transaction.getTransactionType());
			statement.setString(4, transaction.getTransactionDirection());
			statement.setDouble(5, transaction.getTransactionAmount());
			String transactionRefString = transaction.getTransactionRef()
					.toString();
			statement.setString(6, transactionRefString);
			statement.setTimestamp(7, Timestamp.valueOf(transaction.getTransactionTime()));

			int rowsAffected = statement.executeUpdate();
			if (rowsAffected != 1) {
				System.err.println("Incorrect number of rows updated");
				return false;
			} else {
				System.out.println("Transaction Added");
				return true;
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			System.err.println(e.getMessage());
			BankingLogger.LOGGER.error(e.getMessage());
			return false;
		}
	}

	public List<Transaction> getTransactionHistory(long accountNum) {
		String sql = "SELECT * FROM transactions WHERE account_number=?";
		List<Transaction> transactions = new ArrayList<>();

		try (Connection conn = getConnection(); PreparedStatement statement = conn.prepareStatement(sql)) {
			statement.setLong(1, accountNum);

			try (ResultSet res = statement.executeQuery()) {
				while (res.next()) {
					Transaction t = new Transaction();
					t.setTransactionID(res.getLong("transaction_id"));
					t.setAccountNum(res.getLong("account_number"));
					t.setTransactionAmount(res.getDouble("amount"));
					t.setTransactionDirection(res.getString("transaction_direction"));
					t.setTransactionDate(
							res.getTimestamp("transaction_time")
									.toLocalDateTime());
					t.setTransactionType(res.getString("transaction_type"));
					t.setTransactionRef(res.getString("transaction_ref"));
					transactions.add(t);
				}
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			BankingLogger.LOGGER.error(e.getMessage());
			e.printStackTrace();
		}

		return transactions;
	}
}
