package web.lab4.models;

import org.springframework.lang.Nullable;

import java.util.List;

public record PointFormInput(
        @Nullable List<String> xValues,
        @Nullable String yValue,
        @Nullable String rValue) {
}
