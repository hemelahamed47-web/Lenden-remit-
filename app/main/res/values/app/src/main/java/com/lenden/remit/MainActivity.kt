package com.lenden.remit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF102B50)
private val Teal = Color(0xFF168B83)
private val Pale = Color(0xFFF2F6FA)

data class CountryOption(val label: String, val code: String, val rateToBdt: Double, val fee: Double)
data class DemoTx(val ref: String, val recipient: String, val amountBdt: String, val status: String, val date: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Teal, secondary = Navy)) {
                LendenApp()
            }
        }
    }
}

@Composable
fun LendenApp() {
    val countries = listOf(
        CountryOption("🇲🇾  Malaysia · MYR", "MYR", 26.80, 5.0),
        CountryOption("🇸🇦  Saudi Arabia · SAR", "SAR", 31.90, 5.0),
        CountryOption("🇦🇪  UAE · AED", "AED", 32.60, 5.0),
        CountryOption("🇶🇦  Qatar · QAR", "QAR", 32.85, 5.0),
        CountryOption("🇴🇲  Oman · OMR", "OMR", 310.50, 1.0),
        CountryOption("🇰🇼  Kuwait · KWD", "KWD", 389.00, 1.0)
    )
    var selected by remember { mutableStateOf(countries.first()) }
    var page by remember { mutableStateOf("Home") }
    var amount by remember { mutableStateOf("100") }
    var recipientName by remember { mutableStateOf("") }
    var recipientPhone by remember { mutableStateOf("") }
    var payoutMethod by remember { mutableStateOf("bKash") }
    var trackRef by remember { mutableStateOf("LDN-2026-8841") }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val historyList = remember {
        mutableStateListOf(
            DemoTx("LDN-2026-8841", "Rahim Uddin (bKash)", "৳ 2,680.00", "Completed", "10 Dec 2026"),
            DemoTx("LDN-2026-7410", "Karim Mia (Islami Bank)", "৳ 15,950.00", "Completed", "02 Dec 2026")
        )
    }

    val mainTabs = listOf("Home", "Send", "History", "Profile")

    Scaffold(
        containerColor = Pale,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                mainTabs.forEach { item ->
                    NavigationBarItem(
                        selected = page == item,
                        onClick = {
                            statusMessage = null
                            page = item
                        },
                        icon = {
                            Text(
                                when (item) {
                                    "Home" -> "⌂"
                                    "Send" -> "➤"
                                    "History" -> "◷"
                                    else -> "◎"
                                },
                                fontSize = 20.sp
                            )
                        },
                        label = { Text(item) }
                    )
                }
            }
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            if (page !in mainTabs) {
                Row(
                    Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { page = "Home" }) {
                        Text("‹ Back", color = Teal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(page, color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }

            when (page) {
                "Home" -> HomeScreen(
                    countries = countries,
                    selected = selected,
                    onSelectCountry = { selected = it },
                    onNavigate = { page = it }
                )
                "Send" -> SendScreen(
                    selected = selected,
                    amount = amount,
                    onAmountChange = { amount = it },
                    recipientName = recipientName,
                    onRecipientNameChange = { recipientName = it },
                    recipientPhone = recipientPhone,
                    onRecipientPhoneChange = { recipientPhone = it },
                    payoutMethod = payoutMethod,
                    onPayoutChange = { payoutMethod = it },
                    statusMessage = statusMessage,
                    onSubmit = {
                        val num = amount.toDoubleOrNull() ?: 0.0
                        if (num > 0 && recipientName.isNotBlank()) {
                            val bdt = String.format("৳ %.2f", num * selected.rateToBdt)
                            val ref = "LDN-2026-${(1000..9999).random()}"
                            historyList.add(0, DemoTx(ref, "$recipientName ($payoutMethod)", bdt, "Demo Submitted", "Today"))
                            statusMessage = "Demo transfer submitted! Ref: $ref"
                        } else {
                            statusMessage = "Please enter valid amount and recipient name."
                        }
                    }
                )
                "History" -> HistoryScreen(historyList)
                "Profile" -> ProfileScreen(onNavigate = { page = it })
                "Add Money" -> InfoActionScreen(
                    title = "Local Bank Add Money",
                    description = "Select your local bank in ${selected.label} to top up your Lenden wallet (UI Demo).",
                    buttonText = "Simulate Bank Top-up",
                    onAction = { statusMessage = "Demo mode: Live bank deposit is not connected." },
                    statusMessage = statusMessage
                )
                "Payout" -> InfoActionScreen(
                    title = "Bangladesh Payout Channels",
                    description = "Supported channels:\n• Bank Transfer (BEFTN / NPSB)\n• bKash\n• Nagad\n• Rocket\n• Cash Pickup",
                    buttonText = "Go to Send Money",
                    onAction = { page = "Send" },
                    statusMessage = null
                )
                "Rate" -> RateCalculatorScreen(selected, amount) { amount = it }
                "Track" -> TrackScreen(trackRef, { trackRef = it }, historyList)
                "Security" -> InfoActionScreen(
                    title = "Verification & Security",
                    description = "• KYC Status: Demo Mode\n• 2FA / OTP: Enabled (UI)\n• PIN Lock: Active",
                    buttonText = "Run Security Check",
                    onAction = { statusMessage = "Device & session look good (Demo)." },
                    statusMessage = statusMessage
                )
                "Support" -> InfoActionScreen(
                    title = "Customer Support",
                    description = "Need help with a transfer?\nEmail: support@lenden-demo.example\nHours: 24/7 Live Chat (Demo)",
                    buttonText = "Request Callback",
                    onAction = { statusMessage = "Support ticket #4021 created (Demo)." },
                    statusMessage = statusMessage
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    countries: List<CountryOption>,
    selected: CountryOption,
    onSelectCountry: (CountryOption) -> Unit,
    onNavigate: (String) -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("LENDEN", color = Navy, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                    Text("REMIT · Send money home", color = Teal, fontSize = 12.sp)
                }
                Text("🔔", fontSize = 23.sp)
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(Navy, RoundedCornerShape(22.dp)).padding(20.dp)) {
                Text("WALLET BALANCE", color = Color(0xFFBFD3E8), fontSize = 12.sp)
                Text("৳ 0.00", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Text("Demo preview · Live wallet not connected", color = Color(0xFFBFD3E8), fontSize = 11.sp)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { onNavigate("Add Money") }, colors = ButtonDefaults.buttonColors(containerColor = Teal)) {
                        Text("＋ Add Money")
                    }
                    OutlinedButton(onClick = { onNavigate("Send") }, colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) {
                        Text("Send Money")
                    }
                }
            }
        }
        item { Text("Choose sending country", color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        item {
            Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(16.dp)).padding(12.dp)) {
                countries.forEach { c ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected == c, onClick = { onSelectCountry(c) })
                        Text(c.label, color = Navy)
                    }
                }
            }
        }
        item { Text("Services", color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                ServiceRow("🏦", "Local bank Add Money", "Supported banks in your sending country") { onNavigate("Add Money") }
                ServiceRow("🇧🇩", "Bangladesh payout", "Bank · bKash · Nagad · Rocket · Cash pickup") { onNavigate("Payout") }
                ServiceRow("💱", "Exchange rate & calculator", "See rate and fees before confirming") { onNavigate("Rate") }
                ServiceRow("🔎", "Track transfer", "Follow your transfer reference") { onNavigate("Track") }
                ServiceRow("🧾", "Transaction history & receipts", "View past transfer records") { onNavigate("History") }
                ServiceRow("🛡️", "Verification & security", "KYC · OTP · PIN · device security") { onNavigate("Security") }
                ServiceRow("💬", "Customer support", "Help, FAQs and complaints") { onNavigate("Support") }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(Color(0xFFE7F2F0), RoundedCornerShape(14.dp)).padding(14.dp)) {
                Text("Important", color = Navy, fontWeight = FontWeight.Bold)
                Text(
                    "This is an installable UI prototype. It does not accept deposits, hold funds, quote live exchange rates or transfer money. Live services require licensed partners, secure backend APIs and verified payment integrations.",
                    color = Navy,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun SendScreen(
    selected: CountryOption,
    amount: String,
    onAmountChange: (String) -> Unit,
    recipientName: String,
    onRecipientNameChange: (String) -> Unit,
    recipientPhone: String,
    onRecipientPhoneChange: (String) -> Unit,
    payoutMethod: String,
    onPayoutChange: (String) -> Unit,
    statusMessage: String?,
    onSubmit: () -> Unit
) {
    val num = amount.toDoubleOrNull() ?: 0.0
    val bdt = num * selected.rateToBdt
    LazyColumn(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Send Money (${selected.code} → BDT)", color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        item {
            OutlinedTextField(
                value = amount,
                onValueChange = onAmountChange,
                label = { Text("Amount in ${selected.code}") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Text("Demo Fee: ${selected.fee} ${selected.code}", color = Color.Gray, fontSize = 13.sp)
            Text("Estimated Recipient Gets: ৳ ${String.format("%.2f", bdt)}", color = Teal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        item {
            OutlinedTextField(value = recipientName, onValueChange = onRecipientNameChange, label = { Text("Recipient Full Name") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(value = recipientPhone, onValueChange = onRecipientPhoneChange, label = { Text("Account / Mobile Number") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("bKash", "Nagad", "Bank").forEach { m ->
                    FilterChip(selected = payoutMethod == m, onClick = { onPayoutChange(m) }, label = { Text(m) })
                }
            }
        }
        item {
            Button(onClick = onSubmit, colors = ButtonDefaults.buttonColors(containerColor = Teal), modifier = Modifier.fillMaxWidth()) {
                Text("Confirm Demo Transfer")
            }
        }
        if (statusMessage != null) {
            item { Text(statusMessage, color = Navy, fontWeight = FontWeight.SemiBold) }
        }
    }
}

@Composable
fun RateCalculatorScreen(selected: CountryOption, amount: String, onAmountChange: (String) -> Unit) {
    val num = amount.toDoubleOrNull() ?: 0.0
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Exchange Rate Calculator", color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("1 ${selected.code} = ৳ ${selected.rateToBdt} · Fee: ${selected.fee} ${selected.code} (Demo)", color = Teal, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = amount,
            onValueChange = onAmountChange,
            label = { Text("Enter ${selected.code}") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Text("Converted: ৳ ${String.format("%.2f", num * selected.rateToBdt)}", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun TrackScreen(trackRef: String, onRefChange: (String) -> Unit, history: List<DemoTx>) {
    val found = history.find { it.ref.equals(trackRef.trim(), ignoreCase = true) }
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Track Transfer", color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = trackRef, onValueChange = onRefChange, label = { Text("Reference Number") }, modifier = Modifier.fillMaxWidth())
        if (found != null) {
            Surface(color = Color.White, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(found.ref, color = Navy, fontWeight = FontWeight.Bold)
                    Text("Recipient: ${found.recipient}")
                    Text("Amount: ${found.amountBdt}")
                    Text("Status: ${found.status}", color = Teal, fontWeight = FontWeight.SemiBold)
                }
            }
        } else {
            Text("No demo record found for this reference.", color = Color.Gray)
        }
    }
}

@Composable
fun HistoryScreen(history: List<DemoTx>) {
    LazyColumn(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Transaction History", color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        items(history) { tx ->
            Surface(color = Color.White, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(tx.recipient, color = Navy, fontWeight = FontWeight.Bold)
                        Text("${tx.ref} · ${tx.date}", color = Color.Gray, fontSize = 12.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(tx.amountBdt, color = Navy, fontWeight = FontWeight.Bold)
                        Text(tx.status, color = Teal, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(onNavigate: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Profile & Settings", color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        ServiceRow("🛡️", "Security & KYC", "Manage PIN and verification") { onNavigate("Security") }
        ServiceRow("💬", "Help & Support", "Contact customer care") { onNavigate("Support") }
    }
}

@Composable
fun InfoActionScreen(title: String, description: String, buttonText: String, onAction: () -> Unit, statusMessage: String?) {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(title, color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(description, color = Navy, fontSize = 14.sp)
        Button(onClick = onAction, colors = ButtonDefaults.buttonColors(containerColor = Teal)) {
            Text(buttonText)
        }
        if (statusMessage != null) {
            Text(statusMessage, color = Teal, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun ServiceRow(icon: String, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(onClick = onClick, color = Color.White, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 24.sp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Navy, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Color.Gray, fontSize = 11.sp)
            }
            Text("›", color = Teal, fontSize = 24.sp)
        }
    }
}
