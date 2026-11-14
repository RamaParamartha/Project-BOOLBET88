package boolbet88.util;

/**
 * Custom Exception untuk menangani error validasi input,
 * pelanggaran aturan bisnis saldo, relasi data, dan error SQL pada BOOLBET88.
 */
public class DataException extends Exception {

    public DataException(String message) {
        super(message);
    }

    public DataException(String message, Throwable cause) {
        super(message, cause);
    }
}
