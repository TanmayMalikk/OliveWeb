package com.olive.app.notification

import android.content.Context
import com.olive.app.R
import com.olive.app.data.account.AccountRole
import com.olive.app.data.account.CoverType

/** Only presentation metadata is saved here; no private account data or keys. */
internal object CoverNotificationIdentity {
    fun save(context: Context, cover: CoverType, role: AccountRole) {
        context.getSharedPreferences("olive_notification_identity", Context.MODE_PRIVATE).edit()
            .putString("cover", cover.name).putString("role", role.name).apply()
    }

    fun isDisguised(context: Context): Boolean = context.getSharedPreferences("olive_notification_identity", Context.MODE_PRIVATE)
        .getString("role", AccountRole.USER.name) == AccountRole.USER.name

    fun title(context: Context): String {
        val prefs = context.getSharedPreferences("olive_notification_identity", Context.MODE_PRIVATE)
        return context.getString(if (prefs.getString("cover", "FITNESS") == "NEWS") R.string.ui_daily_digest else R.string.olive_fitness)
    }
}
