package com.banking.model;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAmountException;
import com.banking.utility.AccountNumberGenerator;

public class Account {
	protected String accountType;
	protected double balance;
	protected long accountNumber;
	protected long ownerId;

	public Account() {
	}

	public Account(long ownerId, String accountType) {
		this.setAccountType(accountType);
		this.ownerId = ownerId;
		this.balance = 0.0D;
		this.accountNumber = AccountNumberGenerator.generateAccountNumber();
	}

	public double getBalance() {
		return balance;
	}

	public void setBalance(double balance) {
		this.balance = balance;
	}

	public long getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(long accNum) {
		this.accountNumber = accNum;
	}

	public long getOwnerId() {
		return ownerId;
	}

	public void setOwnerId(long id) {
		this.ownerId = id;
	}

	public String getAccountType() {
		return accountType;
	}

	public void setAccountType(String type) {
		if (type != "Checking" && type != "Savings") {
			System.err.println("Error: Invalid account type");
			return;
		}
		this.accountType = type;
	}

	public void deposit(double amount) throws InvalidAmountException {
		if (amount <= 0) {
			throw new InvalidAmountException("Error: Deposit amount must be more than $0.00");
		}

		balance += amount;
	}

	public void withdraw(double amount) throws InvalidAmountException, InsufficientBalanceException {
		if (amount <= 0) {
			throw new InvalidAmountException("Error: Withdrawl amount must be more than $0.00");
		} else if (amount > balance) {
			throw new InsufficientBalanceException("Error: Insufficient funds for this transaction");
		}

		balance -= amount;
	}

	@Override
	public String toString() {
		return "Account [accountType=" + accountType + ", balance=" + balance + ", accountNumber=" + accountNumber
				+ ", ownerId=" + ownerId + "]";
	}
}
