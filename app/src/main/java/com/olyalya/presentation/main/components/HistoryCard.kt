package com.olyalya.presentation.main.components

import androidx.compose.animation.core.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.spacer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.olyalya.data.model.HistoryEvent
import com.olyalya.data.model.HistoryUiState
import com.olyalya.data.model.Holiday
import com.olyalya.data.model.HolidayUiState
import com.olyalya.presentation.theme.WeatherColors
import com.olyalya.presentation.theme.WeatherTypography

@Composable
fun HistoryCard(
    historyState: HistoryUiState?,
    holidayState: HolidayUiState?,
    modifier: Modifier = Modifier
) {
    val palette = WeatherColors.Cloudy
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring(dampingRatio = 0.8f)),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = palette.surface.copy(alpha = 0.95f),
            contentColor = palette.onSurface
        ),
        shape = RoundedCornerShape(24.dp),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📜 В этот день в истории",
                    style = WeatherTypography.TitleLarge,
                    color = palette.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            
            // Historical Events
            if (historyState != null && historyState.events.isNotEmpty()) {
                SectionHeader(title = "События", icon = "📅", color = Color(0xFF64B5F6))
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
                
                historyState.events.forEach { event ->
                    HistoryEventItem(event = event, palette = palette)
                }
                
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            }
            
            // Births
            if (historyState != null && historyState.births.isNotEmpty()) {
                SectionHeader(title = "Родились", icon = "🎂", color = Color(0xFF8BC34A))
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
                
                historyState.births.forEach { event ->
                    HistoryEventItem(event = event, palette = palette, isBirth = true)
                }
                
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            }
            
            // Deaths
            if (historyState != null && historyState.deaths.isNotEmpty()) {
                SectionHeader(title = "Ушли из жизни", icon = "🕯️", color = Color(0xFFE57373))
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
                
                historyState.deaths.forEach { event ->
                    HistoryEventItem(event = event, palette = palette, isDeath = true)
                }
                
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            }
            
            // Holidays in Russia
            if (holidayState != null && holidayState.ruHolidays.isNotEmpty()) {
                SectionHeader(title = "Праздники в России", icon = "🇷🇺", color = Color(0xFFF44336))
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
                
                holidayState.ruHolidays.forEach { holiday ->
                    HolidayItem(holiday = holiday, palette = palette, isLocal = true)
                }
                
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            }
            
            // World Holidays (top 3)
            if (holidayState != null && holidayState.worldHolidays.isNotEmpty()) {
                SectionHeader(title = "Мировые праздники", icon = "🌍", color = Color(0xFF64B5F6))
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
                
                holidayState.worldHolidays.forEach { holiday ->
                    HolidayItem(holiday = holiday, palette = palette, isLocal = false)
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, icon: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = icon, fontSize = 20.sp)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 8.dp))
        Text(
            text = title,
            style = WeatherTypography.LabelLarge.copy(color = color, fontWeight = FontWeight.Bold)
        )
    }
}

@Composable
private fun HistoryEventItem(
    event: HistoryEvent,
    palette: com.olyalya.presentation.theme.WeatherPalette,
    isBirth: Boolean = false,
    isDeath: Boolean = false
) {
    val yearText = if (event.yearInt != null) {
        if (event.yearInt!! < 0) "${(-event.yearInt!!)} г. до н.э." else "${event.yearInt!!} г."
    } else {
        event.year
    }
    
    val accentColor = when {
        isBirth -> Color(0xFF8BC34A)
        isDeath -> Color(0xFFE57373)
        else -> Color(0xFF64B5F6)
    }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Year badge
        Text(
            text = yearText,
            style = WeatherTypography.LabelLarge.copy(color = accentColor, fontWeight = FontWeight.Bold),
            modifier = Modifier
                .width(80.dp)
                .padding(end = 12.dp)
        )
        
        // Event text
        Text(
            text = event.displayText,
            style = WeatherTypography.BodyMedium,
            color = palette.onSurface.copy(alpha = 0.9f)
        )
    }
}

@Composable
private fun HolidayItem(
    holiday: Holiday,
    palette: com.olyalya.presentation.theme.WeatherPalette,
    isLocal: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = if (isLocal) "🎉" else "🌍", fontSize = 24.sp)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 12.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = holiday.localName,
                style = WeatherTypography.BodyMedium.copy(
                    color = palette.onSurface,
                    fontWeight = if (isLocal) FontWeight.Medium else FontWeight.Normal
                )
            )
            if (!isLocal) {
                Text(
                    text = holiday.countryCode.uppercase(),
                    style = WeatherTypography.Caption,
                    color = palette.onSurface.copy(alpha = 0.5f)
                )
            }
        }
        if (isLocal) {
            androidx.compose.material3.Badge(
                badgeContent = { Text(text = "РФ", style = WeatherTypography.Caption.copy(color = Color.White), fontWeight = FontWeight.Bold) },
                backgroundColor = Color(0xFFF44336)
            ) {
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(0.dp))
            }
        }
    }
}