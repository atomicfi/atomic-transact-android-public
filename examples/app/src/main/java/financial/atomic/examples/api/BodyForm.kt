package financial.atomic.examples.api

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import financial.atomic.examples.kotlin.ui.Brand
import financial.atomic.examples.kotlin.ui.BrandCard
import financial.atomic.examples.kotlin.ui.CreateAccessToken
import financial.atomic.examples.kotlin.ui.CreateAccessToken.Field
import financial.atomic.examples.kotlin.ui.CreateAccessToken.Product
import financial.atomic.examples.kotlin.ui.Icons
import org.json.JSONArray
import org.json.JSONObject

/** The request body as a form, with a control for each field. Each edit rewrites the JSON. */
@Composable
fun BodyForm(product: Product, body: String, onChange: (String) -> Unit) {
  val json = remember(body) { runCatching { JSONObject(body) }.getOrNull() }
  if (json == null) {
    BrandCard {
      Text(
          "The body isn't valid JSON, so the form can't show it. Fix it on the JSON tab.",
          modifier = Modifier.padding(16.dp),
          color = Brand.Danger,
          fontSize = 14.sp,
          lineHeight = 20.sp,
      )
    }
    return
  }
  val edit: (JSONObject.() -> Unit) -> Unit = { change ->
    onChange(CreateAccessToken.pretty(JSONObject(body).apply(change).toString()))
  }
  val keys = json.keys().asSequence().toList()

  BrandCard {
    Column(Modifier.padding(16.dp)) {
      keys.forEachIndexed { index, key ->
        if (index > 0) Divider()
        val field = product.fields.find { it.name == key }
        // Required fields stay. Anything else can come out.
        val remove = if (field?.required == true) null else ({ edit { remove(key) } })
        when (val value = json.opt(key)) {
          is Boolean -> SwitchField(key, field, value, remove) { edit { put(key, it) } }
          is JSONObject ->
              ObjectField(key, field, value, remove) { name, text ->
                edit { getJSONObject(key).put(name, text) }
              }
          is JSONArray -> {
            // A new item copies the last one, or the product's example if the list is empty. The
            // JSON tab allows plain values too, which the form doesn't edit or add to.
            val template =
                value.lastObject()
                    ?: if (value.length() == 0) {
                      JSONObject(product.example).optJSONArray(key)?.lastObject()
                    } else null
            ListField(
                key,
                field,
                value,
                remove,
                onEdit = { item, name, text ->
                  edit { getJSONArray(key).getJSONObject(item).put(name, text) }
                },
                onAdd =
                    template?.let { item ->
                      { edit { getJSONArray(key).put(JSONObject(item.toString())) } }
                    },
                onRemoveItem = { item -> edit { getJSONArray(key).remove(item) } },
            )
          }
          else ->
              TextField(key, field, value.toString(), remove) { text ->
                edit {
                  put(key, if (field?.type == "integer") text.toLongOrNull() ?: text else text)
                }
              }
        }
      }

      val optional = product.fields.filter { it.example != null && it.name !in keys }
      if (optional.isNotEmpty()) {
        Divider()
        Text("Optional fields", color = Brand.Muted, fontSize = 13.sp, lineHeight = 18.sp)
        Row(
            Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          optional.forEach { field ->
            AddChip(field.name) { edit { put(field.name, field.example!!.invoke()) } }
          }
        }
      }
    }
  }
}

@Composable
private fun Divider() {
  HorizontalDivider(Modifier.padding(vertical = 14.dp), color = Brand.Lavender)
}

@Composable
private fun TextField(
    key: String,
    field: Field?,
    value: String,
    onRemove: (() -> Unit)?,
    onChange: (String) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    FieldHeader(key, field?.type ?: "string", field?.required == true, onRemove)
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        supportingText = field?.let { { Text(it.description) } },
        singleLine = true,
        keyboardOptions =
            KeyboardOptions(
                keyboardType =
                    if (field?.type == "integer") KeyboardType.Number else KeyboardType.Text,
                autoCorrectEnabled = false,
            ),
        modifier = Modifier.fillMaxWidth(),
    )
  }
}

@Composable
private fun SwitchField(
    key: String,
    field: Field?,
    value: Boolean,
    onRemove: (() -> Unit)?,
    onChange: (Boolean) -> Unit,
) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Row(Modifier.weight(1f)) { FieldHeader(key, field?.type ?: "boolean", false, onRemove) }
    Switch(checked = value, onCheckedChange = onChange)
  }
  field?.let { Description(it.description) }
}

@Composable
private fun ObjectField(
    key: String,
    field: Field?,
    value: JSONObject,
    onRemove: (() -> Unit)?,
    onChange: (name: String, text: String) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    FieldHeader(key, field?.type ?: "object", field?.required == true, onRemove)
    field?.let { Description(it.description) }
    Item {
      value.keys().forEach { name ->
        ValueField(name, value.optString(name), field?.choices?.get(name)) { onChange(name, it) }
      }
    }
  }
}

@Composable
private fun ListField(
    key: String,
    field: Field?,
    value: JSONArray,
    onRemove: (() -> Unit)?,
    onEdit: (item: Int, name: String, text: String) -> Unit,
    onAdd: (() -> Unit)?,
    onRemoveItem: (Int) -> Unit,
) {
  // "accounts" holds accounts.
  val noun = key.removeSuffix("s")
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    FieldHeader(key, field?.type ?: "array", field?.required == true, onRemove)
    field?.let { Description(it.description) }
    for (index in 0 until value.length()) {
      val item = value.optJSONObject(index) ?: continue
      var open by remember(key, index) { mutableStateOf(false) }
      Item {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                item.optString("title").ifBlank {
                  "${noun.replaceFirstChar { it.uppercase() }} ${index + 1}"
                },
                color = Brand.Navy,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                item
                    .keys()
                    .asSequence()
                    .filter { it != "title" }
                    .map(item::optString)
                    .joinToString(" · "),
                color = Brand.Muted,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
          }
          TextButton(onClick = { open = !open }) {
            Text(
                if (open) "Done" else "Edit",
                color = Brand.VioletDeep,
                fontWeight = FontWeight.SemiBold)
          }
        }
        if (open) {
          item.keys().forEach { name ->
            ValueField(name, item.optString(name), field?.choices?.get(name)) {
              onEdit(index, name, it)
            }
          }
          // Keeps at least one, since an empty list is never what a token needs.
          if (value.length() > 1) {
            TextButton(onClick = { onRemoveItem(index) }) {
              Text("Remove this $noun", color = Brand.Danger, fontWeight = FontWeight.SemiBold)
            }
          }
        }
      }
    }
    onAdd?.let { AddChip("Add ${if (noun.first() in "aeiou") "an" else "a"} $noun", it) }
  }
}

/** A text field, or a picker when the API lists the values [name] takes. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ValueField(
    name: String,
    value: String,
    choices: List<String>?,
    onChange: (String) -> Unit,
) {
  if (choices == null) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(name) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
        modifier = Modifier.fillMaxWidth(),
    )
    return
  }
  var open by remember { mutableStateOf(false) }
  ExposedDropdownMenuBox(expanded = open, onExpandedChange = { open = it }) {
    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        label = { Text(name) },
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = open) },
        singleLine = true,
        modifier =
            Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
    )
    ExposedDropdownMenu(
        expanded = open,
        onDismissRequest = { open = false },
        containerColor = Color.White,
    ) {
      choices.forEach { choice ->
        DropdownMenuItem(
            text = { Text(choice, fontFamily = FontFamily.Monospace, fontSize = 14.sp) },
            onClick = {
              onChange(choice)
              open = false
            },
            leadingIcon = {
              if (choice == value) {
                Icon(Icons.Check, null, tint = Brand.Violet, modifier = Modifier.size(18.dp))
              } else {
                Spacer(Modifier.size(18.dp))
              }
            },
        )
      }
    }
  }
}

/** A field's name and type, whether it's required, and a way to take it out. */
@Composable
private fun FieldHeader(name: String, type: String, required: Boolean, onRemove: (() -> Unit)?) {
  Row(
      Modifier.heightIn(min = 32.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
        name,
        color = Brand.Navy,
        fontFamily = FontFamily.Monospace,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
    )
    Text(type, color = Brand.Muted, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
    if (required) {
      Text("required", color = Brand.Danger, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
    }
    onRemove?.let {
      IconButton(onClick = it, modifier = Modifier.size(32.dp)) {
        Icon(
            Icons.Close,
            contentDescription = "Remove $name",
            tint = Brand.Muted,
            modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

@Composable
private fun Description(text: String) {
  Text(text, color = Brand.Muted, fontSize = 13.sp, lineHeight = 18.sp)
}

@Composable
private fun Item(content: @Composable () -> Unit) {
  Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(12.dp),
      color = Brand.LavenderLight,
  ) {
    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
  }
}

@Composable
private fun AddChip(label: String, onClick: () -> Unit) {
  Row(
      modifier =
          Modifier.heightIn(min = 40.dp)
              .clip(CircleShape)
              .border(1.dp, Brand.LightGreyBlue, CircleShape)
              .clickable(role = Role.Button, onClick = onClick)
              .padding(start = 8.dp, end = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Icon(Icons.Plus, null, tint = Brand.VioletDeep, modifier = Modifier.size(16.dp))
    Text(
        label,
        color = Brand.VioletDeep,
        fontFamily = FontFamily.Monospace,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
    )
  }
}

/** The last item that's an object, or null if none is. */
private fun JSONArray.lastObject(): JSONObject? =
    (length() - 1 downTo 0).firstNotNullOfOrNull { optJSONObject(it) }
