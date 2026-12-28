package web.lab4.models;

import org.springframework.lang.Nullable;

public record GraphPointInput(
        @Nullable String xValue,
        @Nullable String yValue,
        @Nullable String rValue) {
}
