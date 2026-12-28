package com.plushledger.sync

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OfficialMessagePlatformTest {
    @Test
    fun allowsOnlyAndroidMessagesFromTheVersionedReleaseNamespace() {
        assertTrue(isAndroidOfficialMessageSourceVisible("release:android:150"))
        assertFalse(isAndroidOfficialMessageSourceVisible("release:ios:100"))
        assertFalse(isAndroidOfficialMessageSourceVisible("release:wechat_mini:170"))
        assertFalse(isAndroidOfficialMessageSourceVisible("release:unknown:1"))
    }

    @Test
    fun keepsGenericAppAndLegacyAndroidMessagesVisible() {
        assertTrue(isAndroidOfficialMessageSourceVisible(null))
        assertTrue(isAndroidOfficialMessageSourceVisible(""))
        assertTrue(isAndroidOfficialMessageSourceVisible("manual:app:notice"))
        assertTrue(isAndroidOfficialMessageSourceVisible("release-1.4.0"))
    }

    @Test
    fun continuesToHideLegacyMiniProgramSources() {
        assertFalse(isAndroidOfficialMessageSourceVisible("release-mini-1.6.1"))
        assertFalse(isAndroidOfficialMessageSourceVisible("manual:wechat:notice"))
        assertFalse(isAndroidOfficialMessageSourceVisible("notice_mp"))
        assertFalse(isAndroidOfficialMessageSourceVisible("小程序公告"))
    }
}
