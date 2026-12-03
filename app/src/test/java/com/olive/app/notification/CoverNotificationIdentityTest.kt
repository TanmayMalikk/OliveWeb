package com.olive.app.notification

import android.content.Context
import com.olive.app.R
import com.olive.app.data.account.AccountRole
import com.olive.app.data.account.CoverType
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class CoverNotificationIdentityTest {
    @Test fun selectedCoverIsUsedForUsersAndOrganizationAlertsRetainTheirDetail() {
        val context = RuntimeEnvironment.getApplication()
        val preferences = context.getSharedPreferences("olive_notification_identity", Context.MODE_PRIVATE)
        val previous = preferences.all
        try {
            preferences.edit().clear().commit()
            assertTrue(CoverNotificationIdentity.isDisguised(context))
            CoverNotificationIdentity.save(context, CoverType.NEWS, AccountRole.USER)
            assertEquals(context.getString(R.string.ui_daily_digest), CoverNotificationIdentity.title(context))
            assertEquals(context.getString(R.string.location_notification_news_text), CoverNotificationIdentity.locationText(context))
            CoverNotificationIdentity.save(context, CoverType.FITNESS, AccountRole.USER)
            assertEquals("Olive Fitness", CoverNotificationIdentity.title(context))
            assertEquals(context.getString(R.string.location_notification_fitness_text), CoverNotificationIdentity.locationText(context))
            for (role in listOf(AccountRole.SAFE_CONTACT, AccountRole.STAFF, AccountRole.ADMIN)) {
                CoverNotificationIdentity.save(context, CoverType.NEWS, role)
                assertFalse(CoverNotificationIdentity.isDisguised(context))
                assertEquals(
                    context.getString(R.string.location_notification_sharing_text),
                    CoverNotificationIdentity.locationText(context),
                )
            }
        } finally {
            preferences.edit().clear().apply {
                previous.forEach { (key, value) -> if (value is String) putString(key, value) }
            }.commit()
        }
    }
}
