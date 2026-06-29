package com.example.ui

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BankTransaction
import com.example.data.BankStatement
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatementScreen(
    viewModel: StatementViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val savedStatements by viewModel.savedStatements.collectAsStateWithLifecycle()
    val editingId by viewModel.editingId.collectAsStateWithLifecycle()
    val statementLabel by viewModel.statementLabel.collectAsStateWithLifecycle()
    val bankName by viewModel.bankName.collectAsStateWithLifecycle()
    val bankAddress by viewModel.bankAddress.collectAsStateWithLifecycle()
    val bankLogoType by viewModel.bankLogoType.collectAsStateWithLifecycle()
    val templateStyle by viewModel.templateStyle.collectAsStateWithLifecycle()
    val holderName by viewModel.holderName.collectAsStateWithLifecycle()
    val accountNumber by viewModel.accountNumber.collectAsStateWithLifecycle()
    val routingOrIfsc by viewModel.routingNumberOrIfsc.collectAsStateWithLifecycle()
    val holderAddress by viewModel.holderAddress.collectAsStateWithLifecycle()
    val startDate by viewModel.statementStartDate.collectAsStateWithLifecycle()
    val endDate by viewModel.statementEndDate.collectAsStateWithLifecycle()
    val startingBalance by viewModel.startingBalance.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    
    val currencyCode by viewModel.currencyCode.collectAsStateWithLifecycle()
    val currencySymbol by viewModel.currencySymbol.collectAsStateWithLifecycle()
    val salaryCompany by viewModel.salaryCompany.collectAsStateWithLifecycle()
    val salaryAmount by viewModel.salaryAmount.collectAsStateWithLifecycle()
    val salaryDate by viewModel.salaryDate.collectAsStateWithLifecycle()
    
    val depositsTotal by viewModel.depositsTotal.collectAsStateWithLifecycle()
    val withdrawalsTotal by viewModel.withdrawalsTotal.collectAsStateWithLifecycle()
    val endingBalance by viewModel.endingBalance.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(0) } // 0 = Customize, 1 = Preview & Export
    var showSavedDrawer by remember { mutableStateOf(false) }
    var showAddTxDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = "App Icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Column {
                            Text(
                                text = "Statement Studio",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = "Pro Statement Builder",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showSavedDrawer = !showSavedDrawer },
                        modifier = Modifier.testTag("saved_list_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Saved Statements History",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = {
                            viewModel.createNewStatement()
                            activeTab = 0
                        },
                        modifier = Modifier.testTag("new_statement_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "New Statement"
                        )
                    }
                    Button(
                        onClick = {
                            viewModel.saveCurrentStatement()
                        },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("save_statement_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Save",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
                )
            )
        },
        bottomBar = {
            // High-fidelity print preview trigger directly under the view
            if (activeTab == 1) {
                Surface(
                    tonalElevation = 8.dp,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Ending Balance",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${currencySymbol}${String.format("%.2f", endingBalance)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Button(
                            onClick = {
                                viewModel.saveCurrentStatement()
                                val html = viewModel.getHtmlRepresentation()
                                StatementPrinter.print(context, html, "Statement_${accountNumber}")
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("export_pdf_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Export"
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Export PDF / Print", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Tab Headers
                TabRow(
                    selectedTabIndex = activeTab,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Customize", fontWeight = FontWeight.Bold)
                            }
                        },
                        modifier = Modifier.testTag("tab_customize")
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("PDF Preview", fontWeight = FontWeight.Bold)
                            }
                        },
                        modifier = Modifier.testTag("tab_preview")
                    )
                }

                if (activeTab == 0) {
                    // Customizer Interface
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        // Header label card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFEADDFF)
                            )
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Statement Descriptor",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF21005D)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFFD0BCFF), RoundedCornerShape(50))
                                            .padding(horizontal = 10.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "$templateStyle Format",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF21005D)
                                        )
                                    }
                                }
                                Text(
                                    text = if (statementLabel.isNotBlank()) statementLabel else "Business Standard",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF21005D),
                                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                                )
                                OutlinedTextField(
                                    value = statementLabel,
                                    onValueChange = { viewModel.updateLabel(it) },
                                    label = { Text("Statement Display Name (e.g., My HDFC Statement)") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("statement_label_input"),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF6750A4),
                                        focusedLabelColor = Color(0xFF6750A4),
                                        unfocusedBorderColor = Color(0xFF79747E)
                                    )
                                )
                            }
                        }

                        // Bank details Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccountBalance,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Bank Information",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "Select Proper Bank Template:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(bottom = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        "State Bank of India (SBI)",
                                        "HDFC Bank",
                                        "ICICI Bank",
                                        "Axis Bank",
                                        "Punjab National Bank",
                                        "Bank of Baroda",
                                        "Kotak Mahindra Bank",
                                        "Apex National Bank (USD)"
                                    ).forEach { bank ->
                                        val isSelected = bankName.contains(bank.substringBefore(" (").substringBefore(" Bank"))
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { viewModel.selectBankPreset(bank) },
                                            label = { Text(bank, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                                        )
                                    }
                                }
                                
                                OutlinedTextField(
                                    value = bankName,
                                    onValueChange = { viewModel.updateBankName(it) },
                                    label = { Text("Bank Name") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                        .testTag("bank_name_input"),
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = bankAddress,
                                    onValueChange = { viewModel.updateBankAddress(it) },
                                    label = { Text("Bank Headquarters Address") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp),
                                    singleLine = true
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Style Template", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(bottom = 4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            listOf("Classic", "Modern", "Luxury").forEach { style ->
                                                val isSelected = templateStyle == style
                                                FilterChip(
                                                    selected = isSelected,
                                                    onClick = { viewModel.updateTemplateStyle(style) },
                                                    label = { Text(style, fontSize = 11.sp) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Logo Icon", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(bottom = 4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            listOf("Apex" to "✴", "Global" to "🌐", "Pinnacle" to "▲", "Std" to "🏦").forEach { logoPair ->
                                                val isSelected = bankLogoType == logoPair.first
                                                FilterChip(
                                                    selected = isSelected,
                                                    onClick = { viewModel.updateBankLogoType(logoPair.first) },
                                                    label = { Text(logoPair.second, fontSize = 14.sp) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Holder Info Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Account Holder Information",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))

                                OutlinedTextField(
                                    value = holderName,
                                    onValueChange = { viewModel.updateHolderName(it) },
                                    label = { Text("Account Holder Name") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                        .testTag("holder_name_input"),
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = holderAddress,
                                    onValueChange = { viewModel.updateHolderAddress(it) },
                                    label = { Text("Holder Mailing Address") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp),
                                    singleLine = true
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedTextField(
                                        value = accountNumber,
                                        onValueChange = { viewModel.updateAccountNumber(it) },
                                        label = { Text("Account Number") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("account_number_input"),
                                        singleLine = true
                                    )

                                    OutlinedTextField(
                                        value = routingOrIfsc,
                                        onValueChange = { viewModel.updateRoutingOrIfsc(it) },
                                        label = { Text("Routing No / IFSC") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                }
                            }
                        }

                        // Dates and balance
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Period & Starting Balance",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedTextField(
                                        value = startDate,
                                        onValueChange = { viewModel.updateStartDate(it) },
                                        label = { Text("Start Date") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )

                                    OutlinedTextField(
                                        value = endDate,
                                        onValueChange = { viewModel.updateEndDate(it) },
                                        label = { Text("End Date") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = startingBalance.toString(),
                                    onValueChange = { 
                                        val amt = it.toDoubleOrNull() ?: 0.0
                                        viewModel.updateStartingBalance(amt)
                                    },
                                    label = { Text("Starting Balance ($currencySymbol)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                            }
                        }

                        // Salary & Income Settings Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Salary & Income Settings",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Configure monthly salary deposits. Easily generate a 50,000 INR/USD transaction from your designated employer company.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                OutlinedTextField(
                                    value = salaryCompany,
                                    onValueChange = { viewModel.updateSalaryCompany(it) },
                                    label = { Text("Employer / Company Name") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                        .testTag("salary_company_input"),
                                    singleLine = true
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedTextField(
                                        value = salaryAmount.toString(),
                                        onValueChange = { 
                                            val amt = it.toDoubleOrNull() ?: 0.0
                                            viewModel.updateSalaryAmount(amt)
                                        },
                                        label = { Text("Monthly Salary ($currencySymbol)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier.weight(1.3f).testTag("salary_amount_input"),
                                        singleLine = true
                                    )

                                    OutlinedTextField(
                                        value = salaryDate,
                                        onValueChange = { viewModel.updateSalaryDate(it) },
                                        label = { Text("Credit Date") },
                                        modifier = Modifier.weight(0.7f).testTag("salary_date_input"),
                                        singleLine = true
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = { viewModel.applySalaryTransaction() },
                                    modifier = Modifier.fillMaxWidth().testTag("apply_salary_btn"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Add Monthly Salary Transaction (${currencySymbol}${String.format("%.2f", salaryAmount)})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }

                        // Transactions manager Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 24.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.History,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Transactions (${transactions.size})",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    
                                    Button(
                                        onClick = { showAddTxDialog = true },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp).testTag("add_transaction_btn")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Add", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                // Quick Generator Presets
                                Text(
                                    text = "Populate Quick Template Presets:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "Salaried" to "👔 Salaried",
                                        "Freelance" to "💻 Freelancer",
                                        "Student" to "🎓 Student",
                                        "Business" to "📈 Business"
                                    ).forEach { pair ->
                                        OutlinedButton(
                                            onClick = { viewModel.loadPresetTemplate(pair.first) },
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text(pair.second, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                
                                // Procedural Simulator Button
                                Button(
                                    onClick = { viewModel.generateRandomTransaction() },
                                    modifier = Modifier.fillMaxWidth().testTag("simulate_random_tx_btn"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = MaterialTheme.colorScheme.onSecondary
                                    )
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Simulate Random Transaction", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                if (transactions.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                imageVector = Icons.Default.Info,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                                modifier = Modifier.size(40.dp)
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = "No transactions. Add or generate some!",
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 400.dp)
                                            .verticalScroll(rememberScrollState())
                                    ) {
                                        transactions.forEach { tx ->
                                            OutlinedCard(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 8.dp),
                                                colors = CardDefaults.outlinedCardColors(
                                                    containerColor = if (tx.isDeposit) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .padding(12.dp)
                                                        .fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = tx.description,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.sp,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Row(
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                            modifier = Modifier.padding(top = 2.dp)
                                                        ) {
                                                            Text(tx.date, fontSize = 10.sp, color = Color.Gray)
                                                            Text(
                                                                text = if (tx.isDeposit) "Credit" else "Debit",
                                                                fontSize = 10.sp,
                                                                color = if (tx.isDeposit) Color(0xFF2E7D32) else Color(0xFFC62828),
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                    }
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(
                                                            text = "${if (tx.isDeposit) "+" else "-"}${currencySymbol}${String.format("%.2f", tx.amount)}",
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.sp,
                                                            color = if (tx.isDeposit) Color(0xFF2E7D32) else Color(0xFFC62828)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        IconButton(
                                                            onClick = { viewModel.removeTransaction(tx.id) },
                                                            modifier = Modifier.size(28.dp).testTag("delete_tx_${tx.id}")
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Delete,
                                                                contentDescription = "Delete Transaction",
                                                                tint = MaterialTheme.colorScheme.error,
                                                                modifier = Modifier.size(16.dp)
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
                    }
                } else {
                    // Visual Statement Paper Preview
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .background(Color(0xFFEAEEF2))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Live Simulated Paper Preview",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Paper Sheet simulation Card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(8.dp, RoundedCornerShape(2.dp))
                                .background(Color.White)
                                .border(1.dp, Color(0xFFD1D5DB))
                                .padding(20.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                // Paper header
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        val logo = when (bankLogoType) {
                                            "Apex" -> "✴"
                                            "Global" -> "🌐"
                                            "Pinnacle" -> "▲"
                                            else -> "🏦"
                                        }
                                        Text(
                                            text = "$logo $bankName",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 20.sp,
                                            color = Color(0xFF1E293B),
                                            fontFamily = if (templateStyle == "Luxury") FontFamily.Serif else FontFamily.Default
                                        )
                                        Text(
                                            text = bankAddress,
                                            fontSize = 11.sp,
                                            color = Color.Gray,
                                            lineHeight = 13.sp
                                        )
                                    }
                                    
                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "ACCOUNT STATEMENT",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = Color(0xFF0F172A),
                                            letterSpacing = 1.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Period: $startDate to $endDate", fontSize = 10.sp, color = Color.Gray)
                                        Text("Routing / IFSC: $routingOrIfsc", fontSize = 10.sp, color = Color.Gray)
                                    }
                                }

                                Divider(
                                    modifier = Modifier.padding(vertical = 16.dp),
                                    color = if (templateStyle == "Luxury") Color(0xFFC5A880) else Color(0xFFE2E8F0),
                                    thickness = if (templateStyle == "Luxury") 2.dp else 1.dp
                                )

                                // Address block split row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("ACCOUNT HOLDER", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray, letterSpacing = 0.5.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(holderName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E293B))
                                        Text(holderAddress, fontSize = 11.sp, color = Color(0xFF475569), lineHeight = 13.sp)
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Text("ACCOUNT DETAILS", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray, letterSpacing = 0.5.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Account Number: $accountNumber", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF1E293B))
                                        Text("Currency: $currencyCode ($currencySymbol)", fontSize = 11.sp, color = Color(0xFF475569))
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                // Dynamic Summary layout matching selected Template Style
                                if (templateStyle == "Luxury") {
                                    // Luxury style double-border summary box
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, Color(0xFFC5A880))
                                            .padding(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceAround
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("STARTING", fontSize = 8.sp, color = Color.Gray, letterSpacing = 1.sp)
                                                Text("${currencySymbol}${String.format("%.2f", startingBalance)}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E293B))
                                            }
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("DEPOSITS", fontSize = 8.sp, color = Color.Gray, letterSpacing = 1.sp)
                                                Text("${currencySymbol}${String.format("%.2f", depositsTotal)}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF10B981))
                                            }
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("WITHDRAWALS", fontSize = 8.sp, color = Color.Gray, letterSpacing = 1.sp)
                                                Text("${currencySymbol}${String.format("%.2f", withdrawalsTotal)}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFF43F5E))
                                            }
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("ENDING BAL", fontSize = 8.sp, color = Color(0xFFC5A880), letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                                                Text("${currencySymbol}${String.format("%.2f", endingBalance)}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFFC5A880))
                                            }
                                        }
                                    }
                                } else if (templateStyle == "Modern") {
                                    // Modern slate pill summary box
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFF0F172A), RoundedCornerShape(8.dp))
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("STARTING BAL", fontSize = 9.sp, color = Color(0xFF94A3B8), letterSpacing = 0.5.sp)
                                            Text("${currencySymbol}${String.format("%.2f", startingBalance)}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                                        }
                                        Column {
                                            Text("DEPOSITS (+)", fontSize = 9.sp, color = Color(0xFF94A3B8), letterSpacing = 0.5.sp)
                                            Text("${currencySymbol}${String.format("%.2f", depositsTotal)}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF34D399))
                                        }
                                        Column {
                                            Text("WITHDRAWALS (-)", fontSize = 9.sp, color = Color(0xFF94A3B8), letterSpacing = 0.5.sp)
                                            Text("${currencySymbol}${String.format("%.2f", withdrawalsTotal)}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFFF87171))
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("ENDING BALANCE", fontSize = 9.sp, color = Color(0xFF38BDF8), letterSpacing = 0.5.sp, fontWeight = FontWeight.Bold)
                                            Text("${currencySymbol}${String.format("%.2f", endingBalance)}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Color(0xFF38BDF8))
                                        }
                                    }
                                } else {
                                    // Classic simple box outline
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, Color(0xFFCBD5E1))
                                            .background(Color(0xFFF8FAFC))
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                            Text("STARTING BALANCE", fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text("${currencySymbol}${String.format("%.2f", startingBalance)}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Black)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                            Text("TOTAL DEPOSITS", fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text("${currencySymbol}${String.format("%.2f", depositsTotal)}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF166534))
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                            Text("TOTAL WITHDRAWALS", fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text("${currencySymbol}${String.format("%.2f", withdrawalsTotal)}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF991B1B))
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                            Text("ENDING BALANCE", fontSize = 8.sp, color = Color(0xFF1E3A8A), fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text("${currencySymbol}${String.format("%.2f", endingBalance)}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E3A8A))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (templateStyle == "Classic") Color(0xFF1E3A8A) else Color(0xFFF1F5F9))
                                        .padding(horizontal = 8.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    val headerTextColor = if (templateStyle == "Classic") Color.White else Color(0xFF475569)
                                    Text("DATE", fontWeight = FontWeight.Bold, fontSize = 9.sp, color = headerTextColor, modifier = Modifier.weight(1.2f))
                                    Text("DESCRIPTION", fontWeight = FontWeight.Bold, fontSize = 9.sp, color = headerTextColor, modifier = Modifier.weight(3.3f))
                                    Text("DEBIT (WD)", fontWeight = FontWeight.Bold, fontSize = 9.sp, color = headerTextColor, textAlign = TextAlign.End, modifier = Modifier.weight(1.7f))
                                    Text("CREDIT (DEP)", fontWeight = FontWeight.Bold, fontSize = 9.sp, color = headerTextColor, textAlign = TextAlign.End, modifier = Modifier.weight(1.7f))
                                    Text("BALANCE", fontWeight = FontWeight.Bold, fontSize = 9.sp, color = headerTextColor, textAlign = TextAlign.End, modifier = Modifier.weight(2.1f))
                                }

                                // Transaction list in Paper
                                if (transactions.isEmpty()) {
                                    Text(
                                        text = "No transaction entries on record for this period.",
                                        fontSize = 11.sp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 16.dp),
                                        textAlign = TextAlign.Center,
                                        color = Color.Gray
                                    )
                                } else {
                                    var runningBal = startingBalance
                                    transactions.forEach { tx ->
                                        if (tx.isDeposit) {
                                            runningBal += tx.amount
                                        } else {
                                            runningBal -= tx.amount
                                        }
                                        val debitStr = if (!tx.isDeposit) "${currencySymbol}${String.format("%.2f", tx.amount)}" else ""
                                        val creditStr = if (tx.isDeposit) "${currencySymbol}${String.format("%.2f", tx.amount)}" else ""
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 8.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(tx.date, fontSize = 10.sp, color = Color.Black, modifier = Modifier.weight(1.2f))
                                            Text(tx.description, fontSize = 10.sp, color = Color.Black, modifier = Modifier.weight(3.3f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(debitStr, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFB91C1C), textAlign = TextAlign.End, modifier = Modifier.weight(1.7f))
                                            Text(creditStr, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF15803D), textAlign = TextAlign.End, modifier = Modifier.weight(1.7f))
                                            Text(
                                                text = "${currencySymbol}${String.format("%.2f", runningBal)}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                color = Color.Black,
                                                textAlign = TextAlign.End,
                                                modifier = Modifier.weight(2.1f)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(40.dp))
                                
                                // Disclaimer stamp
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Divider(color = Color(0xFFE2E8F0))
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Disclaimer: This is a novelty account document simulation created inside Statement Studio app for visual demonstration, bookkeeping templates, or joke/prank purposes. Not an official financial document.",
                                        fontSize = 8.sp,
                                        color = Color.LightGray,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 10.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Slide out bottom drawer or floating list for SAVED STATEMENTS
            AnimatedVisibility(
                visible = showSavedDrawer,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable { showSavedDrawer = false }
                ) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth(0.85f)
                            .fillMaxHeight(0.7f)
                            .clickable(enabled = false) {},
                        shape = RoundedCornerShape(16.dp),
                        tonalElevation = 8.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Saved Statements History",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                IconButton(onClick = { showSavedDrawer = false }) {
                                    Icon(Icons.Default.Close, contentDescription = "Close Saved Statements")
                                }
                            }
                            
                            Divider()
                            
                            if (savedStatements.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No saved statements. Create and save one first!")
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(savedStatements) { item ->
                                        val totalCred = item.getTransactions().filter { it.isDeposit }.sumOf { it.amount }
                                        val totalDeb = item.getTransactions().filter { !it.isDeposit }.sumOf { it.amount }
                                        val finalBal = item.startingBalance + totalCred - totalDeb
                                        
                                        OutlinedCard(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    viewModel.selectStatement(item)
                                                    showSavedDrawer = false
                                                }
                                                .testTag("saved_item_${item.id}"),
                                            colors = CardDefaults.outlinedCardColors(
                                                containerColor = if (editingId == item.id) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(item.statementLabel, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                    Text("Bank: ${item.bankName}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text("Account: ${item.accountNumber}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text("Bal: $${String.format("%.2f", finalBal)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                }
                                                IconButton(
                                                    onClick = { viewModel.deleteStatement(item.id) },
                                                    modifier = Modifier.testTag("delete_saved_${item.id}")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Delete Saved Statement",
                                                        tint = MaterialTheme.colorScheme.error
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
            }

            // ADD TRANSACTION DIALOG
            if (showAddTxDialog) {
                var txDesc by remember { mutableStateOf("") }
                var txAmt by remember { mutableStateOf("") }
                var txIsDeposit by remember { mutableStateOf(false) }
                var txDate by remember { mutableStateOf("2026-06-15") }

                AlertDialog(
                    onDismissRequest = { showAddTxDialog = false },
                    title = { Text("Add Transaction Entry", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = !txIsDeposit,
                                    onClick = { txIsDeposit = false },
                                    label = { Text("Debit (Withdrawal)") },
                                    modifier = Modifier.weight(1f).testTag("tx_debit_chip")
                                )
                                FilterChip(
                                    selected = txIsDeposit,
                                    onClick = { txIsDeposit = true },
                                    label = { Text("Credit (Deposit)") },
                                    modifier = Modifier.weight(1f).testTag("tx_credit_chip")
                                )
                            }

                            OutlinedTextField(
                                value = txDesc,
                                onValueChange = { txDesc = it },
                                label = { Text("Description / Payee") },
                                modifier = Modifier.fillMaxWidth().testTag("tx_desc_input"),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = txAmt,
                                onValueChange = { txAmt = it },
                                label = { Text("Amount ($)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth().testTag("tx_amt_input"),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = txDate,
                                onValueChange = { txDate = it },
                                label = { Text("Transaction Date (YYYY-MM-DD)") },
                                modifier = Modifier.fillMaxWidth().testTag("tx_date_input"),
                                singleLine = true
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val amt = txAmt.toDoubleOrNull() ?: 0.0
                                if (txDesc.isNotBlank() && amt > 0) {
                                    viewModel.addTransaction(
                                        BankTransaction(
                                            id = UUID.randomUUID().toString(),
                                            date = txDate,
                                            description = txDesc,
                                            amount = amt,
                                            isDeposit = txIsDeposit
                                        )
                                    )
                                    showAddTxDialog = false
                                }
                            },
                            modifier = Modifier.testTag("tx_confirm_btn")
                        ) {
                            Text("Add")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAddTxDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}

// Separate print helper Object
object StatementPrinter {
    fun print(context: Context, htmlString: String, jobName: String = "BankStatement") {
        val webView = android.webkit.WebView(context)
        webView.webViewClient = object : android.webkit.WebViewClient() {
            override fun onPageFinished(view: android.webkit.WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as android.print.PrintManager
                val printAdapter = webView.createPrintDocumentAdapter(jobName)
                printManager.print(
                    jobName,
                    printAdapter,
                    android.print.PrintAttributes.Builder().build()
                )
            }
        }
        webView.loadDataWithBaseURL(null, htmlString, "text/html", "utf-8", null)
    }
}
