package web.lab4.services;

import org.springframework.stereotype.Service;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import web.lab4.models.CheckResult;
import web.lab4.models.GraphPointInput;
import web.lab4.models.PointFormInput;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

@Service
@SuppressWarnings("DataFlowIssue")
public class PointService {
    private static final Pattern DECIMAL_PATTERN =
            Pattern.compile("^[+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)$");
    private static final Set<Integer> ALLOWED_X = Set.of(-5, -4, -3, -2, -1, 0, 1, 2, 3);
    private static final BigDecimal MIN_X = BigDecimal.valueOf(-5);
    private static final BigDecimal MAX_X = BigDecimal.valueOf(5);
    private static final BigDecimal MIN_Y = BigDecimal.valueOf(-5);
    private static final BigDecimal MAX_Y = BigDecimal.valueOf(3);
    private static final BigDecimal MIN_RADIUS = BigDecimal.valueOf(2);
    private static final BigDecimal MAX_RADIUS = BigDecimal.valueOf(5);

    private final AreaChecker areaChecker;

    public PointService(AreaChecker areaChecker) {
        this.areaChecker = areaChecker;
    }

    @NonNull
    public List<CheckResult> checkForm(@NonNull PointFormInput input) {
        List<String> xInputs = input.xValues();
        if (xInputs == null || xInputs.isEmpty()) {
            throw new IllegalArgumentException("Выберите хотя бы одно значение координаты X.");
        }

        BigDecimal y = validateY(input.yValue());
        BigDecimal r = validateRadius(input.rValue());
        List<BigDecimal> xValues = xInputs.stream()
                .map(xInput -> validateX(xInput, true))
                .toList();

        return xValues.stream()
                .map(x -> checkPoint(x, y, r))
                .toList();
    }

    @NonNull
    public CheckResult checkGraphPoint(@NonNull GraphPointInput input) {
        BigDecimal x = validateX(input.xValue(), false);
        BigDecimal y = validateY(input.yValue());
        BigDecimal r = validateRadius(input.rValue());
        return checkPoint(x, y, r);
    }

    private BigDecimal validateX(@Nullable String input, boolean checkboxValue) {
        BigDecimal x = parseDecimal(input, "X");
        if (checkboxValue && !isAllowedCheckboxValue(x)) {
            throw new IllegalArgumentException("Выбрано недопустимое значение координаты X.");
        }
        requireInRange(x, MIN_X, MAX_X, "Координата X должна находиться в диапазоне от -5 до 5.");
        return x;
    }

    private boolean isAllowedCheckboxValue(BigDecimal x) {
        try {
            return ALLOWED_X.contains(x.intValueExact());
        } catch (ArithmeticException exception) {
            return false;
        }
    }

    private BigDecimal validateY(@Nullable String input) {
        BigDecimal y = parseDecimal(input, "Y");
        requireInExclusiveRange(y, MIN_Y, MAX_Y,
                "Координата Y должна находиться между -5 и 3, не включая границы.");
        return y;
    }

    private BigDecimal validateRadius(@Nullable String input) {
        BigDecimal r = parseDecimal(input, "R");
        requireInExclusiveRange(r, MIN_RADIUS, MAX_RADIUS,
                "Радиус R должен находиться между 2 и 5, не включая границы.");
        return r;
    }

    private void requireInRange(BigDecimal value, BigDecimal min, BigDecimal max, String message) {
        if (value.compareTo(min) < 0 || value.compareTo(max) > 0) {
            throw new IllegalArgumentException(message);
        }
    }

    private void requireInExclusiveRange(BigDecimal value, BigDecimal min, BigDecimal max, String message) {
        if (value.compareTo(min) <= 0 || value.compareTo(max) >= 0) {
            throw new IllegalArgumentException(message);
        }
    }

    private BigDecimal parseDecimal(@Nullable String input, String parameter) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("Укажите значение " + parameter + ".");
        }

        String normalized = input.trim().replace(',', '.');
        if (!DECIMAL_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Значение " + parameter + " должно быть числом.");
        }
        try {
            return new BigDecimal(normalized);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Значение " + parameter + " должно быть числом.");
        }
    }

    private CheckResult checkPoint(BigDecimal x, BigDecimal y, BigDecimal r) {
        long startedAt = System.nanoTime();
        boolean hit = areaChecker.isPointInArea(x, y, r);
        return new CheckResult(x, y, r, hit, System.nanoTime() - startedAt);
    }
}
