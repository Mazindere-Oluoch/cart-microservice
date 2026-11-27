package maz.cart_microservice.exception;

public class InvalidRequestException extends RuntimeException {
    public InvalidRequestException(String message) {

        super(message);
    }
}
