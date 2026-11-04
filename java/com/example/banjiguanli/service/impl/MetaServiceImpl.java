package com.example.banjiguanli.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.banjiguanli.entity.ClassInfo;
import com.example.banjiguanli.entity.Term;
import com.example.banjiguanli.mapper.ClassInfoMapper;
import com.example.banjiguanli.mapper.TermMapper;
import com.example.banjiguanli.service.MetaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MetaServiceImpl implements MetaService {

    private final TermMapper termMapper;
    private final ClassInfoMapper classInfoMapper;

    @Override
    public List<Term> listTerms() {
        return termMapper.selectList(Wrappers.<Term>lambdaQuery().orderByDesc(Term::getTermCode));
    }

    @Override
    public Term currentTerm() {
        Term term = termMapper.selectOne(Wrappers.<Term>lambdaQuery()
                .eq(Term::getIsCurrent, 1).last("LIMIT 1"));
        if (term != null) {
            return term;
        }
        List<Term> terms = listTerms();
        return terms.isEmpty() ? null : terms.get(0);
    }

    @Override
    public List<ClassInfo> listClasses() {
        return classInfoMapper.selectList(Wrappers.<ClassInfo>lambdaQuery().orderByAsc(ClassInfo::getId));
    }
}
