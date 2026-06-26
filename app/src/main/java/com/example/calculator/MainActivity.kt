package com.example.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.calculator.ui.theme.CalculatorTheme
import kotlin.math.*

enum class CalculatorMode {
    Basic, Scientific, Matrix, Statistics
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculatorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CalculatorApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorApp() {
    // SEN 104 & 214 ASSIGNMENT - EXTRA CREDIT FEATURES INCLUDED:
    // 1. Trigonometric (sin, cos, tan) & Hyperbolic (sinh, cosh, tanh)
    // 2. Matrix operations (2x2 to 4x4, Add, Multiply, Determinant)
    // 3. Permutations (nPr) and Combinations (nCr)
    // 4. Statistical computations (Mean, Median, Range, Variance, Std Dev)
    var mode by remember { mutableStateOf(CalculatorMode.Basic) }
    var displayText by remember { mutableStateOf("0") }
    var resultText by remember { mutableStateOf("") }
    val evaluator = remember { ExpressionEvaluator() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scientific Calculator") },
                actions = {
                    var expanded by remember { mutableStateOf(false) }
                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Default.Menu, contentDescription = "Mode")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        CalculatorMode.entries.forEach { m ->
                            DropdownMenuItem(
                                text = { Text(m.name) },
                                onClick = {
                                    mode = m
                                    expanded = false
                                    displayText = "0"
                                    resultText = ""
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            when (mode) {
                CalculatorMode.Basic, CalculatorMode.Scientific -> {
                    StandardCalculatorUI(
                        mode = mode,
                        displayText = displayText,
                        resultText = resultText,
                        onDisplayChange = { displayText = it },
                        onResultChange = { resultText = it },
                        evaluator = evaluator
                    )
                }
                CalculatorMode.Matrix -> MatrixCalculatorUI()
                CalculatorMode.Statistics -> StatisticsCalculatorUI()
            }
        }
    }
}

@Composable
fun StandardCalculatorUI(
    mode: CalculatorMode,
    displayText: String,
    resultText: String,
    onDisplayChange: (String) -> Unit,
    onResultChange: (String) -> Unit,
    evaluator: ExpressionEvaluator
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Display Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(8.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = displayText,
                    style = MaterialTheme.typography.displayMedium,
                    maxLines = 2,
                    textAlign = TextAlign.End
                )
                if (resultText.isNotEmpty()) {
                    Text(
                        text = resultText,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.End
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Buttons
        val buttons = if (mode == CalculatorMode.Basic) {
            listOf(
                "C", "(", ")", "/",
                "7", "8", "9", "*",
                "4", "5", "6", "-",
                "1", "2", "3", "+",
                "0", ".", "DEL", "="
            )
        } else {
            listOf(
                "sin", "cos", "tan", "sqrt", "C",
                "sinh", "cosh", "tanh", "^", "DEL",
                "log", "ln", "fact", "PI", "/",
                "nCr", "nPr", "(", ")", "*",
                "7", "8", "9", ",", "-",
                "4", "5", "6", "0", "+",
                "1", "2", "3", ".", "="
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(if (mode == CalculatorMode.Basic) 4 else 5),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(2f)
        ) {
            items(buttons) { btn ->
                CalculatorButton(btn) {
                    handleButtonClick(btn, displayText, onDisplayChange, onResultChange, evaluator)
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(text: String, onClick: () -> Unit) {
    val containerColor = when {
        text == "=" -> MaterialTheme.colorScheme.primaryContainer
        text == "C" || text == "DEL" -> MaterialTheme.colorScheme.errorContainer
        text.any { it.isDigit() } || text == "." -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.secondaryContainer
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(containerColor)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = if (text.length > 3) 14.sp else 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

fun handleButtonClick(
    btn: String,
    currentDisplay: String,
    onDisplayChange: (String) -> Unit,
    onResultChange: (String) -> Unit,
    evaluator: ExpressionEvaluator
) {
    when (btn) {
        "C" -> {
            onDisplayChange("0")
            onResultChange("")
        }
        "DEL" -> {
            if (currentDisplay.length > 1) {
                onDisplayChange(currentDisplay.dropLast(1))
            } else {
                onDisplayChange("0")
            }
        }
        "=" -> {
            try {
                val expression = currentDisplay
                    .replace("PI", PI.toString())
                
                val res = evaluator.eval(expression)
                onResultChange(res.toString())
            } catch (_: Exception) {
                onResultChange("Error")
            }
        }
        "sin", "cos", "tan", "sinh", "cosh", "tanh", "sqrt", "log", "ln", "nCr", "nPr", "fact" -> {
            if (currentDisplay == "0") onDisplayChange("$btn(")
            else onDisplayChange("$currentDisplay$btn(")
        }
        "PI" -> {
            if (currentDisplay == "0") onDisplayChange("PI")
            else onDisplayChange("${currentDisplay}PI")
        }
        "," -> {
            onDisplayChange("${currentDisplay},")
        }
        else -> {
            if (currentDisplay == "0") onDisplayChange(btn)
            else onDisplayChange(currentDisplay + btn)
        }
    }
}

@Composable
fun MatrixCalculatorUI() {
    var matrixA by remember { mutableStateOf(List(4) { List(4) { "" } }) }
    var matrixB by remember { mutableStateOf(List(4) { List(4) { "" } }) }
    var matrixResult by remember { mutableStateOf<List<List<Double>>?>(null) }
    var matrixOpResult by remember { mutableStateOf("") }
    var size by remember { mutableStateOf(2) }

    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        Text("Matrix Operations", style = MaterialTheme.typography.headlineMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Size: ")
            listOf(2, 3, 4).forEach { s ->
                RadioButton(selected = size == s, onClick = { size = s })
                Text("${s}x$s")
                Spacer(modifier = Modifier.width(8.dp))
            }
        }

        Text("Matrix A")
        MatrixInput(size, matrixA) { r, c, v ->
            val newMatrix = matrixA.mapIndexed { ri, row ->
                if (ri == r) row.mapIndexed { ci, col -> if (ci == c) v else col } else row
            }
            matrixA = newMatrix
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Matrix B")
        MatrixInput(size, matrixB) { r, c, v ->
            val newMatrix = matrixB.mapIndexed { ri, row ->
                if (ri == r) row.mapIndexed { ci, col -> if (ci == c) v else col } else row
            }
            matrixB = newMatrix
        }

        Row(modifier = Modifier.padding(vertical = 8.dp)) {
            Button(onClick = {
                matrixResult = addMatrices(matrixA, matrixB, size)
            }) { Text("A + B") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                matrixResult = multiplyMatrices(matrixA, matrixB, size)
            }) { Text("A * B") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                val det = calculateDeterminant(matrixA, size)
                matrixOpResult = "Det(A) = $det"
            }) { Text("Det(A)") }
        }

        if (matrixOpResult.isNotEmpty()) {
            Text(matrixOpResult, fontWeight = FontWeight.Bold)
        }

        matrixResult?.let { result ->
            Text("Result:")
            result.forEach { row ->
                Text(row.joinToString("  ") { value -> String.format("%.2f", value) })
            }
        }
    }
}

@Composable
fun MatrixInput(size: Int, matrix: List<List<String>>, onValueChange: (Int, Int, String) -> Unit) {
    Column {
        for (r in 0 until size) {
            Row {
                for (c in 0 until size) {
                    OutlinedTextField(
                        value = matrix[r][c],
                        onValueChange = { onValueChange(r, c, it) },
                        modifier = Modifier.width(70.dp).padding(2.dp),
                        singleLine = true
                    )
                }
            }
        }
    }
}

fun addMatrices(a: List<List<String>>, b: List<List<String>>, size: Int): List<List<Double>> {
    return List(size) { r ->
        List(size) { c ->
            (a[r][c].toDoubleOrNull() ?: 0.0) + (b[r][c].toDoubleOrNull() ?: 0.0)
        }
    }
}

fun multiplyMatrices(a: List<List<String>>, b: List<List<String>>, size: Int): List<List<Double>> {
    return List(size) { r ->
        List(size) { c ->
            var sum = 0.0
            for (k in 0 until size) {
                sum += (a[r][k].toDoubleOrNull() ?: 0.0) * (b[k][c].toDoubleOrNull() ?: 0.0)
            }
            sum
        }
    }
}

fun calculateDeterminant(m: List<List<String>>, size: Int): Double {
    val a = m.map { row -> row.map { it.toDoubleOrNull() ?: 0.0 } }
    return when (size) {
        2 -> a[0][0] * a[1][1] - a[0][1] * a[1][0]
        3 -> a[0][0] * (a[1][1] * a[2][2] - a[1][2] * a[2][1]) -
                a[0][1] * (a[1][0] * a[2][2] - a[1][2] * a[2][0]) +
                a[0][2] * (a[1][0] * a[2][1] - a[1][1] * a[2][0])
        4 -> {
            // Simple recursive Laplace expansion for 4x4
            var det = 0.0
            for (i in 0 until 4) {
                val subMatrix = List(3) { r ->
                    List(3) { c ->
                        val colIndex = if (c >= i) c + 1 else c
                        a[r + 1][colIndex]
                    }
                }
                // Determinant of 3x3
                val subDet = subMatrix[0][0] * (subMatrix[1][1] * subMatrix[2][2] - subMatrix[1][2] * subMatrix[2][1]) -
                             subMatrix[0][1] * (subMatrix[1][0] * subMatrix[2][2] - subMatrix[1][2] * subMatrix[2][0]) +
                             subMatrix[0][2] * (subMatrix[1][0] * subMatrix[2][1] - subMatrix[1][1] * subMatrix[2][0])
                det += (if (i % 2 == 0) 1 else -1) * a[0][i] * subDet
            }
            det
        }
        else -> 0.0
    }
}

@Composable
fun StatisticsCalculatorUI() {
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    Column {
        Text("Statistics", style = MaterialTheme.typography.headlineMedium)
        Text("Enter numbers separated by commas:")
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("e.g. 10, 20, 30") }
        )
        Row(modifier = Modifier.padding(vertical = 8.dp)) {
            Button(onClick = {
                val numbers = input.split(",").mapNotNull { it.trim().toDoubleOrNull() }.sorted()
                if (numbers.isNotEmpty()) {
                    val mean = numbers.average()
                    val variance = numbers.map { (it - mean).pow(2) }.average()
                    val stdDev = sqrt(variance)
                    val median = if (numbers.size % 2 == 0) (numbers[numbers.size / 2 - 1] + numbers[numbers.size / 2]) / 2.0 else numbers[numbers.size / 2]
                    val range = numbers.last() - numbers.first()
                    result = "Mean: %.2f\nMedian: %.2f\nRange: %.2f\nVariance: %.2f\nStd Dev: %.2f".format(mean, median, range, variance, stdDev)
                }
            }) { Text("Calculate") }
        }
        Text(result)
    }
}

@Preview(showBackground = true)
@Composable
fun CalculatorPreview() {
    CalculatorTheme {
        CalculatorApp()
    }
}
