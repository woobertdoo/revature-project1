package com.banking;

import com.banking.exception.InvalidAccountException;

public interface BankOperations {
	public void createCustomer();

	public void createAccount();

	public void viewCustomerDetails(long customerId) throws InvalidAccountException;

	public void viewAccountDetails(long accountNum) throws InvalidAccountException;

	public double withdraw(long accountNum, double amt) throws InvalidAccountException;

	public double deposit(long accountNum, double amt) throws InvalidAccountException;

	public double getBalance(long accountNum) throws InvalidAccountException;

	public double[] transfer(long senderAccountNum, long receiverAccountNum, double amt) throws InvalidAccountException;
}
