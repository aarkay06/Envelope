@file:Suppress(
    "LongMethod",
    "MaxLineLength",
    "FunctionNaming",
    "MagicNumber",
    "NoTrailingSpaces",
    "ImportOrdering",
    "UnusedImports",
    "ArgumentListWrapping"
)

package com.envelope

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.envelope.core.domain.ThemeMode
import com.envelope.core.ui.components.AnimatedBalanceCounter
import com.envelope.core.ui.components.AmountText
import com.envelope.core.ui.components.ConfirmationSheet
import com.envelope.core.ui.components.EmptyState
import com.envelope.core.ui.components.ErrorState
import com.envelope.core.ui.components.EnvelopeCard
import com.envelope.core.ui.components.LoadingState
import com.envelope.core.ui.theme.EnvelopeTheme
import com.envelope.core.ui.theme.ThemeController
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var themeController: ThemeController

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        
        setContent {
            val themeMode by themeController.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
            
            EnvelopeTheme(themeMode = themeMode) {
                val colors = EnvelopeTheme.colors
                val scope = rememberCoroutineScope()
                val scrollState = rememberScrollState()

                // State variables for Demo interaction
                var balancePaise by remember { mutableStateOf(448000L) } // Initial balance of ₹4,480.00
                var showSheet by remember { mutableStateOf(false) }
                
                // Screen states switcher: "demo" / "loading" / "empty" / "error"
                var activeScreenState by remember { mutableStateOf("demo") }

                when (activeScreenState) {
                    "loading" -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            LoadingState(message = "Syncing with bank transactions...")
                            // Back overlay button
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(top = 48.dp, start = 20.dp)
                            ) {
                                SecondaryButton(text = "Back", onClick = { activeScreenState = "demo" })
                            }
                        }
                    }
                    "empty" -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            EmptyState(
                                title = "No Envelope Transactions Yet",
                                description = "Confirm a pending UPI transfer or scan a payment QR code to start ledger logs."
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(top = 48.dp, start = 20.dp)
                            ) {
                                SecondaryButton(text = "Back", onClick = { activeScreenState = "demo" })
                            }
                        }
                    }
                    "error" -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            ErrorState(
                                title = "Sync Integrity Violation",
                                description = "Zero-based ledger sum mismatch detected. The local ledger sum has diverged from your actual bank balance.",
                                actionText = "Rebuild Snapshot",
                                onActionClick = { activeScreenState = "demo" }
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(top = 48.dp, start = 20.dp)
                            ) {
                                SecondaryButton(text = "Cancel", onClick = { activeScreenState = "demo" })
                            }
                        }
                    }
                    else -> {
                        // Main Design System Showcase
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = colors.background
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(scrollState)
                                    .padding(horizontal = 20.dp)
                                    .padding(top = 64.dp, bottom = 48.dp)
                            ) {
                                // Title Header
                                Text(
                                    text = "Design System",
                                    style = EnvelopeTheme.typography.displaySection,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Envelope visual token test harness",
                                    style = EnvelopeTheme.typography.caption,
                                    color = colors.textMuted
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                // Theme Selector row
                                Text(
                                    text = "Active Theme Mode: $themeMode",
                                    style = EnvelopeTheme.typography.bodyStrong,
                                    color = colors.textPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ThemeMode.values().forEach { mode ->
                                        val isActive = themeMode == mode
                                        if (isActive) {
                                            PrimaryButton(
                                                text = mode.name,
                                                onClick = { },
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            SecondaryButton(
                                                text = mode.name,
                                                onClick = {
                                                    scope.launch {
                                                        themeController.setThemeMode(mode)
                                                    }
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))
                                HorizontalDivider(color = colors.divider, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(24.dp))

                                // Animated Balance Counter Showcase
                                Text(
                                    text = "Animated Counter & Monospace Decimal Scales",
                                    style = EnvelopeTheme.typography.heading,
                                    color = colors.textPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.surface)
                                        .border(1.dp, colors.divider, RoundedCornerShape(12.dp))
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "Wallet Balance",
                                            style = EnvelopeTheme.typography.caption,
                                            color = colors.textMuted
                                        )
                                        AnimatedBalanceCounter(
                                            targetAmountPaise = balancePaise,
                                            style = EnvelopeTheme.typography.displayHero,
                                            color = colors.textPrimary,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            SecondaryButton(
                                                text = "+ ₹1,500.00",
                                                onClick = { balancePaise += 150000L }
                                            )
                                            SecondaryButton(
                                                text = "- ₹820.50",
                                                onClick = { balancePaise -= 82050L }
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                // AmountText scales list representation
                                Text(
                                    text = "Semantic Amount Types",
                                    style = EnvelopeTheme.typography.heading,
                                    color = colors.textPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.surface)
                                        .border(1.dp, colors.divider, RoundedCornerShape(12.dp))
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Ledger Credit (Refund)", style = EnvelopeTheme.typography.body, color = colors.textPrimary)
                                        AmountText(amountPaise = 250000L, color = colors.ledger)
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Standard Spent (Plain)", style = EnvelopeTheme.typography.body, color = colors.textPrimary)
                                        AmountText(amountPaise = 125075L, color = colors.textPrimary)
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Failed Transaction (Rust)", style = EnvelopeTheme.typography.body, color = colors.textPrimary)
                                        AmountText(
                                            amountPaise = 850000L,
                                            color = colors.rust,
                                            style = EnvelopeTheme.typography.amountRow.copy(
                                                textDecoration = TextDecoration.LineThrough
                                            )
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                // Envelope Card Showcase
                                Text(
                                    text = "Physical Die-Cut Envelope Cards",
                                    style = EnvelopeTheme.typography.heading,
                                    color = colors.textPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    // 1. Normal Spent
                                    EnvelopeCard(
                                        categoryName = "Food & Groceries",
                                        categoryColor = colors.catClay,
                                        spentPaise = 352000L,
                                        limitPaise = 800000L,
                                        icon = Icons.Default.Fastfood
                                    )
                                    // 2. Warning Spent (>85%)
                                    EnvelopeCard(
                                        categoryName = "Rent & Housing",
                                        categoryColor = colors.catIndigo,
                                        spentPaise = 720000L,
                                        limitPaise = 800000L,
                                        icon = Icons.Default.Home
                                    )
                                    // 3. Overspent (Negative balance)
                                    EnvelopeCard(
                                        categoryName = "Shopping Outings",
                                        categoryColor = colors.catBerry,
                                        spentPaise = 920000L,
                                        limitPaise = 800000L,
                                        icon = Icons.Default.ShoppingBag
                                    )
                                }

                                Spacer(modifier = Modifier.height(24.dp))
                                HorizontalDivider(color = colors.divider, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(24.dp))

                                // Modals & Reusable States showcase
                                Text(
                                    text = "Modals & States Showcase",
                                    style = EnvelopeTheme.typography.heading,
                                    color = colors.textPrimary
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PrimaryButton(
                                        text = "Open Confirmation Bottom Sheet",
                                        onClick = { showSheet = true },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        SecondaryButton(
                                            text = "Show Loading",
                                            onClick = { activeScreenState = "loading" },
                                            modifier = Modifier.weight(1f)
                                        )
                                        SecondaryButton(
                                            text = "Show Empty",
                                            onClick = { activeScreenState = "empty" },
                                            modifier = Modifier.weight(1f)
                                        )
                                        SecondaryButton(
                                            text = "Show Error",
                                            onClick = { activeScreenState = "error" },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(48.dp))
                            }
                        }

                        // Bottom sheet configuration
                        if (showSheet) {
                            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                            ConfirmationSheet(
                                onDismissRequest = { showSheet = false },
                                sheetState = sheetState
                            ) {
                                Text(
                                    text = "Confirm Fund Reallocation",
                                    style = EnvelopeTheme.typography.heading,
                                    color = colors.textPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "You are reallocation funds between active budget envelopes. This action will commit a paired credit and debit command directly onto the local event ledger.",
                                    style = EnvelopeTheme.typography.body,
                                    color = colors.textMuted
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                
                                // Showcase Amount
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.background)
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Reallocation Amount:",
                                        style = EnvelopeTheme.typography.bodyStrong,
                                        color = colors.textPrimary
                                    )
                                    AmountText(
                                        amountPaise = 250000L,
                                        style = EnvelopeTheme.typography.amountLg,
                                        color = colors.ledger
                                    )
                                }

                                Spacer(modifier = Modifier.height(24.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SecondaryButton(
                                        text = "Cancel",
                                        onClick = { showSheet = false },
                                        modifier = Modifier.weight(1f)
                                    )
                                    PrimaryButton(
                                        text = "Confirm Allocation",
                                        onClick = { showSheet = false },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EnvelopeTheme.colors
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.ledger,
            contentColor = colors.background
        ),
        shape = RoundedCornerShape(999.dp),
        modifier = modifier.height(48.dp)
    ) {
        Text(
            text = text,
            style = EnvelopeTheme.typography.heading
        )
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EnvelopeTheme.colors
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = colors.textPrimary
        ),
        border = BorderStroke(1.dp, colors.divider),
        shape = RoundedCornerShape(999.dp),
        modifier = modifier.height(48.dp)
    ) {
        Text(
            text = text,
            style = EnvelopeTheme.typography.heading
        )
    }
}
