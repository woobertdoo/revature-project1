package com.banking.model;

import java.time.LocalDate;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAmountException;
import com.banking.utility.NumberGenerator;

public class Account {
	protected String accountType;
	protected double balance;
	protected long accountNumber;
	protected long ownerId;
	protected LocalDate createdDate;

	public Account() {
	}

	public Account(long ownerId, String accountType) {
		this.setAccountType(accountType);
		this.ownerId = ownerId;
		this.balance = 0.0D;
		this.accountNumber = NumberGenerator.generateAccountNumber();
		this.createdDate = LocalDate.now();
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
		if (!type.equals("CHECKING") && !type.equals("SAVINGS")) {
			System.err.println("Error: Invalid account type");
			return;
		}
		this.accountType = type;
	}

	public LocalDate getCreatedDate() {
		return this.createdDate;
	}

	public void setCreatedDate(LocalDate date) {
		this.createdDate = date;
	}

	public void deposit(double amount) throws InvalidAmountException {
		if (amount <= 0) {
			throw new InvalidAmountException("Error: Deposit amount must be more than $0.00");
		} else if (!Double.isFinite(amount)) {
			throw new InvalidAmountException("Error: Deposit amount must be a finite number");
		}

		balance += amount;
	}

	public void withdraw(double amount) throws InvalidAmountException, InsufficientBalanceException {
		if (amount <= 0) {
			throw new InvalidAmountException("Error: Withdrawl amount must be more than $0.00");
		} else if (!Double.isFinite(amount)) {
			throw new InvalidAmountException("Error: Withdrawl amount must be a finite number");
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
