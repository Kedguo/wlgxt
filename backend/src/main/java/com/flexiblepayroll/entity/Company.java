package com.flexiblepayroll.entity;

import lombok.Data;

@Data
public class Company {
    private Long id;
    private String name;
    private String code;
    private String taxId;
    private String address;
}