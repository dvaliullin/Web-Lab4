const canvas = document.getElementById("areaCanvas");
const context = canvas.getContext("2d");
const radiusInput = document.getElementById("rInput");
const messageBox = document.getElementById("graphMessage");
const form = document.getElementById("pointForm");

const GRAPH = { margin: 42 };
const PAGE_SIZE = 10;
const allowedX = new Set(["-5", "-4", "-3", "-2", "-1", "0", "1", "2", "3"]);

function decimalParts(input) {
    const normalized = input.trim().replace(",", ".");
    if (!/^[+-]?(?:\d+(?:\.\d*)?|\.\d+)$/.test(normalized)) {
        return null;
    }

    const negative = normalized.startsWith("-");
    const unsigned = /^[+-]/.test(normalized) ? normalized.slice(1) : normalized;
    const [whole = "0", fractional = ""] = unsigned.split(".");
    const integer = whole.replace(/^0+/, "") || "0";
    const fraction = fractional.replace(/0+$/, "");
    const isZero = integer === "0" && fraction === "";

    return { negative: negative && !isZero, integer, fraction };
}

function compareMagnitude(left, right) {
    if (left.integer.length !== right.integer.length) {
        return left.integer.length < right.integer.length ? -1 : 1;
    }
    if (left.integer !== right.integer) {
        return left.integer < right.integer ? -1 : 1;
    }

    const fractionLength = Math.max(left.fraction.length, right.fraction.length);
    for (let index = 0; index < fractionLength; index++) {
        const leftDigit = left.fraction[index] || "0";
        const rightDigit = right.fraction[index] || "0";
        if (leftDigit !== rightDigit) {
            return leftDigit < rightDigit ? -1 : 1;
        }
    }
    return 0;
}

function compareDecimals(leftInput, rightInput) {
    const left = decimalParts(leftInput);
    const right = decimalParts(rightInput);
    if (!left || !right) {
        return null;
    }
    if (left.negative !== right.negative) {
        return left.negative ? -1 : 1;
    }
    const comparison = compareMagnitude(left, right);
    if (comparison === 0) {
        return 0;
    }
    return left.negative ? -comparison : comparison;
}

function isDecimalBetweenExclusive(input, minimum, maximum) {
    const lowerComparison = compareDecimals(input, minimum);
    const upperComparison = compareDecimals(input, maximum);
    return lowerComparison !== null && lowerComparison > 0
        && upperComparison !== null && upperComparison < 0;
}

function selectedRadius() {
    const raw = radiusInput.value.trim().replace(",", ".");
    if (!isDecimalBetweenExclusive(raw, "2", "5")) {
        return null;
    }
    return { raw, value: Number(raw) };
}

function showMessage(message) {
    messageBox.textContent = message;
    messageBox.hidden = false;
}

function hideMessage() {
    messageBox.textContent = "";
    messageBox.hidden = true;
}

function drawLine(x1, y1, x2, y2) {
    context.beginPath();
    context.moveTo(x1, y1);
    context.lineTo(x2, y2);
    context.stroke();
}

function drawArea(cx, cy, radiusPixels) {
    context.fillStyle = "rgba(47, 128, 237, .78)";
    drawSecondQuadrantSquare(cx, cy, radiusPixels);
    drawThirdQuadrantCircle(cx, cy, radiusPixels);
    drawFourthQuadrantTriangle(cx, cy, radiusPixels);
}

function drawSecondQuadrantSquare(cx, cy, radiusPixels) {
    context.fillRect(cx - radiusPixels, cy - radiusPixels, radiusPixels, radiusPixels);
}

function drawThirdQuadrantCircle(cx, cy, radiusPixels) {
    context.beginPath();
    context.moveTo(cx, cy);
    context.lineTo(cx - radiusPixels / 2, cy);
    context.arc(cx, cy, radiusPixels / 2, Math.PI, Math.PI / 2, true);
    context.closePath();
    context.fill();
}

function drawFourthQuadrantTriangle(cx, cy, radiusPixels) {
    context.beginPath();
    context.moveTo(cx, cy);
    context.lineTo(cx + radiusPixels, cy);
    context.lineTo(cx, cy + radiusPixels / 2);
    context.closePath();
    context.fill();
}

function drawAxes(cx, cy, radiusPixels, radius) {
    drawAxisLines(cx, cy);
    drawAxisLabels(cx, cy);
    drawTicks(cx, cy, radiusPixels, radius);
}

function drawAxisLines(cx, cy) {
    context.strokeStyle = "#17212f";
    context.fillStyle = "#17212f";
    context.lineWidth = 1.4;
    drawLine(18, cy, canvas.width - 18, cy);
    drawLine(cx, canvas.height - 18, cx, 18);
}

function drawAxisLabels(cx, cy) {
    context.font = "13px Arial";
    context.fillText("x", canvas.width - 18, cy - 9);
    context.fillText("y", cx + 8, 20);
}

function drawTicks(cx, cy, radiusPixels, radius) {
    [-1, -.5, .5, 1].forEach(factor => {
        const tickX = cx + factor * radiusPixels;
        const tickY = cy - factor * radiusPixels;
        drawTick(tickX, tickY, cx, cy);
        drawTickLabels(tickX, tickY, cx, cy, factor, radius);
    });
}

function drawTick(x, y, cx, cy) {
    drawLine(x, cy - 4, x, cy + 4);
    drawLine(cx - 4, y, cx + 4, y);
}

function tickLabel(factor, radius) {
    if (!radius) {
        return Math.abs(factor) === 1 ? "R" : "R/2";
    }
    const value = Math.abs(factor) === 1 ? radius.value : radius.value / 2;
    return String(Number(value.toFixed(2)));
}

function drawTickLabels(x, y, cx, cy, factor, radius) {
    const label = tickLabel(factor, radius);
    const signedLabel = (factor < 0 ? "-" : "") + label;
    context.fillText(signedLabel, x - 13, cy - 8);
    context.fillText(signedLabel, cx + 7, y + 4);
}

function drawSavedPoints(cx, cy, radiusPixels, radius) {
    document.querySelectorAll(".point-row").forEach(row => {
        drawSavedPoint(row, cx, cy, radiusPixels, radius);
    });
}

function drawSavedPoint(row, cx, cy, radiusPixels, radius) {
    const scale = radius ? radius.value : Number(row.dataset.r);
    const x = cx + (Number(row.dataset.x) / scale) * radiusPixels;
    const y = cy - (Number(row.dataset.y) / scale) * radiusPixels;

    context.beginPath();
    context.arc(x, y, 4.5, 0, 2 * Math.PI);
    context.fillStyle = row.querySelector(".hit") ? "#17834b" : "#c93636";
    context.fill();
    context.strokeStyle = "#fff";
    context.lineWidth = 1;
    context.stroke();
}

function redraw() {
    const center = canvas.width / 2;
    const radius = selectedRadius();
    const graphRadius = radius ? radius.value : 4;
    const radiusPixels = ((canvas.width / 2 - GRAPH.margin) / 5) * graphRadius;

    context.clearRect(0, 0, canvas.width, canvas.height);
    drawArea(center, center, radiusPixels);
    drawAxes(center, center, radiusPixels, radius);
    drawSavedPoints(center, center, radiusPixels, radius);
}

function formValidationError() {
    const selectedX = Array.from(form.querySelectorAll('input[name="x"]:checked'));
    const yInput = document.getElementById("yInput").value;

    if (selectedX.length === 0 || selectedX.some(input => !allowedX.has(input.value))) {
        return "Выберите хотя бы одно допустимое значение координаты X.";
    }
    if (!isDecimalBetweenExclusive(yInput, "-5", "3")) {
        return "Координата Y должна быть числом в диапазоне (-5 ... 3).";
    }
    if (!selectedRadius()) {
        return "Радиус R должен быть числом в диапазоне (2 ... 5).";
    }
    return null;
}

function validateForm(event) {
    const error = document.getElementById("formMessage");
    const message = formValidationError();
    if (!message) {
        error.hidden = true;
        return;
    }
    error.textContent = message;
    error.hidden = false;
    event.preventDefault();
}

function graphCoordinates(event) {
    const bounds = canvas.getBoundingClientRect();
    const pixelX = (event.clientX - bounds.left) * (canvas.width / bounds.width);
    const pixelY = (event.clientY - bounds.top) * (canvas.height / bounds.height);
    const unit = (canvas.width / 2 - GRAPH.margin) / 5;
    return {
        x: ((pixelX - canvas.width / 2) / unit).toFixed(4),
        y: ((canvas.height / 2 - pixelY) / unit).toFixed(4)
    };
}

function graphRequestBody(coordinates, radius) {
    return new URLSearchParams({
        x: coordinates.x,
        y: coordinates.y,
        r: radius.raw
    });
}

async function postGraphPoint(body) {
    const response = await fetch(canvas.dataset.checkUrl, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
        body
    });
    const result = await response.json();
    if (!response.ok) {
        throw new Error(result.message || "Не удалось проверить точку.");
    }
}

async function submitGraphPoint(event) {
    const radius = selectedRadius();
    if (!radius) {
        showMessage("Невозможно определить координаты: сначала укажите радиус R в диапазоне (2 ... 5).");
        return;
    }

    hideMessage();
    try {
        await postGraphPoint(graphRequestBody(graphCoordinates(event), radius));
        window.location.reload();
    } catch (error) {
        showMessage(error.message || "Не удалось связаться с сервером. Повторите попытку.");
    }
}

function makePageButton(label, disabled, onSelect) {
    const button = document.createElement("button");
    button.type = "button";
    button.className = "page-btn";
    button.textContent = label;
    button.disabled = disabled;
    button.addEventListener("click", onSelect);
    return button;
}

function renderPagination(container, currentPage, totalPages, onSelect) {
    container.replaceChildren();
    container.append(
        makePageButton("«", currentPage === 1, () => onSelect(1)),
        makePageButton("‹", currentPage === 1, () => onSelect(currentPage - 1))
    );

    const indicator = document.createElement("span");
    indicator.className = "page-indicator";
    indicator.textContent = `Страница ${currentPage} из ${totalPages}`;
    container.appendChild(indicator);

    container.append(
        makePageButton("›", currentPage === totalPages, () => onSelect(currentPage + 1)),
        makePageButton("»", currentPage === totalPages, () => onSelect(totalPages))
    );
}

function showPage(rows, page) {
    const firstVisible = (page - 1) * PAGE_SIZE;
    rows.forEach((row, index) => {
        row.hidden = index < firstVisible || index >= firstVisible + PAGE_SIZE;
    });
}

function initPagination() {
    const container = document.getElementById("pagination");
    const rows = Array.from(document.querySelectorAll(".point-row"));
    if (!container || rows.length === 0) {
        return;
    }

    const totalPages = Math.ceil(rows.length / PAGE_SIZE);
    const selectPage = page => {
        showPage(rows, page);
        renderPagination(container, page, totalPages, selectPage);
    };
    selectPage(1);
}

function initApp() {
    form.addEventListener("submit", validateForm);
    radiusInput.addEventListener("input", () => {
        hideMessage();
        redraw();
    });
    canvas.addEventListener("click", submitGraphPoint);
    initPagination();
    redraw();
}

initApp();
