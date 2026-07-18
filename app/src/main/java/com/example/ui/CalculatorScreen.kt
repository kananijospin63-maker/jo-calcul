package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalculationEntity
import kotlinx.coroutines.launch

// Custom Theme Colors for Calculator
private val DeepCharcoal = Color(0xFF121214)
private val LightCharcoal = Color(0xFF1E1E22)
private val NumberButtonColor = Color(0xFF2C2C35)
private val OperatorButtonColor = Color(0xFFFF9500)
private val FunctionButtonColor = Color(0xFF3F3F4E)
private val TextWhite = Color(0xFFFFFFFF)
private val TextGray = Color(0xFFAAAAAA)
private val TextHighlight = Color(0xFF64B5F6)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val expression by viewModel.expression.collectAsState()
    val previewResult by viewModel.previewResult.collectAsState()
    val isError by viewModel.isError.collectAsState()
    val historyList by viewModel.history.collectAsState()

    val haptic = LocalHapticFeedback.current
    var showHistorySheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()

    val scrollState = rememberScrollState()

    // Keep display scrolled to the end as user types
    LaunchedEffect(expression) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(DeepCharcoal),
        containerColor = DeepCharcoal
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Jo Calcul",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = TextWhite,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    modifier = Modifier.testTag("app_title")
                )

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showHistorySheet = true
                    },
                    modifier = Modifier.testTag("history_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "Historique",
                        tint = TextHighlight,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Display Section
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                // Expression display
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = expression.ifEmpty { "0" },
                        style = MaterialTheme.typography.displayMedium.copy(
                            color = if (isError) Color.Red else TextWhite,
                            fontWeight = FontWeight.Light,
                            fontFamily = FontFamily.SansSerif
                        ),
                        maxLines = 1,
                        textAlign = TextAlign.End,
                        modifier = Modifier.testTag("expression_display")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Real-time preview or Error status helper
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Backspace button (visible only when expression is not empty)
                    AnimatedVisibility(
                        visible = expression.isNotEmpty(),
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut()
                    ) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.onBackspace()
                            },
                            modifier = Modifier.testTag("backspace_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = "Effacer un caractère",
                                tint = TextGray,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // Right: Real-time preview result
                    AnimatedVisibility(
                        visible = previewResult.isNotEmpty(),
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Text(
                            text = previewResult,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = TextGray,
                                fontWeight = FontWeight.Normal,
                                fontFamily = FontFamily.SansSerif
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            modifier = Modifier.testTag("preview_display")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Keypad Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = LightCharcoal,
                        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                    )
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Keypad rows
                val row1 = listOf(
                    KeypadButtonData("C", ButtonType.Clear, tag = "btn_clear"),
                    KeypadButtonData("( )", ButtonType.Function, tag = "btn_parens"),
                    KeypadButtonData("%", ButtonType.Function, tag = "btn_percent"),
                    KeypadButtonData("÷", ButtonType.Operator, tag = "btn_divide")
                )
                val row2 = listOf(
                    KeypadButtonData("7", ButtonType.Number, tag = "btn_7"),
                    KeypadButtonData("8", ButtonType.Number, tag = "btn_8"),
                    KeypadButtonData("9", ButtonType.Number, tag = "btn_9"),
                    KeypadButtonData("×", ButtonType.Operator, tag = "btn_multiply")
                )
                val row3 = listOf(
                    KeypadButtonData("4", ButtonType.Number, tag = "btn_4"),
                    KeypadButtonData("5", ButtonType.Number, tag = "btn_5"),
                    KeypadButtonData("6", ButtonType.Number, tag = "btn_6"),
                    KeypadButtonData("-", ButtonType.Operator, tag = "btn_subtract")
                )
                val row4 = listOf(
                    KeypadButtonData("1", ButtonType.Number, tag = "btn_1"),
                    KeypadButtonData("2", ButtonType.Number, tag = "btn_2"),
                    KeypadButtonData("3", ButtonType.Number, tag = "btn_3"),
                    KeypadButtonData("+", ButtonType.Operator, tag = "btn_add")
                )
                val row5 = listOf(
                    KeypadButtonData("+/-", ButtonType.Function, tag = "btn_toggle_sign"),
                    KeypadButtonData("0", ButtonType.Number, tag = "btn_0"),
                    KeypadButtonData(".", ButtonType.Number, tag = "btn_decimal"),
                    KeypadButtonData("=", ButtonType.Equals, tag = "btn_equals")
                )

                val grid = listOf(row1, row2, row3, row4, row5)

                for (row in grid) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (btn in row) {
                            CalculatorButton(
                                data = btn,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    when (btn.type) {
                                        ButtonType.Number -> {
                                            if (btn.symbol == ".") viewModel.onDecimal()
                                            else viewModel.onDigit(btn.symbol)
                                        }
                                        ButtonType.Operator -> viewModel.onOperator(btn.symbol)
                                        ButtonType.Clear -> viewModel.onClear()
                                        ButtonType.Function -> {
                                            when (btn.symbol) {
                                                "( )" -> viewModel.onParentheses()
                                                "%" -> viewModel.onPercentage()
                                                "+/-" -> viewModel.onToggleSign()
                                            }
                                        }
                                        ButtonType.Equals -> viewModel.onEvaluate()
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            if (btn != row.last()) {
                                Spacer(modifier = Modifier.width(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Calculation History Bottom Sheet
    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = sheetState,
            containerColor = LightCharcoal,
            modifier = Modifier.testTag("history_sheet")
        ) {
            HistorySheetContent(
                historyList = historyList,
                onItemClick = { item ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.onLoadHistoryItem(item)
                    coroutineScope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) {
                            showHistorySheet = false
                        }
                    }
                },
                onDeleteItem = { id ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.onDeleteHistoryItem(id)
                },
                onClearAll = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.onClearHistory()
                }
            )
        }
    }
}

@Composable
fun CalculatorButton(
    data: KeypadButtonData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when (data.type) {
        ButtonType.Clear -> Color(0xFFD4D4D2)
        ButtonType.Function -> FunctionButtonColor
        ButtonType.Operator -> OperatorButtonColor
        ButtonType.Equals -> TextHighlight
        ButtonType.Number -> NumberButtonColor
    }

    val textColor = when (data.type) {
        ButtonType.Clear -> Color.Black
        ButtonType.Operator, ButtonType.Equals -> TextWhite
        else -> TextWhite
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable { onClick() }
            .testTag(data.tag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = data.symbol,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                color = textColor
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun HistorySheetContent(
    historyList: List<CalculationEntity>,
    onItemClick: (CalculationEntity) -> Unit,
    onDeleteItem: (Int) -> Unit,
    onClearAll: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.6f)
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Historique",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = TextWhite,
                    fontWeight = FontWeight.Bold
                )
            )

            if (historyList.isNotEmpty()) {
                IconButton(
                    onClick = onClearAll,
                    modifier = Modifier.testTag("clear_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Tout effacer",
                        tint = Color.Red
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = Color.DarkGray)
        Spacer(modifier = Modifier.height(16.dp))

        if (historyList.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.HistoryEdu,
                    contentDescription = null,
                    tint = TextGray,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Aucun historique de calcul",
                    color = TextGray,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(historyList, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onItemClick(item) }
                            .testTag("history_item_${item.id}"),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF25252A)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = item.expression,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = TextGray,
                                        fontFamily = FontFamily.SansSerif
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "= ${item.result}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = TextWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.SansSerif
                                    )
                                )
                            }

                            IconButton(
                                onClick = { onDeleteItem(item.id) },
                                modifier = Modifier.testTag("delete_history_item_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Supprimer ce calcul",
                                    tint = TextGray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

enum class ButtonType {
    Number, Operator, Clear, Function, Equals
}

data class KeypadButtonData(
    val symbol: String,
    val type: ButtonType,
    val tag: String
)
