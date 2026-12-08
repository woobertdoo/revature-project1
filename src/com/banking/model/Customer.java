package com.banking.model;

import java.util.Objects;

import com.banking.utility.AccountNumberGenerator;

public class Customer {
	private String name;
	private String email;
	private String phoneNumber;
	private long id;

	public Customer(long customer_id) {
		this.id = customer_id;
	}

	public Customer(String name, String email, String phoneNumber) {
		this.name = name;
		this.email = email;
		this.phoneNumber = phoneNumber;
		this.id = AccountNumberGenerator.generateCustomerId();
		System.out.println("Customer made with id " + this.id);
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public long getId() {
		return id;
	}

	@Override
	public int hashCode() {
		return Objects.hash(email, Long.valueOf(id), name, phoneNumber);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Customer other = (Customer) obj;
		return Objects.equals(email, other.email) && id == other.id && Objects.equals(name, other.name)
				&& Objects.equals(phoneNumber, other.phoneNumber);
	}

	@Override
	public String toString() {
		return String.format("Customer ID: %d | Name: %s | Email: %s | Phone: %s", id, name, email, phoneNumber);
	}

}
