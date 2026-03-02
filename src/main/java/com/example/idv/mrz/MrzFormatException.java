package com.example.idv.mrz;

/**
 * Thrown when MRZ input is not a well-formed TD3 passport MRZ.
 */
public class MrzFormatException extends RuntimeException {

    public MrzFormatException(String message) {
        super(message);
    }
}
