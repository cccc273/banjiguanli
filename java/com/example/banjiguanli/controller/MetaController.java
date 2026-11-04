package com.example.banjiguanli.controller;

import com.example.banjiguanli.common.Result;
import com.example.banjiguanli.entity.ClassInfo;
import com.example.banjiguanli.entity.Term;
import com.example.banjiguanli.service.MetaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MetaController {

    private final MetaService metaService;

    @GetMapping("/terms")
    public Result<List<Term>> terms() {
        return Result.ok(metaService.listTerms());
    }

    @GetMapping("/terms/current")
    public Result<Term> currentTerm() {
        return Result.ok(metaService.currentTerm());
    }

    @GetMapping("/classes")
    public Result<List<ClassInfo>> classes() {
        return Result.ok(metaService.listClasses());
    }
}
