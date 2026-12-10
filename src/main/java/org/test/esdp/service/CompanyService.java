package org.test.esdp.service;

import org.test.esdp.model.Company;

import java.util.List;

public interface CompanyService {

    List<Company> findAll();

    Company findOrCreate(String name);
}
