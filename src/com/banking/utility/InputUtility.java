package com.banking.utility;

import java.io.IOException;
import java.util.InputMismatchException;
import java.util.Scanner;
import java.util.regex.Pattern;

public class InputUtility {
	private static Pattern emailPattern = Pattern
			.compile("^[a-zA-Z0-9].[a-zA-Z0-9\\._%\\+\\-]{0,63}@[a-zA-Z0-9\\.\\-]+\\.[a-zA-Z]{2,30}$");
	private static Pattern phonePattern = Pattern.compile("/^[0-9]{10}$/gm");
	private static Scanner sc = new Scanner(System.in);

	public static int getMenuChoice() {
		try {
			return sc.nextInt();
		} catch (InputMismatchException e) {
			System.err.println("Please enter a number.");
			return -1;
		}
	}

	public static String getEmail() {
		String email = sc.next();
		email = email.trim();
		System.out.println(email);
		if (emailPattern.matcher(email)
				.find()) {
			return email;
		} else {
			return null;
		}
	}

	public static String getPhone() {
		String phone = sc.next();
		phone = phone.trim();
		if (phonePattern.matcher(phone)
				.find()) {
			return phone;
		} else {
			return null;
		}
	}

	public static long getAccountOrCustomerNumber() {
		return sc.nextLong();
	}

	public static double getAmount() {
		return sc.nextDouble();
	}

	// Used to wait for user input before continuing to print
	public static void waitForLine() {
		try {
			System.in.read();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public static void closeInput() {
		sc.close();
	}
}
