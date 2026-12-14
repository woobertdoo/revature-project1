package com.banking.operations;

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
		String email = sc.nextLine();
		System.out.println("---------------------------------------");
		System.out.println("Please enter your phone number:");
		String phone = sc.nextLine();

		Customer cust = new Customer(name, email, phone);

		dbc.insertCustomer(cust);

		System.out.println("Customer created.");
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
			System.out.println("Invalid option");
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
			System.out.println(cust);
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
			System.out.println(acc);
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
			dbc.withdrawFromAccount(accountNum, pendingBalance, amt);
			targetAccount.withdraw(amt);
		} catch (InvalidAmountException e) {
			System.err.println(e.getMessage());
		} catch (InvalidAccountException e) {
			System.err.println(e.getMessage());
		}
	}

	@Override
	public void deposit(long accountNum, double amt) {
		try {
			Account targetAccount = dbc.getAccountFromNum(accountNum);
			double pendingBalance = targetAccount.getBalance() + amt;
			dbc.depositIntoAccount(accountNum, pendingBalance, amt);
			targetAccount.deposit(amt);
		} catch (InvalidAmountException e) {
			System.err.println(e.getMessage());
		} catch (InvalidAccountException e) {
			System.err.println(e.getMessage());
		}
	}

	@Override
	public double[] transfer(long senderAccountNum, long receiverAccountNum, double amt)
			throws InvalidAccountException, InsufficientBalanceException {

		Account senderAccount = dbc.getAccountFromNum(senderAccountNum);

		if (senderAccount == null) {
			throw new InvalidAccountException("Account " + senderAccountNum + " could not be found");
		}

		if (senderAccount.getBalance() < amt) {
			throw new InsufficientBalanceException("Account has insufficient funds");
		}

		double[] endBalances = {
				0,
				0 };
		return endBalances;
	}

	public void exit() {
		sc.close();
	}
}
