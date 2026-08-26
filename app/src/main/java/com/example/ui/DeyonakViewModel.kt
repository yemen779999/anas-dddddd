package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Account
import com.example.data.DeyonakRepository
import com.example.data.Transaction
import com.example.data.FirestoreManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import com.example.api.GeminiRetrofitClient
import com.example.api.GeminiRequest
import com.example.api.Content
import com.example.api.Part
import com.example.api.GenerationConfig
import com.example.api.InlineData

@OptIn(kotlinx.coroutines.FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class DeyonakViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DeyonakRepository

    init {
        val database = com.example.data.DeyonakRepository.getDatabase(application)
        repository = DeyonakRepository(database.deyonakDao())
        seedInitialDataIfNeeded()
    }

    // Navigation and screen flows
    val currentTab = MutableStateFlow("dashboard") // dashboard, statements, quick_entry, smart_accounting, settings
    val currentSubScreen = MutableStateFlow("onboarding") // onboarding, settings_main, currencies, backup, security, recycle_bin, billing, add_account

    // Search and tab filters
    val searchQuery = MutableStateFlow("")
    val statementsTab = MutableStateFlow("all") // all, suppliers, customers

    // Selected account for deep details dialog/sheet
    val selectedAccountForDetails = MutableStateFlow<Account?>(null)

    // Form inputs for Add New Account
    val addAccountName = MutableStateFlow("")
    val addAccountPhone = MutableStateFlow("")
    val addAccountAddress = MutableStateFlow("")
    val addAccountType = MutableStateFlow("customer") // customer or supplier
    val addAccountInitialBalance = MutableStateFlow("")
    val addAccountNotes = MutableStateFlow("")

    // Custom Themes (Night Mode & Primary Color)
    val themeIsDark = MutableStateFlow(false)
    val themePrimaryColor = MutableStateFlow(0xFF415F91) // Professional Polish theme blue by default

    // PIN lock & Biometrics state
    val unlockWithBiometric = MutableStateFlow(true)
    val isPinActive = MutableStateFlow(false)
    val enteredPin = MutableStateFlow("")
    val isScreenLocked = MutableStateFlow(false)

    // Notification toggles (WhatsApp & SMS)
    val customerReminderWhatsApp = MutableStateFlow(true)
    val supplierAlertSMS = MutableStateFlow(true)

    val trxNewTransactionWhatsApp = MutableStateFlow(true)
    val trxNewTransactionSMS = MutableStateFlow(true)
    val trxReminderWhatsApp = MutableStateFlow(true)
    val trxReminderSMS = MutableStateFlow(false)
    val trxStatementWhatsApp = MutableStateFlow(false)
    val trxStatementSMS = MutableStateFlow(false)

    // Message Template Editor
    val msgTemplate = MutableStateFlow("مرحباً [اسم_العميل]، تم تسجيل معاملة جديدة بقيمة [المبلغ]. رصيدك الحالي هو [الرصيد]. شكراً لتعاملك معنا.")
    val msgPreview = msgTemplate.map { template ->
        template.replace("[اسم_العميل]", "أحمد محمد")
                .replace("[المبلغ]", "1,250.00 ريال")
                .replace("[الرصيد]", "5,000.00 ريال")
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    // UI Feedback (Toasts/Snackbars)
    val uiMessage = kotlinx.coroutines.flow.MutableSharedFlow<String>()

    fun showMessage(message: String) {
        viewModelScope.launch {
            uiMessage.emit(message)
        }
    }

    // Multi-currency rates
    val reportCurrencySAR = MutableStateFlow(true)
    val yerAutoUpdate = MutableStateFlow(true)
    val usdAutoUpdate = MutableStateFlow(true)
    val eurAutoUpdate = MutableStateFlow(false)
    val eurCustomRate = MutableStateFlow("0.2500")

    // Firebase Firestore Sync Settings & Status
    val firestoreProjectId = MutableStateFlow("deyonak-cloud-db")
    val firestoreApiKey = MutableStateFlow("AIzaSyDeyonakPlaceholderApiKeyForCloud")
    val firestoreAppId = MutableStateFlow("1:1234567890:android:1234567890abcdef")
    val firestoreSyncing = MutableStateFlow(false)
    val firestoreSyncStatus = MutableStateFlow("جاهز للمزامنة السحابية")
    val firestoreLastSyncTime = MutableStateFlow("لم يتم المزامنة بعد")
    val firestoreAutoSync = MutableStateFlow(true)

    // Database flow streams
    val accounts: StateFlow<List<Account>> = repository.allAccounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<Transaction>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val deletedTransactions: StateFlow<List<Transaction>> = repository.deletedTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val deletedAccounts: StateFlow<List<Account>> = repository.deletedAccounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activityLogs: StateFlow<List<com.example.data.ActivityLog>> = repository.activityLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun logActivity(action: String, details: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addActivityLog(com.example.data.ActivityLog(action = action, details = details))
        }
    }

    // Filtered lists for UI consumption
    val filteredAccounts = combine(accounts, searchQuery, statementsTab) { list, query, tab ->
        var res = list
        if (query.isNotEmpty()) {
            res = res.filter { it.name.contains(query, ignoreCase = true) || it.phone.contains(query) }
        }
        when (tab) {
            "suppliers" -> res = res.filter { it.type == "supplier" }
            "customers" -> res = res.filter { it.type == "customer" }
        }
        res
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeAccountTransactions = selectedAccountForDetails.flatMapLatest { account ->
        if (account == null) flowOf(emptyList())
        else repository.getTransactionsForAccount(account.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Database actions
    fun addAccount() {
        val name = addAccountName.value.trim()
        val phone = addAccountPhone.value.trim()
        val address = addAccountAddress.value.trim()
        val balanceStr = addAccountInitialBalance.value.trim()
        val notes = addAccountNotes.value.trim()
        val type = addAccountType.value

        if (name.isEmpty()) return

        val balance = balanceStr.toDoubleOrNull() ?: 0.0

        viewModelScope.launch(Dispatchers.IO) {
            val account = Account(
                name = name,
                phone = phone,
                address = address,
                initialBalance = balance,
                type = type,
                notes = notes
            )
            repository.addAccount(account)

            // Reset fields
            addAccountName.value = ""
            addAccountPhone.value = ""
            addAccountAddress.value = ""
            addAccountInitialBalance.value = ""
            addAccountNotes.value = ""

            // Switch subscreen back to settings/wherever
            currentSubScreen.value = "settings_main"
            showMessage("تم حفظ الحساب بنجاح!")
            logActivity("إضافة حساب", "تم إضافة حساب جديد: $name")
        }
    }

    fun addQuickTransaction(accountName: String, accountType: String, desc: String, amount: Double, qty: Int, unitPrice: Double, extra: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            // Find or create account
            val matchedAccount = accounts.value.firstOrNull { it.name.equals(accountName, ignoreCase = true) }
            val accountId = if (matchedAccount != null) {
                matchedAccount.id
            } else {
                val newAcc = Account(
                    name = accountName,
                    phone = "",
                    address = "",
                    initialBalance = amount,
                    type = accountType
                )
                repository.addAccount(newAcc)
                // Retrieve list again to find id
                val updatedList = repository.allAccounts.first()
                updatedList.firstOrNull { it.name.equals(accountName, ignoreCase = true) }?.id ?: 1
            }

            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val currentDate = sdf.format(Date())

            val tr = Transaction(
                accountId = accountId,
                accountName = accountName,
                description = desc,
                date = currentDate,
                amount = amount,
                quantity = qty,
                unitPrice = unitPrice,
                extraCosts = extra,
                type = if (amount >= 0) "receipt" else "payment"
            )
            repository.addTransaction(tr)

            // Update account balance
            val accToUpdate = accounts.value.firstOrNull { it.id == accountId }
            if (accToUpdate != null) {
                repository.addAccount(accToUpdate.copy(initialBalance = accToUpdate.initialBalance + amount))
            }
            showMessage("تم تسجيل القيد بنجاح!")
            logActivity("عملية سريعة", "إضافة معاملة لـ $accountName بقيمة $amount")
        }
    }

    fun softDeleteTransaction(tr: Transaction) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.softDeleteTransaction(tr.id)
            // Revert account balance
            val acc = accounts.value.firstOrNull { it.id == tr.accountId }
            if (acc != null) {
                repository.addAccount(acc.copy(initialBalance = acc.initialBalance - tr.amount))
            }
        }
    }

    fun softDeleteAccount(acc: Account) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.softDeleteAccount(acc.id)
        }
    }

    fun restoreTransaction(tr: Transaction) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.restoreTransaction(tr.id)
            // Adjust account balance
            val acc = accounts.value.firstOrNull { it.id == tr.accountId }
            if (acc != null) {
                repository.addAccount(acc.copy(initialBalance = acc.initialBalance + tr.amount))
            }
        }
    }

    fun restoreAccount(acc: Account) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.restoreAccount(acc.id)
        }
    }

    fun emptyRecycleBin() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.emptyRecycleBin()
        }
    }

    /**
     * Manually triggers upload backup of all accounts and transactions to Firebase Firestore
     */
    fun uploadBackupToFirestore() {
        if (firestoreSyncing.value) return
        firestoreSyncing.value = true
        firestoreSyncStatus.value = "جاري الاتصال بـ Firebase Firestore..."
        
        viewModelScope.launch(Dispatchers.IO) {
            val localAccounts = accounts.value
            val localTransactions = transactions.value
            val currentPhone = businessPhone.value
            
            val success = FirestoreManager.uploadBackup(
                context = getApplication(),
                projectId = firestoreProjectId.value,
                apiKey = firestoreApiKey.value,
                appId = firestoreAppId.value,
                businessPhone = currentPhone,
                accounts = localAccounts,
                transactions = localTransactions,
                onProgress = { progress ->
                    viewModelScope.launch(Dispatchers.Main) {
                        firestoreSyncStatus.value = progress
                    }
                }
            )
            
            viewModelScope.launch(Dispatchers.Main) {
                firestoreSyncing.value = false
                if (success) {
                    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    val formattedDate = sdf.format(Date())
                    firestoreLastSyncTime.value = formattedDate
                    firestoreSyncStatus.value = "تم رفع النسخة الاحتياطية بنجاح!"
                } else {
                    firestoreSyncStatus.value = "فشل الاتصال بـ Firebase Firestore. يرجى التحقق من الإعدادات."
                }
            }
        }
    }

    /**
     * Manually triggers download backup from Firebase Firestore and merges it locally
     */
    fun restoreBackupFromFirestore() {
        if (firestoreSyncing.value) return
        firestoreSyncing.value = true
        firestoreSyncStatus.value = "جاري جلب النسخة السحابية من Firestore..."
        
        viewModelScope.launch(Dispatchers.IO) {
            val currentPhone = businessPhone.value
            
            val result = FirestoreManager.downloadBackup(
                context = getApplication(),
                projectId = firestoreProjectId.value,
                apiKey = firestoreApiKey.value,
                appId = firestoreAppId.value,
                businessPhone = currentPhone,
                onProgress = { progress ->
                    viewModelScope.launch(Dispatchers.Main) {
                        firestoreSyncStatus.value = progress
                    }
                }
            )
            
            viewModelScope.launch(Dispatchers.Main) {
                firestoreSyncing.value = false
                if (result != null) {
                    val (cloudAccounts, cloudTransactions) = result
                    if (cloudAccounts.isEmpty() && cloudTransactions.isEmpty()) {
                        firestoreSyncStatus.value = "لا توجد نسخة سحابية مسجلة لهذا الجوال."
                    } else {
                        // Merge cloud data into local db
                        viewModelScope.launch(Dispatchers.IO) {
                            for (acc in cloudAccounts) {
                                repository.addAccount(acc)
                            }
                            for (tr in cloudTransactions) {
                                repository.addTransaction(tr)
                            }
                        }
                        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                        val formattedDate = sdf.format(Date())
                        firestoreLastSyncTime.value = formattedDate
                        firestoreSyncStatus.value = "تمت استعادة البيانات السحابية بنجاح!"
                    }
                } else {
                    firestoreSyncStatus.value = "فشل في تحميل البيانات من السحابة. تحقق من إعدادات Firebase."
                }
            }
        }
    }

    // AI Assistant State
    val chatMessages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage(sender = "bot", text = "مرحباً! أنا مساعد ديونك الذكي. كيف يمكنني مساعدتك اليوم؟ يمكنك إرسال صورة لفاتورة أو كشف حساب وسأقوم بتحليله لك!")
    ))
    val isAiThinking = MutableStateFlow(false)

    fun sendChatMessage(text: String, imageBase64: String? = null, mimeType: String? = null) {
        val userMsg = ChatMessage(sender = "user", text = text)
        chatMessages.value = chatMessages.value + userMsg
        
        viewModelScope.launch {
            isAiThinking.value = true
            try {
                val apiKey = com.example.BuildConfig.GEMINI_API_KEY
                if (apiKey == "MY_GEMINI_API_KEY" || apiKey.isEmpty()) {
                    val botMsg = ChatMessage(sender = "bot", text = "يرجى إعداد مفتاح API الخاص بـ Gemini في لوحة الأسرار (Secrets) لتتمكن من استخدام المساعد الذكي.")
                    chatMessages.value = chatMessages.value + botMsg
                    return@launch
                }

                val parts = mutableListOf<Part>()
                parts.add(Part(text = text))
                if (imageBase64 != null && mimeType != null) {
                    parts.add(Part(inlineData = InlineData(mimeType = mimeType, data = imageBase64)))
                }

                val request = GeminiRequest(
                    contents = listOf(Content(parts = parts)),
                    generationConfig = GenerationConfig(
                        temperature = 0.7f,
                        maxOutputTokens = 1000
                    )
                )

                val response = GeminiRetrofitClient.service.generateContent(apiKey, request)
                val botResponseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    ?: "عذراً، لم أستطع معالجة طلبك حالياً."
                
                val botMsg = ChatMessage(sender = "bot", text = botResponseText)
                chatMessages.value = chatMessages.value + botMsg
            } catch (e: Exception) {
                val botMsg = ChatMessage(sender = "bot", text = "حدث خطأ أثناء الاتصال بالمساعد الذكي: ${e.message}")
                chatMessages.value = chatMessages.value + botMsg
            } finally {
                isAiThinking.value = false
            }
        }
    }

    // Business Profile Fields (Screen 2)
    val businessName = MutableStateFlow("بقالة السلام")
    val businessOwner = MutableStateFlow("أحمد محمد")
    val businessPhone = MutableStateFlow("0501234567")
    val businessAddress = MutableStateFlow("الرياض، حي العليا")
    val businessTaxNo = MutableStateFlow("300123456700003")
    val businessType = MutableStateFlow("تجارة الجملة والتجزئة")
    val businessSealUri = MutableStateFlow<String?>(null)
    val businessSignatureUri = MutableStateFlow<String?>(null)

    // Custom Font Style (Screen 6)
    val selectedFont = MutableStateFlow("دبي") // القاهرة, دبي, عمان

    // Voice search indicator (Screen 8)
    val isVoiceSearchActive = MutableStateFlow(false)

    fun sendChatMessage(text: String) {
        if (text.trim().isEmpty()) return
        
        // Add user message
        val userMsg = ChatMessage(sender = "user", text = text)
        chatMessages.value = chatMessages.value + userMsg
        
        viewModelScope.launch {
            kotlinx.coroutines.delay(800) // Realistic typing feel
            
            val trimmed = text.trim()
            val botMsg = when {
                trimmed == "مزامنة جوجل" -> {
                    ChatMessage(sender = "bot", text = "جاري الاتصال بـ Google Cloud ومزامنة السجلات... تم مزامنة ٢٤ فاتورة بنجاح وتحميلها للنسخة الاحتياطية! ☁️")
                }
                trimmed == "من يدين لي بالأكثر؟" -> {
                    ChatMessage(sender = "bot", text = "حسب آخر تحديث للبيانات، أكثر العملاء نشاطاً ومديونية لك هو العميل *أحمد خالد* بمبلغ قدره *12,500.00 ر.س*، يليه *محمد أحمد* بمبلغ *6,800.00 ر.س*.")
                }
                trimmed == "ملخص التقرير الشهري" -> {
                    ChatMessage(sender = "bot", text = "أهلاً بك. إليك التقرير المالي المفصل لشهر نوفمبر 2024. لقد قمت بتحضير الفاتورة والملخص لك أدناه للاستعراض والمشاركة:")
                }
                trimmed.contains("أضف") || trimmed.contains("اضف") || trimmed.contains("سجل") -> {
                    // Smart parser
                    val amount = trimmed.replace(Regex("[^0-9]"), "").toDoubleOrNull() ?: 5000.0
                    val name = if (trimmed.contains("أحمد") || trimmed.contains("احمد")) "أحمد" else "عميل جديد"
                    val details = if (trimmed.contains("سكر")) "سكر" else if (trimmed.contains("بضاعة")) "بضاعة" else "معاملة ذكية"
                    
                    ChatMessage(
                        sender = "bot",
                        text = "تم استلام الطلب بنجاح عبر المحاسب الذكي. يرجى مراجعة التفاصيل أدناه والضغط على حفظ للتأكيد:",
                        parsedTransaction = ParsedTransaction(
                            type = "إضافة دين",
                            amount = amount,
                            accountName = name,
                            details = details
                        )
                    )
                }
                else -> {
                    ChatMessage(sender = "bot", text = "مرحبًا! يمكنك قول شيء مثل 'أضف 5000 لحساب أحمد مقابل السكر' أو اختيار أحد الخيارات السريعة لمساعدتك في العمليات المالية.")
                }
            }
            chatMessages.value = chatMessages.value + botMsg
        }
    }

    fun saveParsedTransaction(parsed: ParsedTransaction) {
        addQuickTransaction(
            accountName = parsed.accountName,
            accountType = "customer",
            desc = "معاملة ذكية: ${parsed.details}",
            amount = parsed.amount,
            qty = 1,
            unitPrice = parsed.amount,
            extra = 0.0
        )
        // Add bot confirm message
        val botConfirm = ChatMessage(
            sender = "bot",
            text = "✅ تم حفظ المعاملة بنجاح وإضافتها إلى كشوفات الحساب لـ *${parsed.accountName}* بمبلغ *${parsed.amount} ر.س*. يمكنك مراجعتها الآن في شاشة كشوف الحساب!"
        )
        chatMessages.value = chatMessages.value + botConfirm
    }

    // Seeding logic
    private fun seedInitialDataIfNeeded() {
        viewModelScope.launch(Dispatchers.IO) {
            val list = repository.allAccounts.first()
            if (list.isEmpty()) {
                // Seed accounts
                val nor = Account(name = "شركة النور", phone = "+966512345678", address = "الرياض، الملز", initialBalance = 15000.0, type = "supplier")
                val khaled = Account(name = "أحمد خالد", phone = "+966533332222", address = "جدة، الحمراء", initialBalance = 12500.0, type = "customer")
                val amal = Account(name = "شركة الأمل", phone = "+966544445555", address = "الدمام، الكورنيش", initialBalance = -4500.0, type = "supplier")
                val mohamed = Account(name = "محمد أحمد", phone = "+966522221111", address = "الرياض، العليا", initialBalance = 6800.0, type = "customer")

                repository.addAccount(nor)
                repository.addAccount(khaled)
                repository.addAccount(amal)
                repository.addAccount(mohamed)

                // Get correct generated IDs
                val seededAccounts = repository.allAccounts.first()
                val norId = seededAccounts.firstOrNull { it.name == "شركة النور" }?.id ?: 1
                val khaledId = seededAccounts.firstOrNull { it.name == "أحمد خالد" }?.id ?: 2
                val amalId = seededAccounts.firstOrNull { it.name == "شركة الأمل" }?.id ?: 3
                val mohamedId = seededAccounts.firstOrNull { it.name == "محمد أحمد" }?.id ?: 4

                // Seed Transactions
                repository.addTransaction(Transaction(
                    accountId = norId,
                    accountName = "شركة النور",
                    description = "فاتورة شراء #1023",
                    date = "2023-10-26",
                    amount = 25000.0,
                    quantity = 50,
                    unitPrice = 500.0,
                    extraCosts = 0.0,
                    type = "purchase"
                ))

                repository.addTransaction(Transaction(
                    accountId = norId,
                    accountName = "شركة النور",
                    description = "سداد جزئي",
                    date = "2023-10-27",
                    amount = -10000.0,
                    quantity = 1,
                    unitPrice = 10000.0,
                    extraCosts = 0.0,
                    type = "payment"
                ))

                repository.addTransaction(Transaction(
                    accountId = amalId,
                    accountName = "شركة الأمل",
                    description = "دفع فاتورة مورد - شركة الأمل",
                    date = "2024-11-26",
                    amount = -1200.0,
                    quantity = 1,
                    unitPrice = 1200.0,
                    extraCosts = 0.0,
                    type = "payment"
                ))

                repository.addTransaction(Transaction(
                    accountId = mohamedId,
                    accountName = "محمد أحمد",
                    description = "استلام دفعة عميل - محمد أحمد",
                    date = "2024-11-24",
                    amount = 500.0,
                    quantity = 1,
                    unitPrice = 500.0,
                    extraCosts = 0.0,
                    type = "receipt"
                ))

                repository.addTransaction(Transaction(
                    accountId = khaledId,
                    accountName = "أحمد خالد",
                    description = "فاتورة بيع - طلبية 123",
                    date = "2024-11-24",
                    amount = 350.0,
                    quantity = 1,
                    unitPrice = 350.0,
                    extraCosts = 0.0,
                    type = "sale"
                ))

                // Also seed some soft-deleted items for the Recycle Bin!
                repository.addTransaction(Transaction(
                    accountId = khaledId,
                    accountName = "أحمد خالد",
                    description = "فاتورة #1023 - 450 ريال",
                    date = "2023-10-15",
                    amount = 450.0,
                    type = "sale",
                    isDeleted = true,
                    deletedAt = System.currentTimeMillis() - 120000
                ))

                repository.addTransaction(Transaction(
                    accountId = amalId,
                    accountName = "شركة الأمل",
                    description = "معاملة مالية - دفع للمورد: 1200 ريال",
                    date = "2023-10-13",
                    amount = -1200.0,
                    type = "payment",
                    isDeleted = true,
                    deletedAt = System.currentTimeMillis() - 360000
                ))
            }
        }
    }

    init {
        // Observe database flows and auto-sync to Firestore when changes occur (debounced to avoid successive network hits)
        viewModelScope.launch {
            combine(accounts, transactions) { accList, trList ->
                Pair(accList, trList)
            }
            .debounce(3000)
            .collectLatest { (accList, trList) ->
                if (firestoreAutoSync.value && accList.isNotEmpty()) {
                    android.util.Log.d("DeyonakViewModel", "Auto-sync triggered for Firestore")
                    FirestoreManager.uploadBackup(
                        context = getApplication(),
                        projectId = firestoreProjectId.value,
                        apiKey = firestoreApiKey.value,
                        appId = firestoreAppId.value,
                        businessPhone = businessPhone.value,
                        accounts = accList,
                        transactions = trList,
                        onProgress = { progress ->
                            android.util.Log.d("DeyonakViewModel", "Auto-sync progress: $progress")
                        }
                    )
                }
            }
        }
    }
}

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: String, // "bot" or "user"
    val text: String,
    val parsedTransaction: ParsedTransaction? = null
)

data class ParsedTransaction(
    val type: String, // "إضافة دين"
    val amount: Double,
    val accountName: String,
    val details: String
)
