package com.banking.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAmountException;

class AccountTest {

	@Test
	void noArgumentConstructorUsesDefaultValues() {
		Account account = new Account();

		assertNull(account.getAccountType());
		assertEquals(0.0, account.getBalance(), 0.0);
		assertEquals(0L, account.getAccountNumber());
		assertEquals(0L, account.getOwnerId());
		assertNull(account.getCreatedDate());
	}

	@Test
	void parameterizedConstructorInitializesAccount() {
		Account account = new Account(123L, "CHECKING");

		assertEquals(123L, account.getOwnerId());
		assertEquals("CHECKING", account.getAccountType());
		assertEquals(0.0, account.getBalance(), 0.0);
		assertNotEquals(0L, account.getAccountNumber());
		assertEquals(LocalDate.now(), account.getCreatedDate());
	}

	@Test
	void settersUpdateAccountFields() {
		Account account = new Account();
		LocalDate createdDate = LocalDate.of(2026, 12, 16);

		account.setBalance(250.75);
		account.setAccountNumber(100123L);
		account.setOwnerId(100001L);
		account.setCreatedDate(createdDate);

		assertEquals(250.75, account.getBalance(), 0.0);
		assertEquals(100123L, account.getAccountNumber());
		assertEquals(100001L, account.getOwnerId());
		assertEquals(createdDate, account.getCreatedDate());
	}

	@Test
	void setAccountTypeAcceptsBothSupportedTypes() {
		Account account = new Account();

		account.setAccountType("CHECKING");
		assertEquals("CHECKING", account.getAccountType());

		account.setAccountType("SAVINGS");
		assertEquals("SAVINGS", account.getAccountType());
	}

	@Test
	void setAccountTypeRejectsUnsupportedTypeWithoutChangingExistingType() {
		Account account = new Account();
		account.setAccountType("CHECKING");

		account.setAccountType("INVESTMENT");

		assertEquals("CHECKING", account.getAccountType());
	}

	@Test
	void setAccountTypeRejectsUnsupportedTypeWhenNoTypeWasPreviouslySet() {
		Account account = new Account();

		account.setAccountType("");

		assertNull(account.getAccountType());
	}

	@Test
	void setAccountTypeWithNullThrowsNullPointerException() {
		Account account = new Account();

		assertThrows(NullPointerException.class, () -> account.setAccountType(null));
	}

	@Test
	void depositAddsPositiveAmountToBalance() {
		Account account = new Account();
		account.setBalance(10.25);

		account.deposit(50.50);

		assertEquals(60.75, account.getBalance(), 0.000001);
	}

	@Test
	void depositRejectsZeroAndNegativeAmountsWithoutChangingBalance() {
		Account account = new Account();
		account.setBalance(100.0);

		InvalidAmountException zeroException = assertThrows(InvalidAmountException.class, () -> account.deposit(0.0));
		InvalidAmountException negativeException = assertThrows(
				InvalidAmountException.class,
				() -> account.deposit(-1.0));
		InvalidAmountException negativeInfinityException = assertThrows(
				InvalidAmountException.class,
				() -> account.deposit(Double.NEGATIVE_INFINITY));

		assertEquals("Error: Deposit amount must be more than $0.00", zeroException.getMessage());
		assertEquals("Error: Deposit amount must be more than $0.00", negativeException.getMessage());
		assertEquals("Error: Deposit amount must be more than $0.00", negativeInfinityException.getMessage());
		assertEquals(100.0, account.getBalance(), 0.0);
	}

	@Test
	void depositRjectsNaNAndPositiveInfinity() {
		Account nanAccount = new Account();
		InvalidAmountException nanException = assertThrows(
				InvalidAmountException.class,
				() -> nanAccount.deposit(Double.NaN));
		assertEquals("Error: Deposit amount must be a finite number", nanException.getMessage());

		Account infiniteAccount = new Account();
		InvalidAmountException infintyException = assertThrows(
				InvalidAmountException.class,
				() -> infiniteAccount.deposit(Double.POSITIVE_INFINITY));
		assertEquals("Error: Deposit amount must be a finite number", infintyException.getMessage());
	}

	@Test
	void withdrawSubtractsAmountFromBalance() {
		Account account = new Account();
		account.setBalance(100.0);

		account.withdraw(25.50);

		assertEquals(74.50, account.getBalance(), 0.000001);
	}

	@Test
	void withdrawAllowsExactBalanceAndLeavesZero() {
		Account account = new Account();
		account.setBalance(50.0);

		account.withdraw(50.0);

		assertEquals(0.0, account.getBalance(), 0.0);
	}

	@Test
	void withdrawRejectsZeroAndNegativeAmountsWithoutChangingBalance() {
		Account account = new Account();
		account.setBalance(100.0);

		InvalidAmountException zeroException = assertThrows(InvalidAmountException.class, () -> account.withdraw(0.0));
		InvalidAmountException negativeException = assertThrows(
				InvalidAmountException.class,
				() -> account.withdraw(-1.0));
		InvalidAmountException negativeInfinityException = assertThrows(
				InvalidAmountException.class,
				() -> account.withdraw(Double.NEGATIVE_INFINITY));

		assertEquals("Error: Withdrawl amount must be more than $0.00", zeroException.getMessage());
		assertEquals("Error: Withdrawl amount must be more than $0.00", negativeException.getMessage());
		assertEquals("Error: Withdrawl amount must be more than $0.00", negativeInfinityException.getMessage());
		assertEquals(100.0, account.getBalance(), 0.0);
	}

	@Test
	void withdrawRejectsAmountGreaterThanBalanceWithoutChangingBalance() {
		Account account = new Account();
		account.setBalance(100.0);

		InsufficientBalanceException exception = assertThrows(
				InsufficientBalanceException.class,
				() -> account.withdraw(100.01));

		assertEquals("Error: Insufficient funds for this transaction", exception.getMessage());
		assertEquals(100.0, account.getBalance(), 0.0);

	}

	@Test
	void withdrawRejectsNaNAndPositiveInfinity() {
		Account nanAccount = new Account();
		InvalidAmountException nanException = assertThrows(
				InvalidAmountException.class,
				() -> nanAccount.withdraw(Double.NaN));
		assertEquals("Error: Withdrawl amount must be a finite number", nanException.getMessage());

		Account infiniteAccount = new Account();
		InvalidAmountException infintyException = assertThrows(
				InvalidAmountException.class,
				() -> infiniteAccount.withdraw(Double.POSITIVE_INFINITY));
		assertEquals("Error: Withdrawl amount must be a finite number", infintyException.getMessage());
	}

	@Test
	void toStringIncludesAccountFields() {
		Account account = new Account();
		account.setAccountType("SAVINGS");
		account.setBalance(250.75);
		account.setAccountNumber(100123L);
		account.setOwnerId(100001L);

		assertEquals(
				"Account [accountType=SAVINGS, balance=250.75, accountNumber=100123, ownerId=100001]",
				account.toString());
	}
}
