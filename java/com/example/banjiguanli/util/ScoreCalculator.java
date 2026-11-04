package com.example.banjiguanli.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class ScoreCalculator {

    private static final BigDecimal DEFAULT_USUAL_WEIGHT = new BigDecimal("0.30");
    private static final BigDecimal DEFAULT_EXAM_WEIGHT = new BigDecimal("0.70");

    private ScoreCalculator() {
    }

    public static BigDecimal calcTotal(BigDecimal usual, BigDecimal exam, BigDecimal usualWeight, BigDecimal examWeight) {
        BigDecimal w1 = usualWeight == null ? DEFAULT_USUAL_WEIGHT : usualWeight;
        BigDecimal w2 = examWeight == null ? DEFAULT_EXAM_WEIGHT : examWeight;
        return usual.multiply(w1).add(exam.multiply(w2)).setScale(1, RoundingMode.HALF_UP);
    }

    public static boolean isPass(BigDecimal total, Integer passScore) {
        int line = passScore == null ? 60 : passScore;
        return total.compareTo(BigDecimal.valueOf(line)) >= 0;
    }
}
