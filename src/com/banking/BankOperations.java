package com.banking;

import com.banking.exception.InvalidAccountException;

public interface BankOperations {
	public void createCustomer();

	public void createAccount();

	public void viewCustomerDetails(long customerId);

	public void viewAccountDetails(long accountNum);

	public void withdraw(long accountNum, double amt);

	public void deposit(long accountNum, double amt);

	public void transfer(long senderAccountNum, long receiverAccountNum, double amt) throws InvalidAccountException;

	public void getTransactionHistory(long accountNum);
}
