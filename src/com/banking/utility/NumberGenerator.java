package com.banking.utility;

public class NumberGenerator {
	private static long customerNum = 1_000_000L;
	private static long accountNum = 1_000_000L;
	private static long transactionNum = 1_000_000L;

	public static long generateCustomerId() {
		return customerNum++;
	}

	public static long generateAccountNumber() {
		return accountNum++;
	}

	// For setting the number to start from should a system shutdown happen
	public static void setStartingCustomerNum(long num) {
		customerNum = num;
	}

	// For setting the number to start from should a system shutdown happen
	public static void setStartingAccountNum(long num) {
		accountNum = num;
	}

	public static void setStartingTransactionNum(long num) {
		transactionNum = num;
	}

	public static long generateTransactionNum() {
		return transactionNum++;
	}
}
