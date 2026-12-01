package com.example.notificationserviceproject.model;

/**
 * The outcome of an attempt to send an email.
 */
public enum EmailStatus {

    /** The email provider accepted the email. Delivery itself is not confirmed. */
    ACCEPTED,

    /** The email could not be built or the provider did not accept it. */
    FAILED
}
