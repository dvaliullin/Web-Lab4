package web.lab4.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import web.lab4.models.CheckResult;
import web.lab4.models.GraphPointInput;
import web.lab4.models.PointFormInput;
import web.lab4.services.PointService;
import web.lab4.services.ResultStorage;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@SuppressWarnings("DataFlowIssue")
public class PointController {
    private static final List<String> X_OPTIONS = List.of("-5", "-4", "-3", "-2", "-1", "0", "1", "2", "3");

    private final PointService pointService;
    private final ResultStorage resultStorage;

    public PointController(PointService pointService, ResultStorage resultStorage) {
        this.pointService = pointService;
        this.resultStorage = resultStorage;
    }

    @GetMapping("/app")
    public String application(@NonNull Model model) {
        prepareForm(model, new PointFormInput(null, null, null));
        addResults(model);
        return "app";
    }

    @PostMapping("/check")
    public String checkForm(
            @RequestParam(name = "x", required = false) @Nullable List<String> xValues,
            @RequestParam(name = "y", required = false) @Nullable String yInput,
            @RequestParam(name = "r", required = false) @Nullable String rInput,
            @NonNull Model model) {
        PointFormInput input = new PointFormInput(xValues, yInput, rInput);
        prepareForm(model, input);
        try {
            resultStorage.addAll(pointService.checkForm(input));
        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
        }
        addResults(model);
        return "app";
    }

    @PostMapping("/check/point")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> checkGraphPoint(
            @RequestParam(name = "x", required = false) @Nullable String xInput,
            @RequestParam(name = "y", required = false) @Nullable String yInput,
            @RequestParam(name = "r", required = false) @Nullable String rInput) {
        try {
            CheckResult result = pointService.checkGraphPoint(new GraphPointInput(xInput, yInput, rInput));
            resultStorage.add(result);
            return ResponseEntity.ok(successBody(result));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorBody(exception));
        }
    }

    private void prepareForm(
            @NonNull Model model,
            @NonNull PointFormInput input) {
        model.addAttribute("xOptions", X_OPTIONS);
        model.addAttribute("selectedX", input.xValues() == null ? List.of() : input.xValues());
        model.addAttribute("yValue", input.yValue() == null ? "" : input.yValue());
        model.addAttribute("rValue", input.rValue() == null ? "" : input.rValue());
    }

    private Map<String, Object> successBody(@NonNull CheckResult result) {
        return Map.of("hit", result.isHit());
    }

    private Map<String, Object> errorBody(IllegalArgumentException exception) {
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("message", exception.getMessage());
        return error;
    }

    private void addResults(@NonNull Model model) {
        model.addAttribute("results", resultStorage.getResults());
    }
}
