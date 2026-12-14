package com.mycompany.electrostore;

import java.io.Serializable;

public class Member implements Serializable {
    private static final long serialVersionUID = 1L;
    private String idMember;
    private String nama;

    public Member(String idMember, String nama) throws Exception {
        if (idMember.isEmpty() || nama.isEmpty()) {
            throw new Exception("ID dan Nama Member tidak boleh kosong!");
        }
        this.idMember = idMember;
        this.nama = nama;
    }

    public String getIdMember() {
        return this.idMember;
    }

    public String getNama() {
        return this.nama;
    }

    public void tampilkanInfo() {
        System.out.println("- ID: " + this.idMember + " | Nama: " + this.nama);
    }
}