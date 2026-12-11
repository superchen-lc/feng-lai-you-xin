package com.example.emptyviewsactivity

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.session.MediaSessionManager
import android.os.SystemClock
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.content.ContextCompat
import java.text.DateFormat
import java.util.Date
import kotlin.math.roundToInt

internal const val SOURCE_PACKAGE = "source_package"
internal const val KEYWORD = "keyword"
internal const val DEFAULT_SOURCE_PACKAGE = "com.huawei.smarthome"
internal const val RULE_NOTIFICATION_CHANNEL = "rule_actions"
internal fun Context.sleepSettings() = getSharedPreferences("sleep_lock", Context.MODE_PRIVATE)

class SleepNotificationListener : NotificationListenerService() {
    private val settings by lazy { sleepSettings() }
    private val audio by lazy { getSystemService(AudioManager::class.java) }
    private var lastExecutionElapsed: Long? = null
    private var previousDnd: Boolean? = null
    private var previousRingerMode: Int? = null
    private var monitoringStates = false

    private val ringerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (isInitialStickyBroadcast) return
            val mode = audio?.ringerMode ?: return
            val previous = previousRingerMode
            previousRingerMode = mode
            if (previous == null || previous == mode) return

            val options = settings.readSleepRuleOptions()
            if (SleepTrigger.RINGER_MODE in options.triggers && mode == options.triggerRingerMode.value) {
                val trigger = getString(
                    R.string.trigger_state,
                    getString(R.string.trigger_ringer_mode),
                    getString(options.triggerRingerMode.label),
                )
                executeRule(trigger, options)
            }
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        previousDnd = dndEnabled(currentInterruptionFilter)
        previousRingerMode = audio?.ringerMode
        if (!monitoringStates) {
            ContextCompat.registerReceiver(
                this,
                ringerReceiver,
                IntentFilter(AudioManager.RINGER_MODE_CHANGED_ACTION),
                ContextCompat.RECEIVER_EXPORTED,
            )
            monitoringStates = true
        }
    }

    override fun onListenerDisconnected() {
        stopStateMonitoring()
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        stopStateMonitoring()
        super.onDestroy()
    }

    override fun onInterruptionFilterChanged(interruptionFilter: Int) {
        if (!monitoringStates) return
        val enabled = dndEnabled(interruptionFilter) ?: return
        val previous = previousDnd
        previousDnd = enabled
        if (previous == null || previous == enabled) return

        val options = settings.readSleepRuleOptions()
        if (SleepTrigger.DO_NOT_DISTURB in options.triggers && enabled == options.dndEnabled) {
            val state = if (enabled) R.string.dnd_on else R.string.dnd_off
            val trigger = getString(R.string.trigger_state, getString(R.string.trigger_dnd), getString(state))
            executeRule(trigger, options)
        }
    }

    private fun stopStateMonitoring() {
        if (monitoringStates) {
            unregisterReceiver(ringerReceiver)
            monitoringStates = false
        }
    }

    private fun dndEnabled(filter: Int): Boolean? = when (filter) {
        INTERRUPTION_FILTER_ALL -> false
        INTERRUPTION_FILTER_PRIORITY, INTERRUPTION_FILTER_NONE, INTERRUPTION_FILTER_ALARMS -> true
        else -> null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName && sbn.notification.channelId == RULE_NOTIFICATION_CHANNEL) return
        val options = settings.readSleepRuleOptions()
        if (SleepTrigger.NOTIFICATION !in options.triggers) return

        val source = settings.getString(SOURCE_PACKAGE, DEFAULT_SOURCE_PACKAGE).orEmpty()
        if (source.isNotEmpty() && source != sbn.packageName) return

        val keyword = settings.getString(KEYWORD, "").orEmpty()
        val extras = sbn.notification.extras
        val matches = matchesSleepNotification(
            keyword,
            extras?.getCharSequence(Notification.EXTRA_TITLE),
            extras?.getCharSequence(Notification.EXTRA_TEXT),
            extras?.getCharSequence(Notification.EXTRA_BIG_TEXT),
        )
        if (!matches) return

        val appName = try {
            val app = packageManager.getApplicationInfo(sbn.packageName, 0)
            app.loadLabel(packageManager).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            ""
        }
        val sourceName = if (appName.isBlank() || appName == sbn.packageName) {
            getString(R.string.source_app_unavailable)
        } else {
            appName
        }
        executeRule(getString(R.string.rule_summary, sourceName, keyword), options)
    }

    private fun executeRule(trigger: String, options: SleepRuleOptions) {
        val now = SystemClock.elapsedRealtime()
        val previousExecution = lastExecutionElapsed
        if (previousExecution != null && now - previousExecution < 5_000L) {
            recordTrigger(trigger, getString(R.string.cooldown_skipped))
            return
        }
        lastExecutionElapsed = now

        val results = readSleepActions(settings.getString(ACTION_ORDER, null)).map { action ->
            val result = when (action) {
                SleepAction.PAUSE_MEDIA -> pauseMedia()
                SleepAction.LOCK_SCREEN -> getString(
                    if (lockScreen()) R.string.lock_requested else R.string.lock_failed,
                )
                SleepAction.SEND_NOTIFICATION -> sendRuleNotification(options.notificationTitle, options.notificationBody)
                SleepAction.SET_MEDIA_VOLUME -> setMediaVolume(options.mediaVolume)
                SleepAction.SET_RINGER_MODE -> setRingerMode(options.actionRingerMode)
            }
            getString(R.string.action_result, getString(action.label), result)
        }
        val summary = if (results.isEmpty()) getString(R.string.no_actions) else results.joinToString(" → ")
        recordTrigger(trigger, summary)
        if (results.isNotEmpty()) {
            sendRuleNotification(
                title = getString(R.string.app_name),
                body = getString(R.string.execution_notification_body, trigger, results.joinToString("\n")),
                tag = "rule_execution",
            )
        }
    }

    private fun recordTrigger(packageName: String, summary: String) {
        val date = DateFormat.getDateTimeInstance().format(Date())
        val entry = getString(R.string.trigger_log_entry, date, packageName, summary)
        val log = listOf(entry) + sleepLogEntries().take(MAX_LOG_ENTRIES - 1)
        settings.edit()
            .putString(SLEEP_LOG, log.joinToString("\n"))
            .remove(LAST_MATCH_TIME)
            .remove(LAST_LOCK_REQUESTED)
            .apply()
    }

    private fun sendRuleNotification(title: String, body: String, tag: String? = null): String {
        val manager = getSystemService(NotificationManager::class.java)
            ?: return getString(R.string.action_failed)
        if (!manager.areNotificationsEnabled()) return getString(R.string.rule_missing_post_notifications)

        return try {
            manager.createNotificationChannel(
                NotificationChannel(
                    RULE_NOTIFICATION_CHANNEL,
                    getString(R.string.rule_notification_channel),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ),
            )
            if (manager.getNotificationChannel(RULE_NOTIFICATION_CHANNEL)?.importance == NotificationManager.IMPORTANCE_NONE) {
                return getString(R.string.rule_missing_post_notifications)
            }
            val notification = Notification.Builder(this, RULE_NOTIFICATION_CHANNEL)
                .setSmallIcon(R.drawable.ic_notifications)
                .setContentTitle(title.ifBlank { getString(R.string.app_name) })
                .setContentText(body)
                .setStyle(Notification.BigTextStyle().bigText(body))
                .build()
            manager.notify(tag, SystemClock.elapsedRealtime().toInt(), notification)
            getString(R.string.notification_sent)
        } catch (_: SecurityException) {
            getString(R.string.rule_missing_post_notifications)
        }
    }

    private fun setMediaVolume(percent: Int): String {
        val manager = audio ?: return getString(R.string.action_failed)
        if (manager.isVolumeFixed) return getString(R.string.media_volume_fixed)
        return try {
            val stream = AudioManager.STREAM_MUSIC
            val min = manager.getStreamMinVolume(stream)
            val max = manager.getStreamMaxVolume(stream)
            val level = min + ((max - min) * (percent / 100f)).roundToInt()
            manager.setStreamVolume(stream, level, 0)
            if (manager.getStreamVolume(stream) == level) {
                getString(R.string.media_volume_percent, percent)
            } else {
                getString(R.string.action_failed)
            }
        } catch (_: SecurityException) {
            getString(R.string.action_failed)
        }
    }

    private fun setRingerMode(mode: RingerMode): String {
        val manager = audio ?: return getString(R.string.action_failed)
        return try {
            if (manager.ringerMode != mode.value) manager.ringerMode = mode.value
            if (manager.ringerMode == mode.value) getString(mode.label) else getString(R.string.action_failed)
        } catch (_: SecurityException) {
            getString(R.string.rule_missing_dnd_access)
        }
    }

    private fun pauseMedia(): String {
        val manager = getSystemService(MediaSessionManager::class.java)
            ?: return getString(R.string.media_pause_failed)
        val sessions = try {
            manager.getActiveSessions(ComponentName(this, SleepNotificationListener::class.java))
        } catch (_: RuntimeException) {
            return getString(R.string.media_pause_failed)
        }
        if (sessions.isEmpty()) return getString(R.string.no_media_sessions)

        val sent = sessions.count { session ->
            try {
                session.transportControls.pause()
                true
            } catch (_: RuntimeException) {
                false
            }
        }
        return getString(R.string.media_pause_result, sent, sessions.size)
    }
}
