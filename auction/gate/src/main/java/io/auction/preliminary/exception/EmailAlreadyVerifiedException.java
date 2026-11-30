package io.auction.preliminary.exception;

public class EmailAlreadyVerifiedException extends RuntimeException {
    //
    public EmailAlreadyVerifiedException(String email) {
        //
        super(String.format("%s is already verified.", email));
    }
}
