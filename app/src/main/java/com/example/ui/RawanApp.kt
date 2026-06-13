package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.RawanSavedEntity
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun RawanApp(viewModel: RawanViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(0) } // 0 = CHAT, 1 = AUDITOR, 2 = VAULT
    
    val savedItems by viewModel.savedItems.collectAsStateWithLifecycle()
    
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column(
                modifier = Modifier
                    .background(CyberDbBackground)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                // Top Custom Status Protocol Strip
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SYSTEM PROTOCOL 5.2 • SECURE",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CyberTextSecondary,
                        letterSpacing = 1.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(CyberPrimary)
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(CyberSurfaceVariant)
                        )
                    }
                }

                // Brand Immersive Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "RAWAN ",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Light,
                                color = Color.White,
                                fontSize = 28.sp,
                                letterSpacing = (-0.5).sp
                            )
                            Text(
                                text = "AI",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                color = CyberPrimary,
                                fontSize = 28.sp,
                                letterSpacing = (-0.5).sp
                            )
                        }
                        Text(
                            text = "ELITE SOFTWARE ARCHITECT",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberTextSecondary,
                            letterSpacing = 2.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (currentTab == 0) {
                            IconButton(
                                onClick = { viewModel.clearChat() },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CyberSurface)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Clear Conversation",
                                    tint = CyberTextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else if (currentTab == 2 && savedItems.isNotEmpty()) {
                            IconButton(
                                onClick = { viewModel.clearVault() },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CyberSurface)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Clear Vault",
                                    tint = CyberTertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.linearGradient(listOf(CyberPrimary, CyberSecondary))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "⌬",
                                color = Color.Black,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = CyberSurface,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Default.Send, contentDescription = "AI Chat Space") },
                    label = { Text("Chat Space", fontFamily = FontFamily.Monospace, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberPrimary,
                        selectedTextColor = CyberPrimary,
                        indicatorColor = CyberSurfaceVariant,
                        unselectedIconColor = CyberTextSecondary,
                        unselectedTextColor = CyberTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_tab_chat")
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Default.Build, contentDescription = "Auditor Desk") },
                    label = { Text("Audit Desk", fontFamily = FontFamily.Monospace, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberSecondary,
                        selectedTextColor = CyberSecondary,
                        indicatorColor = CyberSurfaceVariant,
                        unselectedIconColor = CyberTextSecondary,
                        unselectedTextColor = CyberTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_tab_auditor")
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = { Icon(Icons.Default.Favorite, contentDescription = "Saved Vault") },
                    label = { Text("Local Vault", fontFamily = FontFamily.Monospace, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberTertiary,
                        selectedTextColor = CyberTertiary,
                        indicatorColor = CyberSurfaceVariant,
                        unselectedIconColor = CyberTextSecondary,
                        unselectedTextColor = CyberTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_tab_vault")
                )
            }
        },
        containerColor = CyberDbBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                0 -> ChatSpace(viewModel = viewModel)
                1 -> AuditorDesk(viewModel = viewModel)
                2 -> SavedVault(viewModel = viewModel)
            }
        }
    }
}

// ------ CHAT SPACE SCREEN ------
@Composable
fun ChatSpace(viewModel: RawanViewModel) {
    val history by viewModel.chatHistory.collectAsStateWithLifecycle()
    val isChatLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
    var inputMsg by remember { mutableStateOf("") }
    val lazyListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    val quickPrompts = listOf(
        "Design standard Kotlin MVVM schema",
        "Explain SOLID Principles simply",
        "Write a robust Kotlin Retrofit structure",
        "What are main OWASP Mobile security threat patterns?"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Quick interactive prompts selector
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("chat_message_list"),
            state = lazyListState
        ) {
            item {
                // Immersive active session health card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp, top = 4.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CyberSurface),
                    border = BorderStroke(1.dp, Color(0xFF1E293B))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = "Active Session",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CyberTextSecondary
                                )
                                Text(
                                    text = "rawan-active-context-l37",
                                    fontSize = 16.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberPrimary.copy(alpha = 0.9f),
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CyberGreenSecure.copy(alpha = 0.15f))
                                    .border(1.dp, CyberGreenSecure.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "VERIFIED",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberGreenSecure,
                                    letterSpacing = 1.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Safety Cell
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(CyberSurfaceVariant, RoundedCornerShape(12.dp))
                                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                                    .padding(10.dp)
                            ) {
                                Text("SAFETY", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = CyberTextSecondary)
                                Text("99.4%", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(top = 2.dp))
                            }
                            // Perf Latency Cell
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(CyberSurfaceVariant, RoundedCornerShape(12.dp))
                                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                                    .padding(10.dp)
                            ) {
                                Text("LATENCY", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = CyberTextSecondary)
                                Text("8.1 ms", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(top = 2.dp))
                            }
                            // Audit pass Cell
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(CyberSurfaceVariant, RoundedCornerShape(12.dp))
                                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                                    .padding(10.dp)
                            ) {
                                Text("AUDIT STATUS", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = CyberTextSecondary)
                                Text("SECURE", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = CyberGreenSecure, modifier = Modifier.padding(top = 2.dp))
                            }
                        }
                    }
                }

                Text(
                    text = "Architect Prompt Anchors",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = CyberSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 8.dp, top = 4.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickPrompts.take(2).forEach { prompt ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CyberSurfaceVariant)
                                .border(1.dp, CyberPrimary.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .clickable {
                                    viewModel.sendChatMessage(prompt)
                                    coroutineScope.launch {
                                        lazyListState.animateScrollToItem(history.size)
                                    }
                                }
                                .padding(8.dp)
                        ) {
                            Text(
                                text = prompt,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = CyberTextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickPrompts.drop(2).forEach { prompt ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CyberSurfaceVariant)
                                .border(1.dp, CyberPrimary.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .clickable {
                                    viewModel.sendChatMessage(prompt)
                                    coroutineScope.launch {
                                        lazyListState.animateScrollToItem(history.size)
                                    }
                                }
                                .padding(8.dp)
                        ) {
                            Text(
                                text = prompt,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = CyberTextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            items(history) { chatMsg ->
                ChatBubble(
                    chatMsg = chatMsg,
                    onCopyToClipboard = {
                        clipboardManager.setText(AnnotatedString(chatMsg.content))
                        Toast.makeText(context, "Solution Copied!", Toast.LENGTH_SHORT).show()
                    },
                    onSaveItemToVault = {
                        viewModel.saveChatSnippetToVault(
                            title = "RAWAN AI Code snippet",
                            chatMsg = chatMsg
                        )
                        Toast.makeText(context, "Saved to Local Vault!", Toast.LENGTH_SHORT).show()
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (isChatLoading) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = CyberPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "RAWAN AI thinking...",
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            color = CyberTextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Message input dock
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberInputDock, RoundedCornerShape(32.dp))
                .border(2.dp, Color(0xFF1E293B), RoundedCornerShape(32.dp))
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = inputMsg,
                onValueChange = { inputMsg = it },
                placeholder = { Text("Enter code or command...", color = CyberTextSecondary, fontSize = 14.sp) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = CyberTextPrimary,
                    unfocusedTextColor = CyberTextPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field"),
                maxLines = 3,
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (inputMsg.isNotBlank()) {
                            viewModel.sendChatMessage(inputMsg)
                            inputMsg = ""
                            coroutineScope.launch {
                                lazyListState.animateScrollToItem(history.size)
                            }
                        }
                    }
                )
            )

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CyberPrimary)
                    .clickable {
                        if (inputMsg.isNotBlank()) {
                            viewModel.sendChatMessage(inputMsg)
                            inputMsg = ""
                            coroutineScope.launch {
                                lazyListState.animateScrollToItem(history.size)
                            }
                        }
                    }
                    .testTag("chat_send_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "↗",
                    color = Color.Black,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ChatBubble(
    chatMsg: ChatMessage,
    onCopyToClipboard: () -> Unit,
    onSaveItemToVault: () -> Unit
) {
    val isUser = chatMsg.sender == "USER"
    val bubbleColor = if (isUser) CyberPrimary.copy(alpha = 0.2f) else CyberSurfaceVariant
    val borderColor = if (isUser) CyberPrimary else CyberPrimary.copy(alpha = 0.2f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = if (isUser) 40.dp else 0.dp, end = if (isUser) 0.dp else 40.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 4.dp)
        ) {
            Icon(
                imageVector = if (isUser) Icons.Default.Home else Icons.Default.Build,
                contentDescription = null,
                tint = if (isUser) CyberPrimary else CyberSecondary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isUser) "DEVELOPER USER" else "RAWAN CORE L37",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = if (isUser) CyberPrimary else CyberSecondary
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = if (isUser) 12.dp else 0.dp, topEnd = if (isUser) 0.dp else 12.dp, bottomStart = 12.dp, bottomEnd = 12.dp))
                .background(bubbleColor)
                .border(2.dp, borderColor, RoundedCornerShape(topStart = if (isUser) 12.dp else 0.dp, topEnd = if (isUser) 0.dp else 12.dp, bottomStart = 12.dp, bottomEnd = 12.dp))
                .padding(12.dp)
        ) {
            Column {
                MarkdownText(text = chatMsg.content)
                
                if (!isUser) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = CyberPrimary.copy(alpha = 0.15f), thickness = 1.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(onClick = onSaveItemToVault) {
                            Icon(Icons.Default.Favorite, contentDescription = "Add to local Vault", tint = CyberTertiary, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onCopyToClipboard) {
                            Icon(Icons.Default.Share, contentDescription = "Copy solution block", tint = CyberSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}


// ------ AUDITOR DESK SCREEN ------
@Composable
fun AuditorDesk(viewModel: RawanViewModel) {
    val context = LocalContext.current
    val inputCode by viewModel.inputCode.collectAsStateWithLifecycle()
    val auditorMode by viewModel.auditorMode.collectAsStateWithLifecycle()
    val isAuditing by viewModel.isAuditing.collectAsStateWithLifecycle()
    val auditResult by viewModel.auditResult.collectAsStateWithLifecycle()
    
    var showSaveDialog by remember { mutableStateOf(false) }
    var saveTitle by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("auditor_workspace")
    ) {
        item {
            Text(
                text = "AUDIT MODE CHANNELS",
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = CyberSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            // Selector row segment for security/performance/architect modes
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AuditorModeButton(
                    label = "SECURITY",
                    icon = Icons.Default.Lock,
                    selected = auditorMode == AuditorMode.SECURITY,
                    accentColor = CyberGreenSecure,
                    onClick = { viewModel.setAuditorMode(AuditorMode.SECURITY) },
                    modifier = Modifier.weight(1f).testTag("mode_security")
                )
                AuditorModeButton(
                    label = "PERFORMANCE",
                    icon = Icons.Default.Warning,
                    selected = auditorMode == AuditorMode.PERFORMANCE,
                    accentColor = CyberOrangeWarning,
                    onClick = { viewModel.setAuditorMode(AuditorMode.PERFORMANCE) },
                    modifier = Modifier.weight(1f).testTag("mode_performance")
                )
                AuditorModeButton(
                    label = "ARCHITECT",
                    icon = Icons.Default.Build,
                    selected = auditorMode == AuditorMode.ARCHITECT,
                    accentColor = CyberPrimary,
                    onClick = { viewModel.setAuditorMode(AuditorMode.ARCHITECT) },
                    modifier = Modifier.weight(1f).testTag("mode_architect")
                )
            }

            Text(
                text = "SUBMIT PAYLOAD / SPECIFICATION",
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = CyberSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = inputCode,
                onValueChange = { viewModel.updateInputCode(it) },
                placeholder = {
                    Text(
                        text = when (auditorMode) {
                            AuditorMode.SECURITY -> "Paste Kotlin execution block, configuration or REST controllers to audit..."
                            AuditorMode.PERFORMANCE -> "Paste loops, algorithms, Room queries, or high latency code to calculate Big-O..."
                            AuditorMode.ARCHITECT -> "Enter system specifications (e.g., 'A chat app with local SQLite cache')..."
                        },
                        fontSize = 13.sp,
                        color = CyberTextSecondary
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .testTag("auditor_input_box"),
                shape = RoundedCornerShape(16.dp),
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace, color = CyberTextPrimary),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberPrimary,
                    unfocusedBorderColor = CyberSurfaceVariant,
                    focusedContainerColor = CyberSurface,
                    unfocusedContainerColor = CyberSurface
                ),
                maxLines = 10
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Trigger action audit button with animated logic
            Button(
                onClick = { viewModel.performAudit() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("audit_trigger_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when (auditorMode) {
                        AuditorMode.SECURITY -> CyberGreenSecure
                        AuditorMode.PERFORMANCE -> CyberOrangeWarning
                        AuditorMode.ARCHITECT -> CyberPrimary
                    }
                ),
                shape = RoundedCornerShape(16.dp),
                enabled = !isAuditing
            ) {
                if (isAuditing) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AUDITING SYSTEM...", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                } else {
                    Icon(
                        imageVector = when (auditorMode) {
                            AuditorMode.SECURITY -> Icons.Default.Lock
                            AuditorMode.PERFORMANCE -> Icons.Default.Warning
                            AuditorMode.ARCHITECT -> Icons.Default.Build
                        },
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "LAUNCH ${auditorMode.name} ENGINE",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Output review panel
        if (auditResult != null || isAuditing) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AUDIT ANALYSIS REPORT",
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = CyberSecondary,
                        fontSize = 12.sp
                    )
                    
                    if (auditResult != null && !isAuditing) {
                        Button(
                            onClick = { 
                                saveTitle = ""
                                showSaveDialog = true 
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberTertiary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("save_report_button")
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("SAVE TO VAULT", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .clip(RoundedCornerShape(24.dp))
                        .background(CyberSurface)
                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(24.dp))
                        .padding(16.dp)
                        .testTag("audit_report_view")
                ) {
                    if (isAuditing) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = CyberSecondary, modifier = Modifier.size(50.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "RAWAN SECURE AUDITOR DEPLOYING...",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = CyberTextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Column {
                            MarkdownText(text = auditResult ?: "")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }

    // Vault Save Dialog
    if (showSaveDialog) {
        Dialog(onDismissRequest = { showSaveDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberSurface),
                border = BorderStroke(1.dp, CyberPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "ARCHIVE REPORT",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = CyberSecondary,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = saveTitle,
                        onValueChange = { saveTitle = it },
                        placeholder = { Text("Title of this save (e.g. SQLite design)", color = CyberTextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberPrimary,
                            unfocusedBorderColor = CyberSurfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("vault_save_title_input")
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showSaveDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberSurfaceVariant),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("CANCEL", color = CyberTextPrimary, fontFamily = FontFamily.Monospace)
                        }
                        Button(
                            onClick = {
                                viewModel.saveAuditToVault(saveTitle)
                                showSaveDialog = false
                                Toast.makeText(context, "Saved Successfully!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                            modifier = Modifier.weight(1f).testTag("vault_save_confirm")
                        ) {
                            Text("SAVE", color = Color.White, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AuditorModeButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (selected) accentColor.copy(alpha = 0.15f) else CyberSurface
    val borderColor = if (selected) accentColor else CyberSurfaceVariant

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .border(2.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accentColor else CyberTextSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = if (selected) CyberTextPrimary else CyberTextSecondary
            )
        }
    }
}


// ------ OFFLINE SAVED VAULT SCREEN ------
@Composable
fun SavedVault(viewModel: RawanViewModel) {
    val context = LocalContext.current
    val savedItems by viewModel.savedItems.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    val clipboardManager = LocalClipboardManager.current

    var activeReportDetail by remember { mutableStateOf<RawanSavedEntity?>(null) }

    val filteredItems = savedItems.filter {
        it.title.contains(searchQuery, ignoreCase = true) || 
        it.outputResponse.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search through indexed archives...", color = CyberTextSecondary, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CyberSecondary) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberPrimary,
                unfocusedBorderColor = CyberSurfaceVariant,
                focusedContainerColor = CyberSurface,
                unfocusedContainerColor = CyberSurface,
                focusedTextColor = CyberTextPrimary,
                unfocusedTextColor = CyberTextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("vault_search_box")
                .padding(bottom = 16.dp)
        )

        if (filteredItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = CyberPrimary.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (searchQuery.isNotBlank()) "No records search matches." else "Vault index currently empty.\nDeploy auditing or save prompt chats.",
                        color = CyberTextSecondary,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("vault_records_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredItems) { item ->
                    VaultCard(
                        entity = item,
                        onClick = { activeReportDetail = item },
                        onDelete = {
                            viewModel.deleteItem(item.id)
                            Toast.makeText(context, "Removed from Vault!", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }

    // Detail Expand View Bottom Sheet Dialog
    if (activeReportDetail != null) {
        val detail = activeReportDetail!!
        Dialog(onDismissRequest = { activeReportDetail = null }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberSurface),
                border = BorderStroke(2.dp, CyberPrimary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f)
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(
                                        when (detail.type) {
                                            "SECURITY" -> CyberGreenSecure
                                            "PERFORMANCE" -> CyberOrangeWarning
                                            "BLUEPRINT" -> CyberPrimary
                                            else -> CyberSecondary
                                        }
                                    )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = detail.type,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextSecondary
                            )
                        }

                        IconButton(onClick = { activeReportDetail = null }) {
                            Icon(Icons.Default.Delete, contentDescription = "Close description modal", tint = CyberTertiary)
                        }
                    }

                    Text(
                        text = detail.title,
                        fontFamily = FontFamily.Monospace,
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    Divider(color = CyberSurfaceVariant)

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 12.dp)
                            .testTag("vault_detail_content")
                    ) {
                        if (detail.inputCode.isNotBlank() && detail.inputCode != "Saved chat exchange with RAWAN AI") {
                            item {
                                Text(
                                    text = "ORIGINAL SOURCE INPUT:",
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = CyberSecondary,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(CyberSurfaceVariant)
                                        .border(1.dp, CyberPrimary.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = detail.inputCode,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        color = CyberTextPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }

                        item {
                            Text(
                                text = "RAWAN AI ANALYSIS REPORT:",
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = CyberSecondary,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            MarkdownText(text = detail.outputResponse)
                        }
                    }

                    Divider(color = CyberSurfaceVariant)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { activeReportDetail = null },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberSurfaceVariant),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("DISMISS", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(detail.outputResponse))
                                Toast.makeText(context, "Solution copied to clipboard!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                            modifier = Modifier.weight(1.5f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("COPY SOLUTION", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VaultCard(
    entity: RawanSavedEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val indicatorColor = when (entity.type) {
        "SECURITY" -> CyberGreenSecure
        "PERFORMANCE" -> CyberOrangeWarning
        "BLUEPRINT" -> CyberPrimary
        else -> CyberSecondary
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(indicatorColor)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entity.title,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = CyberTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Ref: ${entity.type} • Tap to view analysis",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = CyberTextSecondary
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete from vault",
                    tint = CyberTertiary.copy(alpha = 0.8f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// ------ LIGHTWEIGHT MARKDOWN TO COMPOSE PARSER ------
@Composable
fun MarkdownText(text: String, modifier: Modifier = Modifier) {
    val lines = text.split("\n")
    Column(modifier = modifier) {
        lines.forEach { line ->
            when {
                // Headers 1
                line.startsWith("# ") -> {
                    Text(
                        text = line.removePrefix("# "),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = CyberSecondary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                // Headers 2
                line.startsWith("## ") -> {
                    Text(
                        text = line.removePrefix("## "),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = CyberPrimary,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
                // Code Blocks starts (simplification)
                line.startsWith("```") -> {
                    // Skip or render decorative dividing terminal bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(Brush.horizontalGradient(listOf(CyberPrimary, CyberSecondary)))
                            .padding(vertical = 4.dp)
                    )
                }
                // Bullet List items
                line.startsWith("* ") || line.startsWith("- ") -> {
                    val cleanText = line.removePrefix("* ").removePrefix("- ")
                    Row(modifier = Modifier.padding(start = 8.dp, top = 2.dp, bottom = 2.dp)) {
                        Text(
                            text = "• ",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = CyberSecondary,
                            fontSize = 13.sp
                        )
                        Text(
                            text = cleanText,
                            fontFamily = FontFamily.Monospace,
                            color = CyberTextPrimary,
                            fontSize = 13.sp
                        )
                    }
                }
                // Code inline highlighting (surrounded by `)
                line.contains("`") -> {
                    // Try to render simple rich text with generic highlights
                    Text(
                        text = line,
                        fontFamily = FontFamily.Monospace,
                        color = CyberTextPrimary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
                // Standard text line
                else -> {
                    if (line.isNotBlank()) {
                        Text(
                            text = line,
                            fontFamily = FontFamily.Monospace,
                            color = CyberTextPrimary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
