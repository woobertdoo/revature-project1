package com.banking;

import java.util.ArrayList;
import java.util.List;

import com.banking.database.DBConnection;
import com.banking.model.Customer;
import com.banking.operations.BankingOperations;
import com.banking.utility.InputUtility;

/**
 * @startuml class Account { {field} balance {method} withdraw } Main ->Account:
 *           Hello
 * @enduml
 **/

public class Main {
	public static List<Customer> customers = new ArrayList<Customer>();

	public static void main(String[] args) {
		System.out.println(System.getenv("SHELL"));
		DBConnection dbc = new DBConnection();
		if (dbc.getConnection() != null) {
			System.out.println("Connection successful");
		}
		BankingOperations bo = new BankingOperations();
		boolean exit = false;
		while (!exit) {
			printMenu();
			int choice = getMenuChoice(9);

			switch (choice) {
			case 1: // CREATE CUSTOMER
				bo.createCustomer();
				InputUtility.waitForLine();
				break;
			case 2: // CREATE ACCOUNT
				bo.createAccount();
				InputUtility.waitForLine();
				break;
			case 3: // VIEW CUSTOMER
				System.out.println("Enter customer id: ");
				bo.viewCustomerDetails(InputUtility.getAccountOrCustomerNumber());
				InputUtility.waitForLine();
				break;
			case 4: // VIEW ACCOUNT
				System.out.println("Enter account number: ");
				bo.viewAccountDetails(InputUtility.getAccountOrCustomerNumber());
				InputUtility.waitForLine();
				break;
			case 5: // DEPOSIT
				System.out.println("Enter account number: ");
				long account = InputUtility.getAccountOrCustomerNumber();
				System.out.println("Enter amount to deposit: ");
				double amount = InputUtility.getAmount();
				System.out.println("Account: " + account + " | Amount: $" + String.format("%.2f", amount));
				bo.deposit(account, amount);
				InputUtility.waitForLine();
				break;
			case 6: // WITHDRAWL
				System.out.println("Enter account number: ");
				account = InputUtility.getAccountOrCustomerNumber();
				System.out.println("Enter amount to withdraw: ");
				amount = InputUtility.getAmount();
				System.out.println("Account: " + account + " | Amount: $" + String.format("%.2f", amount));
				bo.withdraw(account, amount);
				InputUtility.waitForLine();
				break;
			case 7: // TRANSFER
				System.out.println("Enter sending account number: ");
				long sendingAccount = InputUtility.getAccountOrCustomerNumber();
				System.out.println("Enter receiving account number: ");
				long receivingAccount = InputUtility.getAccountOrCustomerNumber();
				if (sendingAccount == receivingAccount) {
					System.err.println(
							"You are trying to send money to the same account. Please double check your account numbers");
					InputUtility.waitForLine();
					break;
				}
				System.out.println("Enter amount to transfer: $");
				double transferAmount = InputUtility.getAmount();
				bo.transfer(sendingAccount, receivingAccount, transferAmount);
				break;
			case 8: // TRANSACTION HISTORY
				System.out.println("Enter account number: ");
				account = InputUtility.getAccountOrCustomerNumber();
				bo.getTransactionHistory(account);
				break;
			case 9:
				System.out.println("Thank you for using our services.");
				exit = true;
				bo.exit();
				break;
			default:
				System.out.println("Still being implemented");
				InputUtility.waitForLine();
				break;
			}
		}

		System.out.println("Customers added:");
		for (Customer cust : customers) {
			System.out.println(cust);
		}

		InputUtility.closeInput();
		bo.exit();
	}

	static void printMenu() {
		System.out.println("====================================");
		System.out.println("      BANKING MANAGEMENT SYSTEM     ");
		System.out.println("====================================");
		System.out.println();
		System.out.println("1. Create Customer");
		System.out.println("2. Create Bank Account");
		System.out.println("3. View Customer Details");
		System.out.println("4. View Account Details");
		System.out.println("5. Deposit Money");
		System.out.println("6. Withdraw Money");
		System.out.println("7. Transfer Money");
		System.out.println("8. View Transaction History");
		System.out.println("9. Exit");
		System.out.println();
		System.out.println("Enter your choice:");
	}

	static int getMenuChoice(int maxChoice) {
		int choice = InputUtility.getMenuChoice();

		if (choice > 0 && choice <= maxChoice)
			return choice;

		while (true) {
			System.out.println("Invalid choice.");
			InputUtility.waitForLine();
			printMenu();
			choice = InputUtility.getMenuChoice();
			if (choice > 0 && choice <= maxChoice)
				return choice;
		}
	}

}
