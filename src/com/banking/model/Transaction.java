package com.banking.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import com.banking.utility.NumberGenerator;

public class Transaction {

	private String transactionType;
	private String transactionDirection;
	private long transactionID;
	private UUID transactionRef;
	private long accountNum;
	private double transactionAmount;
	private LocalDateTime transactionTime;

	public Transaction() {
		transactionTime = LocalDateTime.now();
		transactionID = NumberGenerator.generateTransactionNum();
		transactionRef = UUID.randomUUID();
	}

	public String getTransactionType() {
		return transactionType;
	}

	public void setTransactionType(String transactionType) {
		if (!transactionType.equals("DEPOSIT") && !transactionType.equals("WITHDRAWL")
				&& !transactionType.equals("TRANSFER"))
			System.err.println("Error: Invalid transfer type");
		this.transactionType = transactionType;
	}

	public String getTransactionDirection() {
		return transactionDirection;
	}

	public void setTransactionDirection(String transactionDirection) {
		this.transactionDirection = transactionDirection;
	}

	public long getTransactionID() {
		return transactionID;
	}

	public void setTransactionID(long transactionID) {
		this.transactionID = transactionID;
	}

	public UUID getTransactionRef() {
		return transactionRef;
	}

	public void setTransactionRef(String transactionRefStr) {
		this.transactionRef = UUID.fromString(transactionRefStr);
	}

	public long getAccountNum() {
		return accountNum;
	}

	public void setAccountNum(long accountNum) {
		this.accountNum = accountNum;
	}

	public double getTransactionAmount() {
		return transactionAmount;
	}

	public void setTransactionAmount(double transactionAmount) {
		this.transactionAmount = transactionAmount;
	}

	public LocalDateTime getTransactionTime() {
		return transactionTime;
	}

	public void setTransactionDate(LocalDateTime transactionTime) {
		this.transactionTime = transactionTime;
	}

	@Override
	public String toString() {
		String timestampFormat = "yyyy-MM-dd hh:mma";
		String formattedDate = this.transactionTime.format(DateTimeFormatter.ofPattern(timestampFormat));
		return String.format(
				"\u001B[94m| %-14d | %-19d | %-18.2f | %-18s | %-16s | %-21s | %-36s |\u001B[0m",
				this.transactionID,
				this.accountNum,
				this.transactionAmount,
				formattedDate,
				this.transactionType,
				this.transactionDirection,
				this.transactionRef.toString());
	}

}
