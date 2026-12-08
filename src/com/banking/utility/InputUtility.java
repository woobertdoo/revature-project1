package com.banking.utility;

import java.io.IOException;
import java.util.Scanner;

public class InputUtility {
	private static Scanner sc = new Scanner(System.in);

	public static int getMenuChoice() {
		return sc.nextInt();
	}

	public static long getAccountOrCustomerNumber() {
		return sc.nextLong();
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
