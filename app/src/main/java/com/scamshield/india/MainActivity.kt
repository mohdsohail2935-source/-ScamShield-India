package com.scamshield.india

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val Navy = Color(0xFF123B5D)
private val Teal = Color(0xFF087F8C)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Navy,
                    secondary = Teal,
                    background = Color(0xFFF4F7FA),
                    surface = Color.White
                )
            ) { MedVerseApp() }
        }
    }
}

private data class Medicine(
    val name: String,
    val generic: String,
    val use: String,
    val caution: String
)

private val medicines = listOf(
    Medicine("Paracetamol", "Acetaminophen", "Commonly used for pain and fever.", "Check the strength and avoid taking multiple products containing paracetamol. Ask a clinician or pharmacist if you have liver disease or are unsure about the dose."),
    Medicine("Cetirizine", "Cetirizine", "An antihistamine used for allergy symptoms.", "May cause drowsiness. Check the label and ask a healthcare professional before combining it with alcohol or sedating medicines."),
    Medicine("Ibuprofen", "Ibuprofen", "A non-steroidal anti-inflammatory medicine used for pain and inflammation.", "May not be suitable for people with stomach ulcers, kidney disease, some heart conditions, or pregnancy. Ask a professional before use."),
    Medicine("Amoxicillin", "Amoxicillin", "A prescription antibiotic used for certain bacterial infections.", "Use only when prescribed. It does not treat viral infections. Tell your clinician about penicillin allergy.")
)

@Composable
private fun MedVerseApp() {
    var page by remember { mutableStateOf("Home") }
    var query by remember { mutableStateOf("") }
    var selectedMedicine by remember { mutableStateOf<Medicine?>(null) }
    var firstDrug by remember { mutableStateOf("") }
    var secondDrug by remember { mutableStateOf("") }
    var interactionMessage by remember { mutableStateOf("") }
    var reminderText by remember { mutableStateOf("") }
    var reminders by remember { mutableStateOf(listOf<String>()) }
    var glossaryQuery by remember { mutableStateOf("") }

    Scaffold(
        bottomBar = {
            NavigationBar {
                listOf("Home", "Medicines", "Interactions", "Reminders", "Learn").forEach { item ->
                    NavigationBarItem(
                        selected = page == item,
                        onClick = { page = item },
                        icon = { Text(when (item) { "Home" -> "⌂"; "Medicines" -> "＋"; "Interactions" -> "⇄"; "Reminders" -> "◷"; else -> "文" }) },
                        label = { Text(item) }
                    )
                }
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("MedVerse", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = Navy)
            Text("Healthcare knowledge, wherever you are.", color = Teal)
            when (page) {
                "Home" -> {
                    Text("Your health companion", style = MaterialTheme.typography.headlineSmall)
                    Text("Explore medicine information, learn health terms and organise simple medication reminders.")
                    FeatureCard("Medicine information", "Search a small starter catalogue of common medicines.") { page = "Medicines" }
                    FeatureCard("Interaction safety", "Learn why medicine combinations should be checked by a professional.") { page = "Interactions" }
                    FeatureCard("Medication reminders", "Keep a simple reminder list on this screen.") { page = "Reminders" }
                    FeatureCard("Health language guide", "Understand common medical terms in English and Hindi.") { page = "Learn" }
                    Notice("Educational information only. MedVerse does not diagnose, prescribe, confirm medicine authenticity, or replace a doctor or pharmacist.")
                }
                "Medicines" -> {
                    Text("Medicine guide", style = MaterialTheme.typography.headlineSmall)
                    OutlinedTextField(query, { query = it; selectedMedicine = null }, Modifier.fillMaxWidth(), label = { Text("Search medicine name") }, singleLine = true)
                    val matches = medicines.filter { it.name.contains(query, true) || it.generic.contains(query, true) }
                    if (query.isBlank()) Text("Try Paracetamol, Cetirizine, Ibuprofen or Amoxicillin.")
                    matches.forEach { medicine ->
                        OutlinedButton(onClick = { selectedMedicine = medicine }, modifier = Modifier.fillMaxWidth()) {
                            Text(medicine.name + "  ·  " + medicine.generic)
                        }
                    }
                    selectedMedicine?.let { medicine ->
                        Card {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(medicine.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text("Generic: ${medicine.generic}")
                                Text(medicine.use)
                                Text("Important caution", fontWeight = FontWeight.Bold, color = Teal)
                                Text(medicine.caution)
                            }
                        }
                    }
                    Notice("Starter catalogue only. This is not a complete drug database or personal medical advice. Always read the local product leaflet and consult a qualified professional.")
                }
                "Interactions" -> {
                    Text("Medicine interaction safety", style = MaterialTheme.typography.headlineSmall)
                    Text("Enter two medicine names to prepare a question for your pharmacist or doctor.")
                    OutlinedTextField(firstDrug, { firstDrug = it }, Modifier.fillMaxWidth(), label = { Text("Medicine 1") }, singleLine = true)
                    OutlinedTextField(secondDrug, { secondDrug = it }, Modifier.fillMaxWidth(), label = { Text("Medicine 2") }, singleLine = true)
                    Button(onClick = { interactionMessage = "No verified interaction database is connected yet. Please ask a pharmacist or prescriber to review $firstDrug and $secondDrug." }, enabled = firstDrug.isNotBlank() && secondDrug.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Prepare safety note") }
                    if (interactionMessage.isNotBlank()) Text(interactionMessage, color = Teal)
                    Notice("A verified interaction database is not connected in this first version. MedVerse cannot determine whether this combination is safe. Do not start, stop or combine medicines based on this screen. Ask a pharmacist or prescriber.")
                }
                "Reminders" -> {
                    Text("My reminders", style = MaterialTheme.typography.headlineSmall)
                    Text("Add a note such as a medicine name and the time you intend to take it.")
                    OutlinedTextField(reminderText, { reminderText = it }, Modifier.fillMaxWidth(), label = { Text("Reminder note") }, placeholder = { Text("e.g. Vitamin tablet – 8:00 AM") })
                    Button(onClick = {
                        if (reminderText.isNotBlank()) {
                            reminders = reminders + reminderText.trim()
                            reminderText = ""
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Add reminder") }
                    if (reminders.isEmpty()) Text("No reminders added yet.")
                    reminders.forEachIndexed { index, item ->
                        Card {
                            Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(item, Modifier.weight(1f))
                                TextButton(onClick = { reminders = reminders.filterIndexed { i, _ -> i != index } }) { Text("Delete") }
                            }
                        }
                    }
                    Notice("These notes stay only in the current app session. Notifications and permanent encrypted storage are not implemented yet. Confirm your actual dose and schedule with your prescriber.")
                }
                else -> {
                    Text("Health language guide", style = MaterialTheme.typography.headlineSmall)
                    OutlinedTextField(glossaryQuery, { glossaryQuery = it }, Modifier.fillMaxWidth(), label = { Text("Find a medical term") }, singleLine = true)
                    val terms = listOf(
                        "Dose" to "मात्रा – the amount of a medicine taken at one time.",
                        "Side effect" to "दुष्प्रभाव – an unintended effect of a medicine.",
                        "Prescription" to "डॉक्टर की पर्ची – instructions from an authorised prescriber.",
                        "Generic name" to "जेनेरिक नाम – the standard name of an active medicine ingredient.",
                        "Expiry date" to "समाप्ति तिथि – the date after which a product should not be used."
                    )
                    terms.filter { glossaryQuery.isBlank() || it.first.contains(glossaryQuery, true) || it.second.contains(glossaryQuery, true) }
                        .forEach { (term, meaning) ->
                            Card { Column(Modifier.padding(14.dp)) { Text(term, fontWeight = FontWeight.Bold); Text(meaning) } }
                        }
                    Notice("Translations are simplified learning aids. For medical decisions, use the official product information in your country and ask a qualified professional.")
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("MedVerse MVP 0.1.0 · Built for learning and safer health conversations", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
    }
}

@Composable
private fun FeatureCard(title: String, description: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Navy)
            Text(description, color = Color.DarkGray)
        }
    }
}

@Composable
private fun Notice(message: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF2F7)), modifier = Modifier.fillMaxWidth()) {
        Text(message, Modifier.padding(14.dp), style = MaterialTheme.typography.bodySmall)
    }
}
