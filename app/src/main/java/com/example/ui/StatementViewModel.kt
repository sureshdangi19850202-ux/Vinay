package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BankStatement
import com.example.data.BankTransaction
import com.example.data.StatementRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

class StatementViewModel(private val repository: StatementRepository) : ViewModel() {

    val savedStatements: StateFlow<List<BankStatement>> = repository.allStatements
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current editing form state
    private val _editingId = MutableStateFlow<Long?>(null)
    val editingId = _editingId.asStateFlow()

    private val _statementLabel = MutableStateFlow("My Bank Statement")
    val statementLabel = _statementLabel.asStateFlow()

    private val _bankName = MutableStateFlow("Apex National Bank")
    val bankName = _bankName.asStateFlow()

    private val _bankAddress = MutableStateFlow("100 Financial Way, New York, NY 10005")
    val bankAddress = _bankAddress.asStateFlow()

    private val _bankLogoType = MutableStateFlow("Apex") // Apex, Global, Pinnacle, Standard
    val bankLogoType = _bankLogoType.asStateFlow()

    private val _templateStyle = MutableStateFlow("Classic") // Classic, Modern, Luxury
    val templateStyle = _templateStyle.asStateFlow()

    private val _holderName = MutableStateFlow("John Doe")
    val holderName = _holderName.asStateFlow()

    private val _accountNumber = MutableStateFlow("30948572910")
    val accountNumber = _accountNumber.asStateFlow()

    private val _routingNumberOrIfsc = MutableStateFlow("APEX000921")
    val routingNumberOrIfsc = _routingNumberOrIfsc.asStateFlow()

    private val _holderAddress = MutableStateFlow("456 Maple Avenue, Apt 2B, Brooklyn, NY 11201")
    val holderAddress = _holderAddress.asStateFlow()

    private val _statementStartDate = MutableStateFlow("2026-06-01")
    val statementStartDate = _statementStartDate.asStateFlow()

    private val _statementEndDate = MutableStateFlow("2026-06-30")
    val statementEndDate = _statementEndDate.asStateFlow()

    private val _startingBalance = MutableStateFlow(2500.00)
    val startingBalance = _startingBalance.asStateFlow()

    private val _transactions = MutableStateFlow<List<BankTransaction>>(emptyList())
    val transactions = _transactions.asStateFlow()

    private val _currencyCode = MutableStateFlow("INR")
    val currencyCode = _currencyCode.asStateFlow()

    private val _currencySymbol = MutableStateFlow("₹")
    val currencySymbol = _currencySymbol.asStateFlow()

    private val _salaryCompany = MutableStateFlow("TCS Ltd")
    val salaryCompany = _salaryCompany.asStateFlow()

    private val _salaryAmount = MutableStateFlow(50000.0)
    val salaryAmount = _salaryAmount.asStateFlow()

    private val _salaryDate = MutableStateFlow("2026-06-01")
    val salaryDate = _salaryDate.asStateFlow()

    // Calculated balances
    val depositsTotal: StateFlow<Double> = _transactions
        .combine(_startingBalance) { txList, _ ->
            txList.filter { it.isDeposit }.sumOf { it.amount }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val withdrawalsTotal: StateFlow<Double> = _transactions
        .combine(_startingBalance) { txList, _ ->
            txList.filter { !it.isDeposit }.sumOf { it.amount }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val endingBalance: StateFlow<Double> = combine(_startingBalance, depositsTotal, withdrawalsTotal) { start, deposits, withdrawals ->
        start + deposits - withdrawals
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    init {
        // Initialize with default sample transactions
        loadPresetTemplate("Salaried")
    }

    fun updateLabel(value: String) { _statementLabel.value = value }
    fun updateBankName(value: String) { _bankName.value = value }
    fun updateBankAddress(value: String) { _bankAddress.value = value }
    fun updateBankLogoType(value: String) { _bankLogoType.value = value }
    fun updateTemplateStyle(value: String) { _templateStyle.value = value }
    fun updateHolderName(value: String) { _holderName.value = value }
    fun updateAccountNumber(value: String) { _accountNumber.value = value }
    fun updateRoutingOrIfsc(value: String) { _routingNumberOrIfsc.value = value }
    fun updateHolderAddress(value: String) { _holderAddress.value = value }
    fun updateStartDate(value: String) { _statementStartDate.value = value }
    fun updateEndDate(value: String) { _statementEndDate.value = value }
    fun updateStartingBalance(value: Double) { _startingBalance.value = value }

    fun updateCurrencyCode(value: String) { _currencyCode.value = value }
    fun updateCurrencySymbol(value: String) { _currencySymbol.value = value }
    fun updateSalaryCompany(value: String) { _salaryCompany.value = value }
    fun updateSalaryAmount(value: Double) { _salaryAmount.value = value }
    fun updateSalaryDate(value: String) { _salaryDate.value = value }

    fun applySalaryTransaction() {
        val tx = BankTransaction(
            id = UUID.randomUUID().toString(),
            date = _salaryDate.value,
            description = "Salary Credit - ${_salaryCompany.value}",
            amount = _salaryAmount.value,
            isDeposit = true
        )
        addTransaction(tx)
    }

    fun selectBankPreset(presetName: String) {
        when (presetName) {
            "State Bank of India (SBI)" -> {
                _bankName.value = "State Bank of India"
                _bankAddress.value = "State Bank Bhavan, Madame Cama Road, Nariman Point, Mumbai, Maharashtra 400021"
                _routingNumberOrIfsc.value = "SBIN0000301"
                _bankLogoType.value = "Global" // Represented by 🌐
                _currencyCode.value = "INR"
                _currencySymbol.value = "₹"
            }
            "HDFC Bank" -> {
                _bankName.value = "HDFC Bank Limited"
                _bankAddress.value = "HDFC Bank House, Senapati Bapat Marg, Lower Parel, Mumbai, Maharashtra 400013"
                _routingNumberOrIfsc.value = "HDFC0000060"
                _bankLogoType.value = "Pinnacle" // Represented by ▲
                _currencyCode.value = "INR"
                _currencySymbol.value = "₹"
            }
            "ICICI Bank" -> {
                _bankName.value = "ICICI Bank Limited"
                _bankAddress.value = "ICICI Bank Towers, Bandra Kurla Complex, Mumbai, Maharashtra 400051"
                _routingNumberOrIfsc.value = "ICIC0000004"
                _bankLogoType.value = "Apex" // Represented by ✴
                _currencyCode.value = "INR"
                _currencySymbol.value = "₹"
            }
            "Axis Bank" -> {
                _bankName.value = "Axis Bank Limited"
                _bankAddress.value = "Axis House, Bombay Dyeing Compound, Pandurang Budhkar Marg, Worli, Mumbai 400025"
                _routingNumberOrIfsc.value = "UTIB0000004"
                _bankLogoType.value = "Pinnacle"
                _currencyCode.value = "INR"
                _currencySymbol.value = "₹"
            }
            "Punjab National Bank" -> {
                _bankName.value = "Punjab National Bank"
                _bankAddress.value = "Plot No 4, Sector 10, Dwarka, New Delhi 110075"
                _routingNumberOrIfsc.value = "PUNB0012400"
                _bankLogoType.value = "Standard" // Represented by 🏦
                _currencyCode.value = "INR"
                _currencySymbol.value = "₹"
            }
            "Bank of Baroda" -> {
                _bankName.value = "Bank of Baroda"
                _bankAddress.value = "Baroda Corporate Centre, C-26, G-Block, Bandra Kurla Complex, Mumbai 400051"
                _routingNumberOrIfsc.value = "BARB0BCCMUM"
                _bankLogoType.value = "Apex"
                _currencyCode.value = "INR"
                _currencySymbol.value = "₹"
            }
            "Kotak Mahindra Bank" -> {
                _bankName.value = "Kotak Mahindra Bank Limited"
                _bankAddress.value = "27 BKC, C 27, G Block, Bandra Kurla Complex, Bandra East, Mumbai 400051"
                _routingNumberOrIfsc.value = "KKBK0000921"
                _bankLogoType.value = "Global"
                _currencyCode.value = "INR"
                _currencySymbol.value = "₹"
            }
            "Apex National Bank (USD)" -> {
                _bankName.value = "Apex National Bank"
                _bankAddress.value = "100 Financial Way, New York, NY 10005"
                _routingNumberOrIfsc.value = "APEX000921"
                _bankLogoType.value = "Apex"
                _currencyCode.value = "USD"
                _currencySymbol.value = "$"
            }
        }
    }

    fun addTransaction(tx: BankTransaction) {
        _transactions.value = (_transactions.value + tx).sortedBy { it.date }
    }

    fun removeTransaction(id: String) {
        _transactions.value = _transactions.value.filter { it.id != id }
    }

    fun clearAllTransactions() {
        _transactions.value = emptyList()
    }

    fun loadPresetTemplate(preset: String) {
        when (preset) {
            "Salaried" -> {
                _startingBalance.value = 2450.00
                _transactions.value = listOf(
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-01", "Corp Payroll Salary Direct Deposit", 4200.00, true),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-02", "Metropolitan Rent Payment", 1250.00, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-04", "Edison Power & Electric Co", 145.20, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-06", "Whole Foods Market Grocery", 188.50, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-10", "Starbucks Coffee #382", 7.80, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-12", "ATM Cash Withdrawal - Chase", 200.00, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-14", "Refund - Amazon Services", 45.90, true),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-15", "Netflix Streaming Subscription", 15.99, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-20", "Target Superstore NYC", 82.40, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-25", "Dining Out - Bella Italia", 112.00, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-28", "Interest Payment Accrued", 3.25, true)
                )
            }
            "Freelance" -> {
                _startingBalance.value = 5800.00
                _transactions.value = listOf(
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-03", "Upwork Escrow Milestone Release", 1850.00, true),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-05", "Adobe Creative Cloud Billing", 54.99, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-08", "Google Cloud Platform Console", 112.30, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-10", "DigitalOcean Cloud Droplets", 28.00, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-12", "Fiverr Int. Client Transfer", 750.00, true),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-15", "Apple Store - MacBook Pro Upgrade", 1999.00, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-18", "Local Workspace Coworking Space", 150.00, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-22", "Toptal Client Retainer Fee", 3200.00, true),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-26", "Uber Ride - Business Airport Trip", 42.50, false)
                )
            }
            "Student" -> {
                _startingBalance.value = 185.00
                _transactions.value = listOf(
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-01", "Monthly Transfer from Parents", 600.00, true),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-03", "Campus Bookstore Textbooks", 110.40, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-06", "University Cafeteria Dinner", 14.50, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-10", "Subway Sandwiches #192", 11.20, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-12", "Tutor Payment - Math Calculus", 90.00, true),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-15", "Spotify Premium Student", 5.99, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-18", "Cinema Multiplex Movie Ticket", 16.50, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-22", "Vending Machine Drink", 2.50, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-25", "Late Night Diner Pizza with Friends", 24.00, false)
                )
            }
            "Business" -> {
                _startingBalance.value = 15400.00
                _transactions.value = listOf(
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-02", "Shopify Store Daily Payout", 3450.00, true),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-05", "Inventory Supplier - Bulk Order", 5800.00, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-08", "Stripe Merchant Deposit", 4890.00, true),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-10", "FedEx Express Shipping Label Fees", 430.20, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-12", "Facebook Ads Business Manager", 1200.00, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-15", "Shopify Store Daily Payout", 5120.00, true),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-20", "Packaging Materials Supply Corp", 320.00, false),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-25", "Stripe Merchant Deposit", 6210.00, true),
                    BankTransaction(UUID.randomUUID().toString(), "2026-06-28", "Business Office Monthly Lease", 2100.00, false)
                )
            }
        }
    }

    fun generateRandomTransaction() {
        val dateSuffix = Random.nextInt(1, 30).toString().padStart(2, '0')
        val randomDate = "2026-06-$dateSuffix"
        
        val isDeposit = Random.nextBoolean()
        val description: String
        val amount: Double
        
        if (isDeposit) {
            val options = listOf(
                Pair("Zelle Transfer Received", Random.nextDouble(50.0, 500.0)),
                Pair("Venmo Cash Cashout Transfer", Random.nextDouble(20.0, 150.0)),
                Pair("Direct Deposit Refund Credit", Random.nextDouble(10.0, 95.0)),
                Pair("Cash Deposit - Local Branch ATM", Random.nextDouble(100.0, 600.0)),
                Pair("Interest Earned High Yield Savings", Random.nextDouble(1.50, 25.00)),
                Pair("Payroll Bonus Credit", Random.nextDouble(150.0, 800.0))
            )
            val selected = options[Random.nextInt(options.size)]
            description = selected.first
            amount = Math.round(selected.second * 100.0) / 100.0
        } else {
            val options = listOf(
                Pair("Chevron Gas Station Fuel", Random.nextDouble(30.0, 65.0)),
                Pair("Steam Games Online Checkout", Random.nextDouble(14.99, 59.99)),
                Pair("McDonald's Fast Food #1029", Random.nextDouble(8.50, 22.40)),
                Pair("Uber Eats Delivery Service", Random.nextDouble(18.90, 45.00)),
                Pair("Apple.com/Bill iCloud Storage", Random.nextDouble(2.99, 9.99)),
                Pair("CVS Pharmacy Store Checkout", Random.nextDouble(5.40, 38.50)),
                Pair("Walmart Supercenter Purchase", Random.nextDouble(25.0, 140.0)),
                Pair("ATM Fee - Out of Network", 3.50)
            )
            val selected = options[Random.nextInt(options.size)]
            description = selected.first
            amount = Math.round(selected.second * 100.0) / 100.0
        }

        addTransaction(BankTransaction(UUID.randomUUID().toString(), randomDate, description, amount, isDeposit))
    }

    fun createNewStatement() {
        _editingId.value = null
        _statementLabel.value = "New Statement"
        _bankName.value = "Apex National Bank"
        _bankAddress.value = "100 Financial Way, New York, NY 10005"
        _bankLogoType.value = "Apex"
        _templateStyle.value = "Classic"
        _holderName.value = "John Doe"
        _accountNumber.value = Random.nextLong(10000000000L, 99999999999L).toString()
        _routingNumberOrIfsc.value = "APEX${Random.nextInt(100000, 999999)}"
        _holderAddress.value = "456 Maple Avenue, Apt 2B, Brooklyn, NY 11201"
        _statementStartDate.value = "2026-06-01"
        _statementEndDate.value = "2026-06-30"
        _startingBalance.value = 1000.00
        _transactions.value = emptyList()
        loadPresetTemplate("Salaried")
    }

    fun selectStatement(statement: BankStatement) {
        _editingId.value = statement.id
        _statementLabel.value = statement.statementLabel
        _bankName.value = statement.bankName
        _bankAddress.value = statement.bankAddress
        _bankLogoType.value = statement.bankLogoType
        _templateStyle.value = statement.templateStyle
        _holderName.value = statement.holderName
        _accountNumber.value = statement.accountNumber
        _routingNumberOrIfsc.value = statement.routingNumberOrIfsc
        _holderAddress.value = statement.holderAddress
        _statementStartDate.value = statement.statementStartDate
        _statementEndDate.value = statement.statementEndDate
        _startingBalance.value = statement.startingBalance
        _transactions.value = statement.getTransactions().sortedBy { it.date }
    }

    fun saveCurrentStatement() {
        viewModelScope.launch {
            val statement = BankStatement(
                id = _editingId.value ?: 0L,
                statementLabel = _statementLabel.value,
                bankName = _bankName.value,
                bankAddress = _bankAddress.value,
                bankLogoType = _bankLogoType.value,
                templateStyle = _templateStyle.value,
                holderName = _holderName.value,
                accountNumber = _accountNumber.value,
                routingNumberOrIfsc = _routingNumberOrIfsc.value,
                holderAddress = _holderAddress.value,
                statementStartDate = _statementStartDate.value,
                statementEndDate = _statementEndDate.value,
                startingBalance = _startingBalance.value,
                transactionsString = BankStatement.serializeTransactions(_transactions.value)
            )
            val savedId = repository.insertStatement(statement)
            if (_editingId.value == null || _editingId.value == 0L) {
                _editingId.value = savedId
            }
        }
    }

    fun deleteStatement(id: Long) {
        viewModelScope.launch {
            repository.deleteStatementById(id)
            if (_editingId.value == id) {
                createNewStatement()
            }
        }
    }

    // Helper to generate the exact HTML needed for printing or WebView
    fun getHtmlRepresentation(): String {
        val totalCredits = depositsTotal.value
        val totalDebits = withdrawalsTotal.value
        val endBal = endingBalance.value
        val depositCount = _transactions.value.count { it.isDeposit }
        val withdrawalCount = _transactions.value.count { !it.isDeposit }
        val accountNumberStr = _accountNumber.value
        val customerId = Math.abs(accountNumberStr.hashCode() % 100000000L).toString().padStart(8, '0')
        val branchCode = Math.abs(accountNumberStr.hashCode() % 10000L).toString().padStart(4, '0')
        
        val styleCSS = when (_templateStyle.value) {
            "Modern" -> """
                body { font-family: 'Inter', system-ui, -apple-system, sans-serif; color: #1e293b; background-color: #ffffff; padding: 25px; line-height: 1.5; font-size: 12px; }
                .header-container { display: flex; justify-content: space-between; align-items: start; border-bottom: 2px solid #e2e8f0; padding-bottom: 20px; margin-bottom: 25px; }
                .logo-section h1 { margin: 0; color: #0f172a; font-size: 24px; font-weight: 800; }
                .logo-section p { margin: 4px 0 0; color: #64748b; font-size: 12px; }
                .meta-section { text-align: right; color: #475569; font-size: 12px; }
                .meta-section h2 { margin: 0 0 5px; color: #0f172a; font-size: 16px; font-weight: 800; letter-spacing: 0.5px; }
                .meta-section p { margin: 2px 0; }
                .address-container { display: flex; justify-content: space-between; margin-bottom: 25px; gap: 30px; }
                .address-block { flex: 1; background-color: #f8fafc; padding: 12px 15px; border-radius: 6px; border: 1px solid #f1f5f9; }
                .address-block h4 { margin: 0 0 6px; color: #64748b; text-transform: uppercase; font-size: 10px; letter-spacing: 0.5px; font-weight: 700; }
                .address-block p { margin: 2px 0; color: #1e293b; }
                .summary-table { width: 100%; border-collapse: collapse; border: 1px solid #e2e8f0; border-radius: 6px; overflow: hidden; margin-bottom: 25px; }
                .summary-table th { background-color: #f8fafc; color: #475569; font-weight: 600; text-align: center; padding: 10px; font-size: 10px; text-transform: uppercase; border-bottom: 1px solid #e2e8f0; border-right: 1px solid #e2e8f0; }
                .summary-table th:last-child { border-right: none; }
                .summary-table td { padding: 12px; text-align: center; font-size: 13px; font-weight: 700; color: #0f172a; border-right: 1px solid #e2e8f0; }
                .summary-table td:last-child { border-right: none; color: #0284c7; }
                table.tx-table { width: 100%; border-collapse: collapse; margin-top: 15px; }
                table.tx-table th { background-color: #0f172a; color: #ffffff; text-align: left; padding: 10px 8px; font-size: 10px; font-weight: 700; text-transform: uppercase; border-bottom: 1px solid #e2e8f0; }
                table.tx-table td { padding: 10px 8px; font-size: 11px; border-bottom: 1px solid #f1f5f9; color: #334155; }
                table.tx-table tr:nth-child(even) { background-color: #f8fafc; }
                .amount-col { text-align: right; }
                .credit { color: #16a34a; font-weight: 600; }
                .debit { color: #dc2626; font-weight: 600; }
                .footer { text-align: center; color: #94a3b8; font-size: 10px; margin-top: 45px; border-top: 1px solid #e2e8f0; padding-top: 15px; }
                @media print {
                    body { padding: 10px; font-size: 11px; }
                    .header-container { border-bottom: 1px solid #000; }
                }
            """.trimIndent()
            "Luxury" -> """
                body { font-family: 'Playfair Display', 'Georgia', serif; color: #1c1917; background-color: #ffffff; padding: 30px; line-height: 1.6; font-size: 12px; }
                .header-container { text-align: center; border-bottom: 1px double #d6d3d1; padding-bottom: 25px; margin-bottom: 30px; }
                .logo-section h1 { margin: 0; color: #1c1917; font-size: 28px; font-weight: 400; letter-spacing: 2px; text-transform: uppercase; }
                .logo-section p { margin: 6px 0 0; color: #b45309; font-size: 11px; letter-spacing: 2px; text-transform: uppercase; font-family: 'Inter', sans-serif; }
                .meta-section { margin-top: 15px; color: #57534e; font-size: 11px; font-family: 'Inter', sans-serif; letter-spacing: 0.5px; }
                .meta-section h2 { margin: 0 0 5px; color: #1c1917; font-size: 14px; font-weight: 600; letter-spacing: 1px; }
                .address-container { display: flex; justify-content: space-between; margin-bottom: 30px; font-family: 'Inter', sans-serif; font-size: 11px; gap: 30px; }
                .address-block { flex: 1; border-left: 1px solid #d6d3d1; padding-left: 15px; }
                .address-block h4 { margin: 0 0 6px; color: #b45309; text-transform: uppercase; font-size: 10px; letter-spacing: 1.5px; }
                .address-block p { margin: 2px 0; color: #292524; }
                .summary-table { width: 100%; border-collapse: collapse; border: 1px solid #d6d3d1; margin-bottom: 25px; font-family: 'Inter', sans-serif; }
                .summary-table th { background-color: #fafaf9; color: #78716c; font-weight: 500; text-align: center; padding: 10px; font-size: 10px; text-transform: uppercase; border-bottom: 1px solid #d6d3d1; border-right: 1px solid #d6d3d1; letter-spacing: 1px; }
                .summary-table th:last-child { border-right: none; }
                .summary-table td { padding: 12px; text-align: center; font-size: 13px; font-weight: 600; color: #1c1917; border-right: 1px solid #d6d3d1; }
                .summary-table td:last-child { border-right: none; color: #b45309; }
                table.tx-table { width: 100%; border-collapse: collapse; margin-top: 15px; font-family: 'Inter', sans-serif; }
                table.tx-table th { border-top: 1px solid #1c1917; border-bottom: 1px solid #1c1917; color: #1c1917; text-align: left; padding: 12px 6px; font-size: 10px; font-weight: 600; text-transform: uppercase; letter-spacing: 1px; }
                table.tx-table td { padding: 12px 6px; font-size: 11px; border-bottom: 1px solid #f5f5f4; color: #44403c; }
                .amount-col { text-align: right; }
                .credit { color: #1c1917; font-weight: 600; }
                .debit { color: #78716c; }
                .footer { text-align: center; color: #a8a29e; font-size: 9px; margin-top: 50px; border-top: 1px solid #e7e5e4; padding-top: 20px; font-family: 'Inter', sans-serif; letter-spacing: 0.5px; }
            """.trimIndent()
            else -> """
                body { font-family: Arial, Helvetica, sans-serif; color: #000000; background-color: #ffffff; padding: 20px; line-height: 1.4; font-size: 11px; }
                .header-container { display: table; width: 100%; border-bottom: 2px solid #1a365d; padding-bottom: 15px; margin-bottom: 25px; }
                .logo-section { display: table-cell; width: 55%; vertical-align: top; }
                .logo-section h1 { margin: 0; color: #1a365d; font-size: 24px; font-weight: bold; text-transform: uppercase; letter-spacing: -0.5px; }
                .logo-section p { margin: 3px 0 0; color: #4a5568; font-size: 11px; font-weight: bold; }
                .logo-section .branch-sub { margin-top: 2px; color: #718096; font-size: 10px; font-weight: normal; }
                .meta-section { display: table-cell; width: 45%; text-align: right; vertical-align: top; font-size: 11px; }
                .meta-section h2 { margin: 0 0 5px; color: #1a365d; font-size: 15px; font-weight: bold; letter-spacing: 0.5px; }
                .meta-section p { margin: 2px 0; color: #2d3748; }
                .address-container { display: table; width: 100%; margin-bottom: 25px; table-layout: fixed; }
                .address-block { display: table-cell; width: 50%; vertical-align: top; }
                .address-block.right { padding-left: 20px; }
                .address-block h4 { margin: 0 0 6px; color: #1a365d; text-transform: uppercase; font-size: 10px; font-weight: bold; border-bottom: 1px solid #cbd5e0; padding-bottom: 3px; width: 95%; }
                .address-block p { margin: 2px 0; color: #1e293b; }
                .summary-table { width: 100%; border-collapse: collapse; border: 1px solid #1a365d; margin-bottom: 25px; }
                .summary-table th { background-color: #f7fafc; color: #1a365d; font-weight: bold; text-align: center; padding: 8px; font-size: 9px; text-transform: uppercase; border: 1px solid #1a365d; }
                .summary-table td { padding: 10px; text-align: center; font-size: 12px; font-weight: bold; border: 1px solid #1a365d; color: #1a365d; }
                table.tx-table { width: 100%; border-collapse: collapse; margin-top: 15px; }
                table.tx-table th { background-color: #1a365d; color: #ffffff; text-align: left; padding: 8px 6px; font-size: 9px; font-weight: bold; text-transform: uppercase; border: 1px solid #1a365d; }
                table.tx-table td { padding: 8px 6px; font-size: 10px; border-bottom: 1px dotted #a0aec0; color: #2d3748; }
                table.tx-table tr:nth-child(even) { background-color: #fcfdfd; }
                .amount-col { text-align: right; }
                .credit { color: #000000; }
                .debit { color: #000000; }
                .footer { text-align: center; color: #4a5568; font-size: 9px; margin-top: 40px; border-top: 1px solid #cbd5e0; padding-top: 15px; line-height: 1.5; }
            """.trimIndent()
        }

        val logoIcon = when (_bankLogoType.value) {
            "Apex" -> "✴"
            "Global" -> "🌐"
            "Pinnacle" -> "▲"
            else -> "🏦"
        }

        var runningBal = _startingBalance.value
        val transactionRows = _transactions.value.joinToString("\n") { tx ->
            if (tx.isDeposit) {
                runningBal += tx.amount
            } else {
                runningBal -= tx.amount
            }
            val formattedAmount = String.format("%.2f", tx.amount)
            val debitAmount = if (!tx.isDeposit) "${_currencySymbol.value}$formattedAmount" else ""
            val creditAmount = if (tx.isDeposit) "${_currencySymbol.value}$formattedAmount" else ""
            val formattedRunningBalance = String.format("%.2f", runningBal)
            
            // Deterministic reference number generation
            val chqRefNo = when {
                tx.description.contains("salary", ignoreCase = true) -> "FT-${Math.abs(tx.id.hashCode() % 10000000000L).toString().padStart(10, '0')}"
                tx.description.contains("upi", ignoreCase = true) || tx.description.contains("paytm", ignoreCase = true) || tx.description.contains("gpay", ignoreCase = true) -> "UPI-${Math.abs(tx.id.hashCode() % 1000000000000L).toString().padStart(12, '0')}"
                tx.isDeposit -> "NEFT-${Math.abs(tx.id.hashCode() % 10000000000L).toString().padStart(10, '0')}"
                else -> {
                    val checkNum = Math.abs(tx.id.hashCode() % 1000000)
                    if (checkNum % 2 == 0) String.format("%06d", checkNum) else "IMPS-${Math.abs(tx.id.hashCode() % 10000000000L).toString().padStart(10, '0')}"
                }
            }
            
            """
                <tr>
                    <td>${tx.date}</td>
                    <td>${tx.date}</td>
                    <td>${tx.description}</td>
                    <td style="font-family: monospace; font-size: 9.5px;">$chqRefNo</td>
                    <td class="amount-col debit">$debitAmount</td>
                    <td class="amount-col credit">$creditAmount</td>
                    <td class="amount-col" style="font-weight: bold;">${_currencySymbol.value}$formattedRunningBalance</td>
                </tr>
            """.trimIndent()
        }

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8">
                <title>${_statementLabel.value}</title>
                <style>
                    $styleCSS
                </style>
            </head>
            <body>
                <div class="header-container">
                    <div class="logo-section">
                        <h1>$logoIcon ${_bankName.value}</h1>
                        <p>${_bankAddress.value}</p>
                        <p class="branch-sub">IFSC Code: ${_routingNumberOrIfsc.value} &bull; Branch Code: $branchCode &bull; Customer Care: 1800-425-3800</p>
                    </div>
                    <div class="meta-section">
                        <h2>ACCOUNT STATEMENT</h2>
                        <p><strong>Statement Period:</strong> ${_statementStartDate.value} to ${_statementEndDate.value}</p>
                        <p><strong>Statement Date:</strong> ${_statementEndDate.value}</p>
                        <p><strong>Customer ID:</strong> $customerId</p>
                    </div>
                </div>

                <div class="address-container">
                    <div class="address-block">
                        <h4>Account Holder Details</h4>
                        <p><strong>${_holderName.value}</strong></p>
                        <p>${_holderAddress.value}</p>
                    </div>
                    <div class="address-block right">
                        <h4>Account Information</h4>
                        <p><strong>Account Number:</strong> ${_accountNumber.value}</p>
                        <p><strong>Account Type:</strong> Savings Account / Regular Premium</p>
                        <p><strong>Currency:</strong> ${_currencyCode.value} (${_currencySymbol.value})</p>
                    </div>
                </div>

                <div class="summary-container">
                    <h3 style="margin: 0 0 8px 0; font-size: 12px; color: #1a365d; text-transform: uppercase;">Account Period Summary</h3>
                    <table class="summary-table">
                        <thead>
                            <tr>
                                <th>Opening Balance</th>
                                <th>Total Deposits (Count: $depositCount)</th>
                                <th>Total Withdrawals (Count: $withdrawalCount)</th>
                                <th>Ending Balance</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td>${_currencySymbol.value}${String.format("%.2f", _startingBalance.value)}</td>
                                <td style="color: #2f855a;">+${_currencySymbol.value}${String.format("%.2f", totalCredits)}</td>
                                <td style="color: #c53030;">-${_currencySymbol.value}${String.format("%.2f", totalDebits)}</td>
                                <td>${_currencySymbol.value}${String.format("%.2f", endBal)}</td>
                            </tr>
                        </tbody>
                    </table>
                </div>

                <h3 style="margin: 20px 0 8px 0; font-size: 12px; color: #1a365d; text-transform: uppercase;">Transaction History (Sorted by Date)</h3>
                <table class="tx-table">
                    <thead>
                        <tr>
                            <th style="width: 10%;">Post Date</th>
                            <th style="width: 10%;">Value Date</th>
                            <th style="width: 32%;">Narration / Description</th>
                            <th style="width: 16%;">Chq / Ref No.</th>
                            <th style="width: 11%; text-align: right;">Withdrawals (Dr)</th>
                            <th style="width: 11%; text-align: right;">Deposits (Cr)</th>
                            <th style="width: 11%; text-align: right;">Closing Balance</th>
                        </tr>
                    </thead>
                    <tbody>
                        $transactionRows
                    </tbody>
                </table>

                <div class="footer">
                    <p>This is a computer generated statement of account and does not require a physical signature or stamp of the bank.</p>
                    <p>Important Notice: Please examine this statement immediately. Any discrepancy should be reported to the bank within 14 days of receipt of this statement. Registered Office: ${_bankAddress.value}</p>
                    <p style="margin-top: 10px; font-weight: bold;">Thank you for banking with ${_bankName.value}!</p>
                </div>
            </body>
            </html>
        """.trimIndent()
    }
}

class StatementViewModelFactory(private val repository: StatementRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StatementViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StatementViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
