package com.olive.app.notification

import android.content.Context
import com.olive.app.R
import com.olive.app.data.account.AccountRole
import com.olive.app.data.account.CoverType
import com.olive.app.location.AdminLocationService
import com.olive.app.location.LiveLocationService

/** Only presentation metadata is saved here; no private account data or keys. */
internal object CoverNotificationIdentity {
    private const val PREFERENCES = "olive_notification_identity"
    private const val KEY_COVER = "cover"
    private const val KEY_ROLE = "role"

    fun save(context: Context, cover: CoverType, role: AccountRole) {
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
            .putString(KEY_COVER, cover.name).putString(KEY_ROLE, role.name).apply()
        LiveLocationService.refreshNotificationIfRunning()
        AdminLocationService.refreshNotificationIfRunning()
    }

    fun isDisguised(context: Context): Boolean = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        .getString(KEY_ROLE, AccountRole.USER.name) == AccountRole.USER.name

    private fun selectedCover(context: Context): String =
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .getString(KEY_COVER, CoverType.FITNESS.name) ?: CoverType.FITNESS.name

    fun title(context: Context): String = context.getString(
        if (selectedCover(context) == CoverType.NEWS.name) R.string.ui_daily_digest else R.string.olive_fitness,
    )

    fun locationText(context: Context): String {
        if (!isDisguised(context)) return context.getString(R.string.location_notification_sharing_text)
        return context.getString(
            if (selectedCover(context) == CoverType.NEWS.name) {
                R.string.location_notification_news_text
            } else {
                R.string.location_notification_fitness_text
            },
        )
    }
}
