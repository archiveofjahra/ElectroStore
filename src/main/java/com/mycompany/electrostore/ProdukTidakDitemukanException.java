package com.mycompany.electrostore;

public class ProdukTidakDitemukanException extends Exception {
    public ProdukTidakDitemukanException(String message) {
        super(message);
    }
}