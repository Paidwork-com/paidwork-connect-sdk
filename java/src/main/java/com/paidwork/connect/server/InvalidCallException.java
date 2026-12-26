package com.paidwork.connect.server;

/** The call did not come from Paidwork, is too old, or cannot be read. Answer 403 and do nothing. */
public final class InvalidCallException extends Exception {
    private static final long serialVersionUID = 1L;

    InvalidCallException(String message) {
        super(message);
    }
}
