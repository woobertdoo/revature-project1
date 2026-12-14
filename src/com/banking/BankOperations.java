package com.banking;

import com.banking.exception.InvalidAccountException;

public interface BankOperations {
	public void createCustomer();

	public void createAccount();

	public void viewCustomerDetails(long customerId) throws InvalidAccountException;

	public void viewAccountDetails(long accountNum) throws InvalidAccountException;

	public void withdraw(long accountNum, double amt) throws InvalidAccountException;

	public void deposit(long accountNum, double amt) throws InvalidAccountException;

	public void transfer(long senderAccountNum, long receiverAccountNum, double amt) throws InvalidAccountException;

	public void getTransactionHistory(long accountNum);
}
