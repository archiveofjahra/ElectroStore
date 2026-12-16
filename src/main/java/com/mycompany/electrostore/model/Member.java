package com.mycompany.electrostore.model;

import java.io.Serializable;

public class Member implements Serializable {
    private static final long serialVersionUID = 1L;
    private String idMember;
    private String nama;
    private String noHp;

    public Member(String idMember, String nama) {
        this(idMember, nama, "-");
    }

    public Member(String idMember, String nama, String noHp) {
        this.idMember = idMember;
        this.nama = nama;
        this.noHp = noHp;
    }

    public String getIdMember() {
        return idMember;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNoHp() {
        return (noHp != null) ? noHp : "-";
    }

    @Override
    public String toString() {
        return idMember + " - " + nama + " (" + getNoHp() + ")";
    }
}
