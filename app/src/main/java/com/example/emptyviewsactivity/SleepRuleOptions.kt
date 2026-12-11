package com.example.emptyviewsactivity

import android.content.SharedPreferences
import android.media.AudioManager

internal enum class SleepTrigger(val label: Int) {
    NOTIFICATION(R.string.trigger_notification),
    DO_NOT_DISTURB(R.string.trigger_dnd),
    RINGER_MODE(R.string.trigger_ringer_mode),
}

internal enum class RingerMode(val value: Int, val label: Int) {
    NORMAL(AudioManager.RINGER_MODE_NORMAL, R.string.ringer_normal),
    VIBRATE(AudioManager.RINGER_MODE_VIBRATE, R.string.ringer_vibrate),
    SILENT(AudioManager.RINGER_MODE_SILENT, R.string.ringer_silent),
}

internal data class SleepRuleOptions(
    val triggers: List<SleepTrigger> = emptyList(),
    val dndEnabled: Boolean = true,
    val triggerRingerMode: RingerMode = RingerMode.SILENT,
    val notificationTitle: String = "",
    val notificationBody: String = "",
    val mediaVolume: Int = 50,
    val actionRingerMode: RingerMode = RingerMode.SILENT,
)

private fun SharedPreferences.readSleepTriggers(): List<SleepTrigger> {
    val saved = getString("trigger_types", null)
    if (saved != null) {
        return saved.split(',').mapNotNull { name -> SleepTrigger.entries.find { it.name == name } }.distinct()
    }

    val previous = getString("trigger_type", null)
    if (previous == null) {
        return if (getString(KEYWORD, "").isNullOrBlank()) emptyList() else listOf(SleepTrigger.NOTIFICATION)
    }
    return SleepTrigger.entries.filter { it.name == previous }
}

internal fun SharedPreferences.readSleepRuleOptions(): SleepRuleOptions = SleepRuleOptions(
    triggers = readSleepTriggers(),
    dndEnabled = getBoolean("trigger_dnd_enabled", true),
    triggerRingerMode = RingerMode.entries.find { it.value == getInt("trigger_ringer_mode", -1) }
        ?: RingerMode.SILENT,
    notificationTitle = getString("action_notification_title", "").orEmpty(),
    notificationBody = getString("action_notification_body", "").orEmpty(),
    mediaVolume = getInt("action_media_volume", 50),
    actionRingerMode = RingerMode.entries.find { it.value == getInt("action_ringer_mode", -1) }
        ?: RingerMode.SILENT,
)

internal fun SharedPreferences.Editor.putSleepRuleOptions(options: SleepRuleOptions): SharedPreferences.Editor =
    putString("trigger_types", options.triggers.joinToString(",") { it.name })
        .putBoolean("trigger_dnd_enabled", options.dndEnabled)
        .putInt("trigger_ringer_mode", options.triggerRingerMode.value)
        .putString("action_notification_title", options.notificationTitle)
        .putString("action_notification_body", options.notificationBody)
        .putInt("action_media_volume", options.mediaVolume)
        .putInt("action_ringer_mode", options.actionRingerMode.value)
