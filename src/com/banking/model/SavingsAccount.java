package com.banking.model;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAmountException;

public class SavingsAccount extends Account {
	public SavingsAccount(long ownerId) {
		super(ownerId, "SAVINGS");
	}

	@Override
	public void withdraw(double amount) throws InvalidAmountException, InsufficientBalanceException {
		if (amount <= 0) {
			throw new InvalidAmountException("Error: Withdrawl amount must be more than $0.00");
		} else if (amount > balance) {
			throw new InsufficientBalanceException("Error: Insufficient funds for this transaction");
		} else if (balance <= 100.00) {
			throw new InsufficientBalanceException("Error: Cannot lower balance below $100.00");
		}

		balance -= amount;
	}
}
