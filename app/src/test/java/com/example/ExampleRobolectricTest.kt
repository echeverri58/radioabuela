package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.RadioAlarm
import com.example.model.RadioStation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Radio Alarma", appName)
  }

  @Test
  fun `test radio alarm formatting and auto-off calculations`() {
    val alarm1h = RadioAlarm(
      label = "Devocional Auténtica",
      hour = 6,
      minute = 30,
      daysOfWeek = setOf(1, 2, 3, 4, 5),
      stationName = "Radio Auténtica Medellín",
      autoOffMinutes = 60
    )

    assertEquals("06:30", alarm1h.formattedTime)
    assertEquals("06:30", alarm1h.formattedTime12h)
    assertEquals("AM", alarm1h.formattedPeriod)
    assertEquals("Lunes a Viernes", alarm1h.daysSummary)
    assertEquals("Apagar en 1 hora", alarm1h.autoOffSummary)

    val alarm2h = alarm1h.copy(
      autoOffMinutes = 120,
      daysOfWeek = setOf(1, 2, 3, 4, 5, 6, 7)
    )
    assertEquals("Apagar en 2 horas", alarm2h.autoOffSummary)
    assertEquals("Todos los días", alarm2h.daysSummary)
  }

  @Test
  fun `verify default station is Radio Autentica Medellin`() {
    val station = RadioStation.RADIO_AUTENTICA_MEDELLIN
    assertEquals("Radio Auténtica Medellín", station.name)
    assertEquals("1260 AM", station.frequency)
    assertTrue(station.streamUrl.contains("emisorasvirtuales") && station.streamUrl.contains("8140"))
    assertEquals("Colombia", station.country)
    assertEquals("Medellín", station.city)
  }
}
