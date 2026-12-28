package web.lab4.services;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class AreaChecker {
    public boolean isPointInArea(BigDecimal x, BigDecimal y, BigDecimal r) {
        return isInSecondQuadrantSquare(x, y, r)
                || isInThirdQuadrantCircle(x, y, r)
                || isInFourthQuadrantTriangle(x, y, r);
    }

    private boolean isInSecondQuadrantSquare(BigDecimal x, BigDecimal y, BigDecimal r) {
        return x.signum() <= 0
                && y.signum() >= 0
                && x.compareTo(r.negate()) >= 0
                && y.compareTo(r) <= 0;
    }

    private boolean isInThirdQuadrantCircle(BigDecimal x, BigDecimal y, BigDecimal r) {
        BigDecimal halfRadius = r.divide(BigDecimal.valueOf(2));
        BigDecimal distanceSquared = x.multiply(x).add(y.multiply(y));
        return x.signum() <= 0
                && y.signum() <= 0
                && distanceSquared.compareTo(halfRadius.multiply(halfRadius)) <= 0;
    }

    private boolean isInFourthQuadrantTriangle(BigDecimal x, BigDecimal y, BigDecimal r) {
        return x.signum() >= 0
                && y.signum() <= 0
                && x.compareTo(r) <= 0
                && y.multiply(BigDecimal.valueOf(2)).compareTo(x.subtract(r)) >= 0;
    }
}
