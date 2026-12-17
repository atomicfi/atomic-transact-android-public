package financial.atomic.examples.kotlin.nativepaymentshub

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import financial.atomic.examples.kotlin.ui.Brand
import financial.atomic.examples.kotlin.ui.BrandCard
import financial.atomic.examples.kotlin.ui.CardRows
import financial.atomic.examples.kotlin.ui.Icons
import financial.atomic.transact.api.Account
import financial.atomic.transact.api.Branding
import financial.atomic.transact.api.Company

/**
 * Up to three merchants as logo tiles in a row. Tapping one connects it, and it spins until
 * Transact opens.
 */
@Composable
fun MerchantTiles(companies: List<Company>, opening: String?, onConnect: (Company) -> Unit) {
  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    companies.take(3).forEach { MerchantTile(it, opening, Modifier.weight(1f), onConnect) }
    repeat(3 - companies.size.coerceAtMost(3)) { Spacer(Modifier.weight(1f)) }
  }
}

@Composable
private fun MerchantTile(
    company: Company,
    opening: String?,
    modifier: Modifier,
    onConnect: (Company) -> Unit,
) {
  Column(
      modifier =
          modifier
              .clickable(enabled = opening == null) { onConnect(company) }
              .padding(vertical = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(Modifier.size(70.dp), contentAlignment = Alignment.Center) {
      CompanyLogo(company.name, company.branding, 62.dp)
      if (opening == company.id) {
        CircularProgressIndicator(
            modifier = Modifier.fillMaxSize().semantics { contentDescription = "Opening" },
            color = Brand.Violet,
            trackColor = Color.Transparent,
            strokeWidth = 3.dp,
        )
      }
    }
    Text(
        company.name,
        textAlign = TextAlign.Center,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Medium,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
  }
}

/**
 * The company's logo on its background color, as the web Payments Hub draws it. Shows the initial
 * when there's no logo or it doesn't load.
 */
@Composable
fun CompanyLogo(name: String, branding: Branding?, size: Dp) {
  val background =
      parseColor(branding?.logo?.backgroundColor) ?: parseColor(branding?.color) ?: Brand.Violet
  val url = branding?.logo?.url
  var failed by remember(url) { mutableStateOf(false) }
  Box(
      modifier = Modifier.size(size).clip(CircleShape).background(background),
      contentAlignment = Alignment.Center,
  ) {
    if (url == null || failed) {
      Text(
          name.take(1).uppercase(),
          color = if (background.luminance() > 0.6f) Brand.Navy else Color.White,
          fontSize = (size.value * 0.4f).sp,
          fontWeight = FontWeight.Black,
      )
    } else {
      AsyncImage(
          model = url,
          contentDescription = null,
          modifier = Modifier.fillMaxSize().padding(8.dp),
          onError = { failed = true },
      )
    }
  }
}

private fun parseColor(hex: String?): Color? =
    hex?.let { runCatching { Color(android.graphics.Color.parseColor(it)) }.getOrNull() }

/** A colored label. [busy] swaps its dot for a spinner. */
@Composable
fun StatusBadge(text: String, color: Color, busy: Boolean = false) {
  Row(
      modifier =
          Modifier.background(color.copy(alpha = 0.12f), RoundedCornerShape(999.dp))
              .padding(horizontal = 10.dp, vertical = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    if (busy) {
      CircularProgressIndicator(
          Modifier.size(10.dp), color = color, trackColor = Color.Transparent, strokeWidth = 1.5.dp)
    } else {
      Box(Modifier.size(6.dp).background(color, CircleShape))
    }
    Text(
        text, color = color, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold)
  }
}

@Composable
fun Spinner(description: String) {
  CircularProgressIndicator(
      modifier = Modifier.size(20.dp).semantics { contentDescription = description },
      color = Brand.Violet,
      trackColor = Brand.Lavender,
      strokeWidth = 2.5.dp,
  )
}

/** Stands in for rows that are still loading, so the screen doesn't jump when they arrive. */
@Composable
fun LoadingRows(count: Int = 2) {
  val pulse = rememberInfiniteTransition(label = "LoadingRows")
  val alpha by
      pulse.animateFloat(
          initialValue = 1f,
          targetValue = 0.45f,
          animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
          label = "LoadingRows",
      )
  BrandCard(
      Modifier.semantics { contentDescription = "Loading" }.graphicsLayer { this.alpha = alpha }) {
        CardRows(List(count) { it }) { index ->
          Row(
              Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(Modifier.size(44.dp).background(Brand.Lavender, CircleShape))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              val shape = RoundedCornerShape(6.dp)
              Box(
                  Modifier.size(width = if (index == 0) 150.dp else 120.dp, height = 14.dp)
                      .background(Brand.Lavender, shape))
              Box(Modifier.size(width = 80.dp, height = 12.dp).background(Brand.Lavender, shape))
            }
          }
        }
      }
}

/**
 * One bill of [account], under its own company's name and logo, opening with [onClick] once the
 * account is connected. [updating] means an action just ran and fresh data hasn't come back yet.
 */
@Composable
fun ExpenseRow(
    account: Account,
    expense: Account.Expense?,
    updating: Boolean,
    onClick: () -> Unit,
) {
  val company = expense?.company ?: account.company
  AccountRow(
      company.name,
      company.branding,
      modifier = Modifier.clickable(enabled = account.isConnected, onClick = onClick),
      subtitle = {
        when {
          updating -> Subtitle("Refreshing", Brand.Violet)
          account.processing -> Subtitle("In progress", Brand.Warning)
          expense == null -> {}
          expense.isPaused -> Subtitle("Paused", Brand.Warning)
          expense.hasNoBill -> Subtitle(noBillLine(expense), Brand.Muted)
          else -> expense.dueDate?.let { Subtitle(dueSoon(it), Brand.Muted) }
        }
      },
  ) {
    if (updating || account.processing) {
      Spinner(if (updating) "Refreshing" else "In progress")
    } else {
      if (expense != null && !expense.hasNoBill) {
        Text(money(expense.amount), fontSize = 15.sp, fontWeight = FontWeight.Bold)
      }
      Icon(
          Icons.ChevronRight,
          contentDescription = null,
          tint = Brand.DarkGreyBlue,
          modifier = Modifier.size(20.dp),
      )
    }
  }
}

@Composable
fun AccountRow(
    name: String,
    branding: Branding?,
    modifier: Modifier = Modifier,
    subtitle: @Composable () -> Unit,
    trailing: @Composable () -> Unit,
) {
  Row(
      modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    CompanyLogo(name, branding, 44.dp)
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
          name,
          fontSize = 15.sp,
          lineHeight = 22.sp,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
      )
      subtitle()
    }
    trailing()
  }
}

@Composable
fun Subtitle(text: String, color: Color) {
  Text(text, color = color, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)
}

@Composable
fun SmallButton(
    text: String,
    onClick: () -> Unit,
    color: Color = Brand.Navy,
    enabled: Boolean = true,
) {
  Button(
      onClick = onClick,
      enabled = enabled,
      modifier = Modifier.heightIn(min = 32.dp),
      colors = ButtonDefaults.buttonColors(containerColor = color),
      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
  ) {
    Text(text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
  }
}
