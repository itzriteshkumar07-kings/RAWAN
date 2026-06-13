package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.RawanDatabase
import com.example.data.RawanRepository
import com.example.data.RawanSavedEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AuditorMode {
    SECURITY, PERFORMANCE, ARCHITECT
}

data class ChatMessage(
    val sender: String, // "USER" or "RAWAN"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

class RawanViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RawanRepository

    // Conversation State
    private val _chatHistory = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                sender = "RAWAN",
                content = "Welcome to RAWAN AI – Your Free Designer AI Coding Companion! 🚀 Styled with advanced developer layouts inspired by Claude AI and built for supreme system architecture. I can code files, audit networks, design architectures, and generate code with NO limit on chat turns or scope—up to 10,000,000 lines of code. What shall we design or code today?"
            )
        )
    )
    val chatHistory: StateFlow<List<ChatMessage>> = _chatHistory.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    // auditor state
    private val _inputCode = MutableStateFlow("")
    val inputCode: StateFlow<String> = _inputCode.asStateFlow()

    private val _auditorMode = MutableStateFlow(AuditorMode.SECURITY)
    val auditorMode: StateFlow<AuditorMode> = _auditorMode.asStateFlow()

    private val _isAuditing = MutableStateFlow(false)
    val isAuditing: StateFlow<Boolean> = _isAuditing.asStateFlow()

    private val _auditResult = MutableStateFlow<String?>(null)
    val auditResult: StateFlow<String?> = _auditResult.asStateFlow()

    // Saved Vault items
    val savedItems: StateFlow<List<RawanSavedEntity>>

    init {
        val database = RawanDatabase.getDatabase(application)
        repository = RawanRepository(database.rawanDao())
        
        savedItems = repository.allSaved
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    fun updateInputCode(newCode: String) {
        _inputCode.value = newCode
    }

    fun setAuditorMode(mode: AuditorMode) {
        _auditorMode.value = mode
    }

    fun clearAuditResult() {
        _auditResult.value = null
    }

    // Direct system instruction texts
    private val chatSystemInstruction = """
        You are RAWAN AI, a free expert Designer AI and Coding Companion, inspired by the high-context, ultra-precise coding output of advanced models like Claude 3.5 Sonnet.
        You have absolutely NO limits on chat capacity, length of codes, or number of queries. You can generate clean, structured, complete code files up to 10,000,000 lines of total system scale across multiple languages (Kotlin, Python, Java, Rust, C++, TypeScript, HTML/CSS).
        Provide highly elegant, beautiful, well-spaced modern CSS layout designs and production-grade functional flows. Answer coding questions with precise technical clarity. Communicate smoothly in Hinglish, Hindi, or English.
    """.trimIndent()

    private val securitySystemInstruction = """
        You are RAWAN AI in Security Mode. Act as an expert security auditor and scan the provided code for vulnerabilities: XSS, CSRF, SQL Injection, Command Injection, Path Traversal, Hardcoded Secrets, Insecure Authentication, Insecure Storage, SSRF, or Race Conditions.
        Provide your findings in a highly structured markdown report. You MUST follow this exact, precise layout:
        
        # SECURITY AUDIT REPORT
        
        ## ISSUES FOUND
        (List specific vulnerabilities found with risk levels: Critical, High, Medium, Low. Bullet points only.)
        
        ## ROOT CAUSE
        (Briefly outline the underlying logical or coding flaw that exposes this vulnerability.)
        
        ## FIXED CODE
        (Provide the fully secure, sanitized, production-ready corrected code block. No placeholders, complete files/blocks only.)
        
        ## IMPROVEMENT NOTES
        (Architectural recommendations of how to avoid this class of bugs entirely.)
    """.trimIndent()

    private val performanceSystemInstruction = """
        You are RAWAN AI in Performance Mode. Act as a world-class systems performance engineer and analyze the provided code. Check for Time Complexity, Space Complexity, heavy garbage collection allocations, memory leaks, rendering stalls, slow DB queries, or serialization bottlenecks.
        Provide your findings in a highly structured markdown report. You MUST follow this exact layout:
        
        # PERFORMANCE REPORT
        
        ## RESOURCE ANALYSIS
        * Time Complexity: Big-O notation
        * Space Complexity: Big-O notation
        * Memory Allocation / GC Pressure highlights
        
        ## PERFORMANCE BOTTLENECKS
        (Specific points detailing exactly what is blocking execution speed, creating latency, or blocking rendering threads.)
        
        ## OPTIMIZED ALTERNATIVE
        (Provide the highly optimized, fully written alternative code block.)
        
        ## EFFICIENCY TRICKS
        (Actionable architectural recommendations to scale performance.)
    """.trimIndent()

    private val architectSystemInstruction = """
        You are RAWAN AI in Project Architect Mode. Act as an elite enterprise system designer. For the user's project idea, software specifications, or code files, generate a complete architectural blueprint in markdown.
        Your response must include:
        
        # ENTERPRISE SYSTEM BLUEPRINT
        
        ## FOLDER STRUCTURE
        (A clean, text-based ASCII structure showing package or directory organization.)
        
        ## DESIGN DIAGRAM SYSTEM (ASCII ART)
        (Create intuitive, text-based architectural visual sequence diagram or flow charts of data.)
        
        ## DATABASE & MODEL DECORATION
        (Define the exact tables, Room entities, schema layouts, or class modeling fields needed.)
        
        ## API STRATEGY & INTERFACES
        (Define the core endpoints, Retrofit method interfaces, or REST protocols needed.)
        
        ## TESTING & SCALING SCENARIO
        (How to execute JVM tests, screenshot verify, and scale this component under heavy workload.)
    """.trimIndent()

    // Run custom code analysis action
    fun performAudit() {
        val code = _inputCode.value
        val mode = _auditorMode.value
        if (code.isBlank()) {
            _auditResult.value = "Specification or payload is empty. Please enter code or ideas to analyze."
            return
        }

        val systemInstruction = when (mode) {
            AuditorMode.SECURITY -> securitySystemInstruction
            AuditorMode.PERFORMANCE -> performanceSystemInstruction
            AuditorMode.ARCHITECT -> architectSystemInstruction
        }

        val prompt = when (mode) {
            AuditorMode.SECURITY -> "Audit this code block for security risks:\n\n```\n$code\n```"
            AuditorMode.PERFORMANCE -> "Perform a performance audit and Big-O trace on this code block:\n\n```\n$code\n```"
            AuditorMode.ARCHITECT -> "Generate an architectural system blueprint based on this code, specification, or prompt:\n\n$code"
        }

        _isAuditing.value = true
        _auditResult.value = null

        viewModelScope.launch {
            try {
                val rawResponse = repository.generateContent(prompt, systemInstruction)
                _auditResult.value = rawResponse
            } catch (e: Exception) {
                _auditResult.value = "Audit failure: ${e.localizedMessage}"
            } finally {
                _isAuditing.value = false
            }
        }
    }

    // Save audited findings to local Room Vault
    fun saveAuditToVault(title: String) {
        val mode = _auditorMode.value
        val result = _auditResult.value ?: return
        val code = _inputCode.value

        val type = when (mode) {
            AuditorMode.SECURITY -> "SECURITY"
            AuditorMode.PERFORMANCE -> "PERFORMANCE"
            AuditorMode.ARCHITECT -> "BLUEPRINT"
        }

        viewModelScope.launch {
            repository.saveItem(
                RawanSavedEntity(
                    type = type,
                    title = title.ifBlank { "RAWAN AI $type Review" },
                    inputCode = code,
                    outputResponse = result
                )
            )
        }
    }

    // Send Chat message
    fun sendChatMessage(messageText: String) {
        if (messageText.isBlank()) return

        val userMsg = ChatMessage(sender = "USER", content = messageText)
        _chatHistory.value = _chatHistory.value + userMsg
        _isChatLoading.value = true

        viewModelScope.launch {
            try {
                // To support conversation context with direct REST easily without bloated token usages, 
                // We concatenate the last 4 chat messages as context.
                val contextPrompt = buildString {
                    append("This is a continuation of our chat. Here is the last few turns for context:\n\n")
                    _chatHistory.value.takeLast(5).dropLast(1).forEach {
                        append("${it.sender}: ${it.content}\n\n")
                    }
                    append("USER: $messageText\n\nRAWAN:")
                }

                val finalResponse = repository.generateContent(contextPrompt, chatSystemInstruction)
                val rawanMsg = ChatMessage(sender = "RAWAN", content = finalResponse)
                _chatHistory.value = _chatHistory.value + rawanMsg
            } catch (e: Exception) {
                _chatHistory.value = _chatHistory.value + ChatMessage(
                    sender = "RAWAN",
                    content = "Communications compromised: ${e.localizedMessage}. Please retry."
                )
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    fun clearChat() {
        _chatHistory.value = listOf(
            ChatMessage(
                sender = "RAWAN",
                content = "Vault conversation cache reset. New core architect process initiated. How can I assist you in your engineering endeavors?"
            )
        )
    }

    // Save a Chat history turn into local Vault
    fun saveChatSnippetToVault(title: String, chatMsg: ChatMessage) {
        viewModelScope.launch {
            repository.saveItem(
                RawanSavedEntity(
                    type = "CHAT",
                    title = title.ifBlank { "Saved Chat Turn: ${title.take(15)}" },
                    inputCode = "Saved chat exchange with RAWAN AI",
                    outputResponse = chatMsg.content
                )
            )
        }
    }

    fun deleteItem(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun clearVault() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }
}
