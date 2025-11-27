package io.grantkit.android.ui.grants

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.grantkit.android.data.Grant
import io.grantkit.android.data.Response
import io.grantkit.android.data.SupabaseManager
import io.grantkit.android.ui.theme.*
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrantDetailScreen(
    grantId: String,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var grant by remember { mutableStateOf<Grant?>(null) }
    var responses by remember { mutableStateOf<List<Response>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showMenu by remember { mutableStateOf(false) }

    fun loadGrant() {
        scope.launch {
            isLoading = true
            grant = SupabaseManager.getGrant(grantId)
            responses = SupabaseManager.getResponses(grantId)
            isLoading = false
        }
    }

    LaunchedEffect(grantId) {
        loadGrant()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = grant?.name ?: "Loading...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Archive/Restore button
                    grant?.let { g ->
                        if (g.isArchived) {
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        SupabaseManager.restoreGrant(grantId)
                                        Toast.makeText(context, "Grant restored", Toast.LENGTH_SHORT).show()
                                        onBack()
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Restore, contentDescription = "Restore")
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        SupabaseManager.archiveGrant(grantId)
                                        Toast.makeText(context, "Grant archived", Toast.LENGTH_SHORT).show()
                                        onBack()
                                    }
                                }
                            ) {
                                Icon(Icons.Outlined.Archive, contentDescription = "Archive")
                            }
                        }
                    }

                    // Links menu
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More")
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            grant?.solicitationUrl?.let { url ->
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Description, null, Modifier.size(20.dp))
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text("Open Solicitation")
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }
                                )
                            }
                            grant?.repoUrl?.let { url ->
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Code, null, Modifier.size(20.dp))
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text("Open Repository")
                                        }
                                    },
                                    onClick = {
                                        showMenu = false
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (grant == null) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Grant not found")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header card
                    item {
                        GrantHeaderCard(grant = grant!!)
                    }

                    // Responses section
                    if (responses.isNotEmpty()) {
                        item {
                            Text(
                                text = "Application Responses",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }

                        items(responses) { response ->
                            ResponseCard(
                                response = response,
                                context = context
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GrantHeaderCard(grant: Grant) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 } }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = grant.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = grant.foundation,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    grant.program?.let { program ->
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = program,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                grant.amountRequested?.let { amount ->
                    StatItem(
                        label = "Requested",
                        value = currencyFormat.format(amount)
                    )
                }
                grant.durationYears?.let { years ->
                    StatItem(
                        label = "Duration",
                        value = "$years years"
                    )
                }
                grant.deadline?.let { deadline ->
                    StatItem(
                        label = "Deadline",
                        value = deadline
                    )
                }
                StatItem(
                    label = "Status",
                    value = grant.status.replaceFirstChar { it.uppercase() }
                )
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ResponseCard(
    response: Response,
    context: Context
) {
    val (borderColor, statusText) = when {
        response.isOverLimit -> Error to "Over Limit"
        response.wordCount == 0 -> Warning to "Empty"
        else -> Primary500 to "Draft"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = response.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                // Copy button
                IconButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Response", response.content ?: ""))
                        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Icon(
                        Icons.Outlined.ContentCopy,
                        contentDescription = "Copy",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Progress bar
            if (response.wordLimit != null || response.charLimit != null) {
                val limitText = if (response.wordLimit != null) {
                    "${response.wordCount} / ${response.wordLimit} words"
                } else {
                    "${response.charCount} / ${response.charLimit} chars"
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = limitText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${response.percentage.toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                LinearProgressIndicator(
                    progress = { (response.percentage / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = borderColor,
                    trackColor = borderColor.copy(alpha = 0.15f),
                    drawStopIndicator = {}
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Status chip
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = borderColor.copy(alpha = 0.15f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = when {
                            response.isOverLimit -> Icons.Default.Warning
                            response.wordCount == 0 -> Icons.Outlined.Circle
                            else -> Icons.Default.CheckCircle
                        },
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = borderColor
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = borderColor
                    )
                }
            }
        }
    }
}
