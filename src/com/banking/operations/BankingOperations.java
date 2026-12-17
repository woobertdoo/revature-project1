package com.banking.operations;

import java.util.List;
import java.util.Scanner;

import com.banking.BankOperations;
import com.banking.database.DBConnection;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.InvalidAmountException;
import com.banking.model.Account;
import com.banking.model.CheckingAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.utility.BankingLogger;
import com.banking.utility.InputUtility;

public class BankingOperations implements BankOperations {

	private Scanner sc = new Scanner(System.in);
	private DBConnection dbc = new DBConnection();

	@Override
	public void createCustomer() {
		System.out.println("Welcome to the customer creation wizard");
		System.out.println("---------------------------------------");
		System.out.println("Please enter your name:");
		String name = sc.nextLine();
		System.out.println("---------------------------------------");
		System.out.println("Please enter your email:");
		String email = InputUtility.getEmail();
		while (email == null) {
			System.err.println("Invalid Email");
			System.out.println("Please enter your email:");
			email = InputUtility.getEmail();
		}
		System.out.println("---------------------------------------");
		System.out.println("Please enter your phone number:");
		String phone = InputUtility.getPhone();
		while (phone == null) {
			System.err.println("Invalid Phone Number");
			System.out.println("Please enter your phone number:");
			phone = InputUtility.getPhone();
		}

		Customer cust = new Customer(name, email, phone);

		dbc.insertCustomer(cust);

		System.out.println("\u001B[94mCustomer created.\u001B[0m");
		BankingLogger.LOGGER.info("Customer " + cust.getId() + " Created");
	}

	@Override
	public void createAccount() {
		System.out.println("Welcome to the account creation wizard");
		System.out.println("--------------------------------------");
		System.out.println("Please enter the customer ID of the account owner:");
		long ownerId = sc.nextLong();
		// Check if account owner exists before continuing
		// If it doesn't, return to main menu
		try {
			dbc.getCustomerFromId(ownerId);
		} catch (InvalidAccountException e) {
			System.err.println(e.getMessage());
			InputUtility.waitForLine();
		}
		sc.nextLine();
		System.out.println("--------------------------------------");
		System.out.println("Is the account checking (1) or savings (2):");
		int accountType = sc.nextInt();
		sc.nextLine();
		while (accountType != 1 && accountType != 2) {
			System.err.println("Invalid option");
			System.out.println("--------------------------------------");
			System.out.println("Is the account checking (1) or savings (2):");
			accountType = sc.nextInt();
			sc.nextLine();
		}

		Account acct = null;
		if (accountType == 1) {
			acct = new CheckingAccount(ownerId);
		} else if (accountType == 2) {
			acct = new SavingsAccount(ownerId);
		}

		dbc.insertAccount(acct);
		BankingLogger.LOGGER
				.info("Account " + acct.getAccountNumber() + " of type " + acct.getAccountType() + " created");
	}

	@Override
	public void viewCustomerDetails(long customerId) {
		// TODO Auto-generated method stub
		try {
			Customer cust = dbc.getCustomerFromId(customerId);
			if (cust == null) {
				System.err.println("Error: Customer not found");
				return;
			}
			System.out.println("\u001B[94m" + cust + "\u001B[0m");
		} catch (InvalidAccountException e) {
			System.err.println(e.getMessage());
		}
	}

	@Override
	public void viewAccountDetails(long accountNum) {
		// TODO Auto-generated method stub
		try {
			Account acc = dbc.getAccountFromNum(accountNum);
			if (acc == null) {
				System.err.println("Error: Account not found");
				return;
			}
			System.out.println("\u001B[94m" + acc + "\u001B[0m");
		} catch (InvalidAccountException e) {
			System.err.println(e.getMessage());
			return;
		}
	}

	@Override
	public void withdraw(long accountNum, double amt) {
		try {
			Account targetAccount = dbc.getAccountFromNum(accountNum);
			double pendingBalance = targetAccount.getBalance() - amt;
			targetAccount.withdraw(amt);
			dbc.withdrawFromAccount(accountNum, pendingBalance, amt);
			System.out.println("\u001B[94mNew Balance: " + pendingBalance + "\u001B[0m");
		} catch (InvalidAmountException e) {
			System.err.println(e.getMessage());
		} catch (InvalidAccountException e) {
			System.err.println(e.getMessage());
		} catch (InsufficientBalanceException e) {
			System.err.println(e.getMessage());
			BankingLogger.LOGGER.warn(
					String.format(
							"Account %d attempted to withdraw $%.2f, but did not have sufficient funds",
							accountNum,
							amt));
		}
	}

	@Override
	public void deposit(long accountNum, double amt) {
		try {
			Account targetAccount = dbc.getAccountFromNum(accountNum);
			double pendingBalance = targetAccount.getBalance() + amt;
			dbc.depositIntoAccount(accountNum, pendingBalance, amt);
			targetAccount.deposit(amt);
			System.out.println("\u001B[94mNew Balance: " + pendingBalance + "\u001B[0m");
		} catch (InvalidAmountException e) {
			System.err.println(e.getMessage());
		} catch (InvalidAccountException e) {
			System.err.println(e.getMessage());
		}
	}

	@Override
	public void transfer(long senderAccountNum, long receiverAccountNum, double amt)
			throws InsufficientBalanceException {

		try {
			Account senderAccount = dbc.getAccountFromNum(senderAccountNum);
			if (senderAccount.getBalance() < amt)
				throw new InsufficientBalanceException("Not enough funds to transfer");
			Account receiverAccount = dbc.getAccountFromNum(receiverAccountNum);
			dbc.transferBetweenAccounts(senderAccount, receiverAccount, amt);
		} catch (InvalidAccountException e) {
			// TODO Auto-generated catch block
			System.err.println(e.getMessage());
		}

	}

	@Override
	public void getTransactionHistory(long accountNum) {
		List<Transaction> transactions = dbc.getTransactionHistory(accountNum);
		if (transactions.size() == 0) {
			System.out.println("No transaction history for account " + accountNum);
			return;
		}
		System.out.println(
				"\u001B[94m| Transaction ID | Transaction Account | Transaction Amount |  Transaction Time  | Transaction Type | Transaction Direction | Transaction Reference\t\t   |\u001B[0m");
		for (Transaction t : transactions) {
			System.out.println(t);
		}
	}

	public void exit() {
		sc.close();
	}
}
