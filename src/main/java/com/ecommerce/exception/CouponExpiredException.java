package com.ecommerce.exception;

public class CouponExpiredException extends RuntimeException {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public CouponExpiredException(String message) {
        super(message);
    }
}