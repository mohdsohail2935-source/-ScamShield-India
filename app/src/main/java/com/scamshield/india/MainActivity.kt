package com.scamshield.india

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sharedText = if (intent?.action == Intent.ACTION_SEND) {
            intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        } else ""
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(
                primary = Color(0xFF1457C5),
                secondary = Color(0xFF008577),
                background = Color(0xFFF5F7FB)
            )) {
                ScamShieldApp(initialText = sharedText)
            }
        }
    }
}

private data class ScanResult(
    val score: Int,
    val level: String,
    val warnings: List<String>
)

private fun scanText(input: String): ScanResult {
    val text = input.lowercase()
    val warnings = mutableListOf<String>()

    val urgentPhrases = listOf(
        "urgent", "immediately", "account blocked", "account suspended",
        "verify now", "act now", "within 24 hours"
    )
    val moneyPhrases = listOf(
        "you won", "lottery", "prize", "cashback", "claim reward",
        "free gift", "investment guaranteed"
    )
    val credentialPhrases = listOf(
        "otp", "one time password", "upi pin", "share your pin",
        "password", "cvv", "bank details", " aadhaar "
    )

    if (urgentPhrases.any { text.contains(it) }) {
        warnings += "Uses urgent or threatening language."
    }
    if (moneyPhrases.any { text.contains(it) }) {
        warnings += "Promises a prize, reward, or unusually attractive return."
    }
    if (credentialPhrases.any { text.contains(it) }) {
        warnings += "Mentions sensitive information such as OTP, PIN, or password."
    }
    if (Regex("""https?://|www\.""").containsMatchIn(text)) {
        warnings += "Contains a web link. Check the domain carefully before opening it."
    }
    if (Regex("""\b(bit\.ly|tinyurl\.com|t\.co|rb\.gy)\b""").containsMatchIn(text)) {
        warnings += "Contains a shortened link that hides the final destination."
    }
    if (Regex("""\b\d{10,}\b""").containsMatchIn(text)) {
        warnings += "Contains a long number. Do not assume it is an official reference."
    }

    val score = (warnings.size * 18).coerceAtMost(100)
    val level = when {
        score >= 55 -> "High risk"
        score >= 25 -> "Caution"
        else -> "Lower risk"
    }
    return ScanResult(score, level, warnings)
}

@Composable
private fun ScamShieldApp(initialText: String) {
    var input by remember { mutableStateOf(initialText) }
    var result by remember { mutableStateOf<ScanResult?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("ScamShield India", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Pause. Check. Stay safe.",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Text("Paste a suspicious SMS, WhatsApp message, or URL below.")
            OutlinedTextField(
                value = input,
                onValueChange = { input = it; result = null },
                modifier = Modifier.fillMaxWidth(),
                minLines = 5,
                label = { Text("Message or link") },
                placeholder = { Text("Paste suspicious text here…") }
            )
            Button(
                onClick = { result = if (input.isBlank()) null else scanText(input) },
                modifier = Modifier.fillMaxWidth(),
                enabled = input.isNotBlank()
            ) {
                Text("Check for scam signs")
            }

            result?.let { scan ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            scan.score >= 55 -> Color(0xFFFFE8E8)
                            scan.score >= 25 -> Color(0xFFFFF3D6)
                            else -> Color(0xFFE4F5EA)
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(scan.level, style = MaterialTheme.typography.titleLarge)
                        Text("Risk indicator: ${scan.score}/100")
                        if (scan.warnings.isEmpty()) {
                            Text("No common warning signs were detected by this basic check.")
                        } else {
                            scan.warnings.forEach { warning ->
                                Text("• $warning")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text("Safety tips", style = MaterialTheme.typography.titleMedium)
            Text("• Never share an OTP, UPI PIN, CVV, or password.")
            Text("• Do not open unexpected links or install unknown APK files.")
            Text("• Verify requests using the organisation's official app or website.")
            Text(
                "This MVP uses simple on-device rules. It cannot confirm whether a message or link is genuine, and a low score does not guarantee safety.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.DarkGray
            )
        }
    }
}
