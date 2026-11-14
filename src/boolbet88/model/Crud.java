package boolbet88.model;

import boolbet88.util.DataException;
import javax.swing.table.DefaultTableModel;

/**
 * Interface kontrak operasi database CRUD (Create, Read, Update, Delete).
 * Didesain tanpa generic type sesuai prinsip fundamental Java OOP.
 */
public interface Crud {
    void tambah() throws DataException;
    void ubah() throws DataException;
    void hapus() throws DataException;
    void tampil(DefaultTableModel model) throws DataException;
}
