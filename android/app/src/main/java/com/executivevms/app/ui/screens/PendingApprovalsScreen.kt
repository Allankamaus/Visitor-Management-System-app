package com.executivevms.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.executivevms.app.data.VmsUiState
import com.executivevms.app.model.PendingRequest
import com.executivevms.app.theme.ExecutiveVmsTheme
import com.executivevms.app.theme.VmsColors

@Composable
fun PendingApprovalsScreen(
    uiState: VmsUiState,
    onApprove: (String) -> Unit,
    onDecline: (String) -> Unit,
    onAddNote: (String, String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("all") }
    var noteTargetId by remember { mutableStateOf<String?>(null) }
    var noteDraft by remember { mutableStateOf("") }

    val filtered = remember(uiState.pendingRequests, search, activeFilter) {
        uiState.pendingRequests.filter { req ->
            val matchesFilter = activeFilter == "all" || req.category == activeFilter
            val matchesSearch = search.isBlank() ||
                req.fullName.contains(search, ignoreCase = true) ||
                req.hostName.contains(search, ignoreCase = true) ||
                req.id.contains(search, ignoreCase = true)
            matchesFilter && matchesSearch
        }
    }

    if (noteTargetId != null) {
        AlertDialog(
            onDismissRequest = { noteTargetId = null },
            title = { Text("Internal Security Note (#$noteTargetId)") },
            text = {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    placeholder = { Text("Identity badge verified against manifest...") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    noteTargetId?.let { onAddNote(it, noteDraft) }
                    noteDraft = ""
                    noteTargetId = null
                }) {
                    Text("Save Note")
                }
            },
            dismissButton = {
                TextButton(onClick = { noteTargetId = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VmsColors.Surface),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VmsColors.SurfaceContainerLow)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("QUEUE STATUS", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VmsColors.OnSurfaceVariant)
                        Surface(color = VmsColors.SecondaryContainer, shape = RoundedCornerShape(999.dp)) {
                            Text(
                                "${uiState.pendingRequests.size} Awaiting Action",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = VmsColors.OnSecondaryFixed,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text("Live Syncing", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = VmsColors.Secondary)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search visitor, host, department...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = VmsColors.SurfaceContainer,
                            unfocusedContainerColor = VmsColors.SurfaceContainer,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val chips = listOf(
                            "all" to "All Pending (${uiState.pendingRequests.size})",
                            "host" to "Awaiting Host (${uiState.pendingRequests.count { it.category == "host" }})",
                            "security" to "Security Review (${uiState.pendingRequests.count { it.category == "security" }})"
                        )
                        chips.forEach { (key, label) ->
                            val selected = activeFilter == key
                            Surface(
                                color = if (selected) VmsColors.Primary else VmsColors.SurfaceContainer,
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.clickable { activeFilter = key }
                            ) {
                                Text(
                                    label,
                                    color = if (selected) Color.White else VmsColors.OnSurfaceVariant,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { req ->
            PendingRequestCard(
                request = req,
                onApprove = { onApprove(req.id) },
                onDecline = { onDecline(req.id) },
                onAddNoteClick = { noteTargetId = req.id }
            )
        }
    }
}

@Composable
private fun PendingRequestCard(
    request: PendingRequest,
    onApprove: () -> Unit,
    onDecline: () -> Unit,
    onAddNoteClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("#${request.id}", style = MaterialTheme.typography.headlineSmall)
                Surface(
                    color = if (request.category == "security") VmsColors.ErrorContainer else VmsColors.SecondaryContainer,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        request.statusLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (request.category == "security") VmsColors.OnErrorContainer else VmsColors.OnSecondaryFixed,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Text(request.submittedAgo, fontSize = 11.sp, color = VmsColors.OnSurfaceVariant)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(VmsColors.SurfaceContainerHigh)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("VISITOR DETAILS", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VmsColors.Secondary)
            Text(
                request.badgeLabel,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (request.category == "security") VmsColors.Error else VmsColors.Primary
            )
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Name", modifier = Modifier.weight(0.35f), fontSize = 13.sp, color = VmsColors.Secondary)
                Row(
                    modifier = Modifier.weight(0.65f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (request.avatarUrl != null) {
                        AsyncImage(
                            model = request.avatarUrl,
                            contentDescription = request.fullName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                        )
                    }
                    Column {
                        Text(request.fullName, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        request.roleTitle?.let {
                            Text(it, fontSize = 11.sp, color = VmsColors.Secondary)
                        }
                    }
                }
            }
            HorizontalDivider(color = VmsColors.SurfaceContainerHigh)
            KeyValRow("Email", request.email)
            HorizontalDivider(color = VmsColors.SurfaceContainerHigh)
            KeyValRow("Mobile", request.mobile)
            HorizontalDivider(color = VmsColors.SurfaceContainerHigh)
            KeyValRow("Purpose", listOfNotNull(request.purpose, request.purposeDetail).joinToString(" • "))
            HorizontalDivider(color = VmsColors.SurfaceContainerHigh)
            KeyValRow("Date & Time", request.dateTime)

            if (request.id == "VR-84029") {
                HorizontalDivider(color = VmsColors.SurfaceContainerHigh)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text("Signature", modifier = Modifier.weight(0.35f), fontSize = 13.sp, color = VmsColors.Secondary)
                    Box(
                        modifier = Modifier
                            .weight(0.65f)
                            .height(54.dp)
                            .background(VmsColors.SurfaceContainerLow, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val path = Path().apply {
                                moveTo(size.width * 0.08f, size.height * 0.7f)
                                cubicTo(size.width * 0.2f, size.height * 0.1f, size.width * 0.35f, size.height * 0.9f, size.width * 0.5f, size.height * 0.45f)
                                cubicTo(size.width * 0.65f, size.height * 0.15f, size.width * 0.78f, size.height * 0.8f, size.width * 0.92f, size.height * 0.45f)
                            }
                            drawPath(path, Color.Black, style = Stroke(4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        }
                        Text(
                            "VERIFIED TOKEN",
                            fontSize = 9.sp,
                            color = VmsColors.Outline,
                            modifier = Modifier.align(Alignment.BottomEnd)
                        )
                    }
                }
            }

            request.hardwareAssets?.let {
                HorizontalDivider(color = VmsColors.SurfaceContainerHigh)
                KeyValRow("Hardware Assets", it)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(VmsColors.SurfaceContainerHigh)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("HOST OVERVIEW", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VmsColors.Secondary)
            request.hostEmpId?.let { Text(it, fontSize = 11.sp, color = VmsColors.Secondary) }
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            KeyValRow("Host", request.hostName)
            request.hostDepartment?.let {
                HorizontalDivider(color = VmsColors.SurfaceContainerHigh)
                KeyValRow("Department", it)
            }
            request.hostJobTitle?.let {
                HorizontalDivider(color = VmsColors.SurfaceContainerHigh)
                KeyValRow("Job Title", it)
            }
            request.hostAddress?.let {
                HorizontalDivider(color = VmsColors.SurfaceContainerHigh)
                KeyValRow("Address", it)
            }
        }

        if (request.internalNotes.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .fillMaxWidth()
                    .background(VmsColors.SurfaceContainerLow, RoundedCornerShape(6.dp))
                    .padding(10.dp)
            ) {
                request.internalNotes.forEach { note ->
                    Text("Note: $note", fontSize = 12.sp, color = VmsColors.Secondary)
                }
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onDecline,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VmsColors.SurfaceContainer,
                        contentColor = VmsColors.OnSurfaceVariant
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Decline")
                }
                Button(
                    onClick = onApprove,
                    colors = ButtonDefaults.buttonColors(containerColor = VmsColors.Primary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Approve Pass")
                }
            }
            TextButton(
                onClick = onAddNoteClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("ADD INTERNAL SECURITY NOTE", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun KeyValRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(label, modifier = Modifier.weight(0.35f), fontSize = 13.sp, color = VmsColors.Secondary)
        Text(value, modifier = Modifier.weight(0.65f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PreviewPendingApprovalsScreen() {
    ExecutiveVmsTheme {
        PendingApprovalsScreen(
            uiState = VmsUiState(),
            onApprove = {},
            onDecline = {},
            onAddNote = { _, _ -> }
        )
    }
}
