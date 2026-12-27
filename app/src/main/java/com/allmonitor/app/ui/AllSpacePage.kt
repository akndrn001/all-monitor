package com.allmonitor.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.InputChip
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.AttachFile
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.allmonitor.app.AllSpace
import com.allmonitor.app.SpaceMessage
import com.allmonitor.app.SpaceStatus

@Composable
fun AllSpacePage(
    space: AllSpace,
    accounts: List<MuseAccount>,
    onOpenAccount: (MuseAccount) -> Unit,
    onAddAccountClick: () -> Unit
) {
    val eligible = space.eligible(accounts)
    val members = space.participants(accounts)
    var draft by rememberSaveable { mutableStateOf("") }
    var rounds by rememberSaveable { mutableIntStateOf(1) }
    val listState = rememberLazyListState()
    val last = space.messages.lastOrNull()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        space.addFiles(uris)
    }

    LaunchedEffect(space.messages.size, last?.text?.length) {
        if (space.messages.isNotEmpty()) listState.scrollToItem(space.messages.lastIndex, Int.MAX_VALUE / 2)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(bottom = 76.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("All Space", style = MaterialTheme.typography.headlineSmall, color = MuseColors.TextPrimary)
                Text(
                    text = if (space.running) "Para AI sedang menjawab…" else "${members.size} AI ikut diskusi",
                    style = MaterialTheme.typography.bodySmall,
                    color = MuseColors.TextSecondary
                )
            }
            if (space.messages.isNotEmpty()) {
                RoundButton(Icons.Rounded.DeleteOutline, "Hapus obrolan", MuseColors.SurfaceWhite, MuseColors.TextPrimary) {
                    space.clear()
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            eligible.forEach { account ->
                val selected = members.any { it.id == account.id }
                FilterChip(
                    selected = selected,
                    enabled = !space.running,
                    onClick = { space.toggleParticipant(account.id) },
                    label = { Text(account.label, maxLines = 1) },
                    leadingIcon = if (selected) {
                        { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (space.messages.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Forum, contentDescription = null, tint = MuseColors.Accent, modifier = Modifier.size(40.dp))
                        Text(
                            text = if (eligible.isEmpty()) "Belum ada AI yang aktif" else "Mulai diskusi",
                            style = MaterialTheme.typography.titleMedium,
                            color = MuseColors.TextPrimary
                        )
                        Text(
                            text = if (eligible.isEmpty()) {
                                "Tambah akun AI, atau nyalakan saklarnya di halaman Akun."
                            } else {
                                "Kirim satu pesan. Semua AI yang dicentang menjawab, lalu saling menanggapi. Pastikan tiap akun sudah login."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MuseColors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        if (eligible.isEmpty()) {
                            TextButton(onClick = onAddAccountClick) { Text("Tambah akun AI") }
                        }
                    }
                }
            }
            items(space.messages, key = { it.id }) { message ->
                SpaceBubble(message, accounts.firstOrNull { it.id == message.accountId }, onOpenAccount)
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (members.size >= 2) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Saling balas", style = MaterialTheme.typography.labelMedium, color = MuseColors.TextSecondary)
                    listOf(0 to "Mati", 1 to "1x", 2 to "2x").forEach { (value, label) ->
                        FilterChip(selected = rounds == value, onClick = { rounds = value }, label = { Text(label) })
                    }
                    Box(modifier = Modifier.weight(1f))
                    if (!space.running && space.latestReplies(members).size >= 2) {
                        TextButton(onClick = { space.continueDiscussion(members) }) { Text("Lanjutkan") }
                    }
                }
            }
            if (space.files.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    space.files.forEach { item ->
                        InputChip(
                            selected = true,
                            onClick = { space.removeFile(item) },
                            label = {
                                Text(item.name, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 160.dp))
                            },
                            trailingIcon = {
                                Icon(Icons.Rounded.Close, contentDescription = "Hapus ${item.name}", modifier = Modifier.size(16.dp))
                            }
                        )
                    }
                }
            }
            val status = if (space.preparing) "Menyiapkan file…" else space.notice
            if (status != null) {
                Text(status, style = MaterialTheme.typography.bodySmall, color = MuseColors.TextSecondary)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RoundButton(Icons.Rounded.AttachFile, "Lampirkan file", MuseColors.AccentSoft, MuseColors.AccentText) {
                    if (!space.running) picker.launch(arrayOf("*/*"))
                }
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.weight(1f).heightIn(max = 140.dp),
                    placeholder = { Text("Pesan untuk semua AI", maxLines = 1) },
                    shape = RoundedCornerShape(20.dp),
                    maxLines = 4
                )
                if (space.running) {
                    RoundButton(Icons.Rounded.Stop, "Hentikan", MuseColors.StatusDanger, Color.White) { space.stop() }
                } else {
                    val canSend = (draft.isNotBlank() || space.files.isNotEmpty()) && members.isNotEmpty() && !space.preparing
                    RoundButton(
                        Icons.AutoMirrored.Rounded.Send,
                        "Kirim",
                        if (canSend) MuseColors.Accent else MuseColors.SurfaceMuted,
                        if (canSend) Color.White else MuseColors.TextMuted
                    ) {
                        if (canSend) {
                            space.send(draft, members, if (members.size >= 2) rounds else 0)
                            draft = ""
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoundButton(icon: ImageVector, label: String, color: Color, tint: Color, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = CircleShape, color = color, modifier = Modifier.size(48.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SpaceBubble(message: SpaceMessage, account: MuseAccount?, onOpenAccount: (MuseAccount) -> Unit) {
    val mine = message.accountId == null
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (mine) Arrangement.End else Arrangement.spacedBy(8.dp)
    ) {
        if (!mine && account != null) PlatformBadge(platform = account.platform, size = 32.dp)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (mine) MuseColors.Accent else MuseColors.SurfaceWhite,
            border = if (mine) null else BorderStroke(1.dp, MuseColors.BorderSubtle),
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (!mine) {
                    Text(
                        text = message.author,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MuseColors.AccentText
                    )
                }
                if (message.text.isNotBlank()) {
                    SelectionContainer {
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = when {
                                mine -> Color.White
                                message.status == SpaceStatus.FAILED -> MuseColors.StatusDangerText
                                else -> MuseColors.TextPrimary
                            }
                        )
                    }
                }
                if (message.status == SpaceStatus.PENDING) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        Text("Sedang menulis…", style = MaterialTheme.typography.bodySmall, color = MuseColors.TextMuted)
                    }
                }
                if (message.status == SpaceStatus.FAILED && account != null) {
                    Text(
                        text = "Buka akun",
                        style = MaterialTheme.typography.labelLarge,
                        color = MuseColors.AccentText,
                        modifier = Modifier.clickable { onOpenAccount(account) }.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}
