package com.example.banjiguanli.controller;

import com.example.banjiguanli.common.Constants;
import com.example.banjiguanli.common.PageResult;
import com.example.banjiguanli.common.RequireRole;
import com.example.banjiguanli.common.Result;
import com.example.banjiguanli.dto.ScoreBatchForm;
import com.example.banjiguanli.dto.ScoreQuery;
import com.example.banjiguanli.service.ScoreService;
import com.example.banjiguanli.vo.EntryRowVO;
import com.example.banjiguanli.vo.ScoreRowVO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@RestController
@RequestMapping("/api/scores")
@RequiredArgsConstructor
public class ScoreController {

    private final ScoreService scoreService;

    @GetMapping
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<PageResult<ScoreRowVO>> page(ScoreQuery query) {
        return Result.ok(scoreService.page(query));
    }

    @GetMapping("/entry")
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<List<EntryRowVO>> entry(@RequestParam Long courseId) {
        return Result.ok(scoreService.entryRows(courseId));
    }

    @PostMapping("/batch")
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<Void> saveBatch(@RequestBody @Valid ScoreBatchForm form) {
        scoreService.saveBatch(form);
        return Result.ok("保存成功", null);
    }

    @PostMapping("/submit")
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<Void> submit(@RequestParam Long courseId) {
        scoreService.submit(courseId);
        return Result.ok("提交成功", null);
    }

    @PostMapping("/unlock")
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<Void> unlock(@RequestParam Long courseId) {
        scoreService.unlock(courseId);
        return Result.ok("已解锁", null);
    }

    @GetMapping("/my")
    @RequireRole(Constants.ROLE_STUDENT)
    public Result<List<ScoreRowVO>> my(@RequestParam(required = false) Long termId) {
        return Result.ok(scoreService.myScores(termId));
    }

    @GetMapping("/export")
    @RequireRole(Constants.ROLE_TEACHER)
    public void export(@RequestParam Long courseId, HttpServletResponse response) throws IOException {
        List<EntryRowVO> rows = scoreService.entryRows(courseId);
        response.setContentType("text/csv;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=scores_" + courseId + ".csv");
        PrintWriter writer = response.getWriter();
        writer.write('\uFEFF');
        writer.println("学号,姓名,平时分,期末分,总评,是否及格,状态,备注");
        for (EntryRowVO row : rows) {
            writer.println(String.join(",",
                    csv(row.getSno()),
                    csv(row.getStudentName()),
                    csv(row.getUsualScore()),
                    csv(row.getExamScore()),
                    csv(row.getTotalScore()),
                    row.getIsPass() == null ? "" : (row.getIsPass() == 1 ? "及格" : "不及格"),
                    statusText(row.getStatus()),
                    csv(row.getRemark())));
        }
        writer.flush();
    }

    private String csv(Object value) {
        return value == null ? "" : String.valueOf(value).replace(",", "，");
    }

    private String statusText(String status) {
        if (Constants.STATUS_SUBMITTED.equals(status)) {
            return "已提交";
        }
        if (Constants.STATUS_DRAFT.equals(status)) {
            return "草稿";
        }
        return "未录入";
    }
}
