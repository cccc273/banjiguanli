package com.example.banjiguanli.service;

import com.example.banjiguanli.entity.ClassInfo;
import com.example.banjiguanli.entity.Term;

import java.util.List;

public interface MetaService {

    List<Term> listTerms();

    Term currentTerm();

    List<ClassInfo> listClasses();
}
