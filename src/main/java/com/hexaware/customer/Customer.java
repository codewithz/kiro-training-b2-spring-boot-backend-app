package com.hexaware.customer;

/**
 * Represents a customer in the e-commerce platform.
 *
 * <p>Holds basic contact information for a customer, including their unique id,
 * name, email address, and phone number. This is a plain domain object and is not
 * directly persisted — see the repository layer for persistence concerns.
 */
public class Customer {
    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;

    /**
     * Constructs a new {@code Customer} with all required fields.
     *
     * @param firstName the customer's first name; must not be blank
     * @param lastName  the customer's last name; must not be blank
     * @param email     the customer's email address; must be a valid email format
     * @param phone     the customer's phone number
     */
    public Customer(String firstName, String lastName, String email, String phone) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
    }

    /**
     * Returns the customer's unique id.
     *
     * @return the id
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the customer's unique id.
     *
     * @param id the id to assign
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Returns the customer's first name.
     *
     * @return the first name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Sets the customer's first name.
     *
     * @param firstName the new first name; must not be blank
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Returns the customer's last name.
     *
     * @return the last name
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Sets the customer's last name.
     *
     * @param lastName the new last name; must not be blank
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Returns the customer's email address.
     *
     * @return the email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the customer's email address.
     *
     * @param email the new email address; must be a valid email format
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Returns the customer's phone number.
     *
     * @return the phone number
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Sets the customer's phone number.
     *
     * @param phone the new phone number
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    @Override
    public String toString() {
        return "Customer{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                '}';
    }
}
