package com.banking;

import java.util.ArrayList;
import java.util.List;

import com.banking.database.DBConnection;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Customer;
import com.banking.operations.BankingOperations;
import com.banking.utility.InputUtility;

public class Main {
	public static List<Customer> customers = new ArrayList<Customer>();

	public static void main(String[] args) {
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
			case 1:
				bo.createCustomer();
				break;
			case 2:
				bo.createAccount();
				break;
			case 3:
				System.out.println("Enter customer id: ");
				bo.viewCustomerDetails(InputUtility.getAccountOrCustomerNumber());
				InputUtility.waitForLine();
				break;
			case 4:
				System.out.println("Enter account number: ");
				bo.viewAccountDetails(InputUtility.getAccountOrCustomerNumber());
				InputUtility.waitForLine();
				break;
			case 5:
				try {
					long accountNum = 1L;
					double amt = 1.0;
					bo.deposit(accountNum, amt);
				} catch (InvalidAccountException e) {
					e.printStackTrace();
				}
				break;
			case 6:
				try {
					long accountNum = 1L;
					double amt = 1.0;
					bo.withdraw(accountNum, amt);
				} catch (InvalidAccountException e) {
					e.printStackTrace();
				}
				break;
			case 7:
				try {
					long accountNum = 1L;
					bo.getBalance(accountNum);
				} catch (InvalidAccountException e) {
					e.printStackTrace();
				}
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
