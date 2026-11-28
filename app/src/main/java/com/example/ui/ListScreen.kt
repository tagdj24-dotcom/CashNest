package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NoteEntity
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.LightGreenBorder
import com.example.ui.theme.LightGreenCard
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextSecondary

@Composable
fun ListScreen(
  notes: List<NoteEntity>,
  onAddNote: (String) -> Unit,
  onToggleNote: (NoteEntity) -> Unit,
  onDeleteNote: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  var noteInput by rememberSaveable { mutableStateOf("") }
  var errorText by rememberSaveable { mutableStateOf<String?>(null) }

  val doneCount = notes.count { it.isDone }
  val remainingCount = notes.size - doneCount

  Column(
    modifier = modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top dark green summary card
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = EmeraldPrimary),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "আমার তালিকা",
                style = MaterialTheme.typography.headlineSmall,
                color = PureWhite,
              )
              Text(
                text =
                  if (notes.isEmpty()) "বাজার ও দৈনন্দিন কাজের নোট লিখুন"
                  else "$remainingCount টি বাকি • $doneCount টি সম্পন্ন",
                style = MaterialTheme.typography.bodyMedium,
                color = PureWhite.copy(alpha = 0.90f),
              )
            }
            Surface(
              color = PureWhite.copy(alpha = 0.20f),
              shape = CircleShape,
              modifier = Modifier.size(46.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.Checklist,
                  contentDescription = "আমার তালিকা",
                  tint = PureWhite,
                  modifier = Modifier.size(24.dp),
                )
              }
            }
          }
        }
      }

      // Add New Note Box
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = PureWhite),
          border = BorderStroke(1.dp, LightGreenBorder),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "নতুন বাজার বা নোট লিখুন",
              style = MaterialTheme.typography.titleMedium,
              color = EmeraldDeep,
            )

            OutlinedTextField(
              value = noteInput,
              onValueChange = {
                noteInput = it
                errorText = null
              },
              label = { Text("তালিকা / নোট", color = EmeraldDeep) },
              placeholder = {
                Text(
                  "যেমন: চাল ৫ কেজি, ডাল ১ কেজি, তেল ১ লিটার",
                  color = TextSecondary,
                )
              },
              minLines = 2,
              maxLines = 4,
              keyboardOptions =
                KeyboardOptions(
                  capitalization = KeyboardCapitalization.Sentences,
                  imeAction = ImeAction.Done,
                ),
              shape = RoundedCornerShape(14.dp),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedTextColor = Color.Black,
                  unfocusedTextColor = Color.Black,
                  focusedContainerColor = PureWhite,
                  unfocusedContainerColor = PureWhite,
                  focusedBorderColor = EmeraldPrimary,
                  unfocusedBorderColor = LightGreenBorder,
                  cursorColor = EmeraldPrimary,
                ),
              modifier = Modifier.fillMaxWidth().testTag("note_input"),
            )

            if (errorText != null) {
              Text(
                text = errorText!!,
                style = MaterialTheme.typography.bodyMedium,
                color = ExpenseRed,
              )
            }

            Button(
              onClick = {
                val clean = noteInput.trim()
                if (clean.isEmpty()) {
                  errorText = "অনুগ্রহ করে তালিকায় কিছু লিখুন"
                } else {
                  onAddNote(clean)
                  noteInput = ""
                  errorText = null
                }
              },
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = EmeraldPrimary,
                  contentColor = PureWhite,
                ),
              modifier = Modifier.fillMaxWidth().height(52.dp).testTag("add_note_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "যোগ করুন",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }

      // Note list header
      item {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "সব তালিকা",
            style = MaterialTheme.typography.titleMedium,
            color = EmeraldDeep,
          )
          Surface(
            color = LightGreenCard,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, LightGreenBorder),
          ) {
            Text(
              text = "${notes.size} টি",
              style = MaterialTheme.typography.labelMedium,
              color = EmeraldDeep,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }

      if (notes.isEmpty()) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = LightGreenCard.copy(alpha = 0.65f)),
            border = BorderStroke(1.dp, LightGreenBorder),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Surface(
                color = PureWhite,
                shape = CircleShape,
                modifier = Modifier.size(48.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.Checklist,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(24.dp),
                  )
                }
              }
              Text(
                text = "তালিকা এখনো খালি",
                style = MaterialTheme.typography.titleMedium,
                color = EmeraldDeep,
              )
              Text(
                text = "উপরে বাজারের জিনিস বা দরকারি নোট লিখে যোগ করুন।",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
              )
            }
          }
        }
      } else {
        items(items = notes, key = { it.id }) { note ->
          NoteItemCard(
            note = note,
            onToggle = { onToggleNote(note) },
            onDelete = { onDeleteNote(note.id) },
          )
        }
      }

      item { Spacer(modifier = Modifier.height(8.dp)) }
    }
  }
}

@Composable
private fun NoteItemCard(
  note: NoteEntity,
  onToggle: () -> Unit,
  onDelete: () -> Unit,
) {
  Card(
    modifier =
      Modifier.fillMaxWidth()
        .testTag("note_item_${note.id}")
        .clickable(onClick = onToggle),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = PureWhite),
    border = BorderStroke(1.dp, LightGreenBorder),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .padding(start = 6.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Checkbox(
        checked = note.isDone,
        onCheckedChange = { onToggle() },
        colors =
          CheckboxDefaults.colors(
            checkedColor = EmeraldPrimary,
            uncheckedColor = EmeraldPrimary,
            checkmarkColor = PureWhite,
          ),
        modifier = Modifier.size(48.dp).testTag("note_checkbox_${note.id}"),
      )

      Text(
        text = note.text,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = if (note.isDone) TextSecondary else Color.Black,
        textDecoration = if (note.isDone) TextDecoration.LineThrough else TextDecoration.None,
        modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
      )

      IconButton(
        onClick = onDelete,
        modifier = Modifier.size(48.dp).testTag("delete_note_${note.id}"),
      ) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = "নোট মুছুন",
          tint = ExpenseRed,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}
