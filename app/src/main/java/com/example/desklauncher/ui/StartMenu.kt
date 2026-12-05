package com.example.desklauncher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desklauncher.model.AppKind
import com.example.desklauncher.model.Entry
import com.example.desklauncher.model.key

@Composable
fun StartMenu(entries: List<Entry>, onEntry: (Entry) -> Unit, modifier: Modifier = Modifier) {
    val pal = LocalPal.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, entries) {
        val q = query.trim()
        if (q.isEmpty()) entries else entries.filter { it.label.contains(q, ignoreCase = true) }
    }
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier
            .width(320.dp)
            .heightIn(max = 480.dp)
            .fillMaxHeight()
            .clip(shape)
            .background(pal.menu)
            .border(1.dp, pal.border, shape)
            .padding(12.dp)
    ) {
        // Champ de recherche
        BasicTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            textStyle = TextStyle(color = pal.text, fontSize = 15.sp),
            cursorBrush = SolidColor(pal.accent),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { filtered.firstOrNull()?.let(onEntry) }),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(pal.field)
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Txt("🔍", size = 14.sp)
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.weight(1f)) {
                        if (query.isEmpty()) Txt("Rechercher une app…", color = pal.sub, size = 15.sp)
                        inner()
                    }
                }
            },
        )
        Spacer(Modifier.height(10.dp))
        Txt(
            "Applications (${filtered.size})",
            color = pal.sub,
            size = 11.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
        )

        if (filtered.isEmpty()) {
            Txt("Aucun résultat", color = pal.sub, modifier = Modifier.padding(8.dp))
        }
        LazyColumn(Modifier.weight(1f)) {
            items(filtered, key = { it.key }) { e ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onEntry(e) }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EntryIcon(e, 36.dp)
                    Spacer(Modifier.width(12.dp))
                    Txt(e.label, modifier = Modifier.weight(1f), maxLines = 1, size = 15.sp)
                    if (e is Entry.Native) Txt("mini-app", color = pal.sub, size = 11.sp)
                }
            }
        }
    }
}
