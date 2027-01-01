package com.vglstudio.tuthanh

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * The mediation SDKs bring start-up providers, receivers and permissions into the app.
 * core/ads/src/main/AndroidManifest.xml removes the AppLovin provider and two AppLovin permissions and keeps VIBRATE
 * (plan T-015), and removes the Meta provider and the exported Mintegral receiver (plan T-034). The manifest of :app
 * removes every other ad component that starts by itself and the ad id permissions, turns the ad signals of Firebase
 * Analytics off and sets its own backup rules (ADR-1006, ADR-1003). The lists are fixed: a new provider, permission or
 * query from an SDK upgrade fails the test, so a plan decides it.
 * This reads the main merged manifest of stagingDebug: the unit test manifest (`android_merged_manifest`) does not
 * apply `tools:node="remove"`. The working directory of a unit test is the module directory.
 */
class MergedManifestTest {
    private val manifest: Document by lazy {
        val file = File(MERGED_MANIFEST)
        assertTrue("Missing ${file.absolutePath}; run :app:processStagingDebugMainManifest", file.isFile)
        DocumentBuilderFactory.newInstance()
            .apply { isNamespaceAware = true }
            .newDocumentBuilder()
            .parse(file)
    }

    private fun names(tag: String): List<String> {
        val nodes = manifest.getElementsByTagName(tag)
        return (0 until nodes.length).map { (nodes.item(it) as Element).getAttributeNS(ANDROID_NS, "name") }
    }

    @Test
    fun mergedManifest_containsAppLovinActivity() {
        assertTrue(
            "No com.applovin activity: the AppLovin SDK is not in the build, or this is the wrong file",
            names("activity").any { it.startsWith("com.applovin.") },
        )
    }

    @Test
    fun mergedManifest_hasNoAppLovinInitProvider() {
        assertFalse(
            "AppLovinInitProvider runs before consent",
            "com.applovin.sdk.AppLovinInitProvider" in names("provider"),
        )
    }

    @Test
    fun mergedManifest_hasNoCheckLicensePermission() {
        assertFalse("com.android.vending.CHECK_LICENSE" in names("uses-permission"))
    }

    @Test
    fun mergedManifest_hasNoWifiStatePermission() {
        assertFalse("android.permission.ACCESS_WIFI_STATE" in names("uses-permission"))
    }

    @Test
    fun mergedManifest_keepsVibratePermission() {
        // The AppLovin SDK vibrates without checking the permission or catching the error.
        assertTrue("android.permission.VIBRATE" in names("uses-permission"))
    }

    @Test
    fun mergedManifest_containsActivityOfEveryNetwork() {
        val activities = names("activity")
        val prefixes = listOf(
            "com.facebook.ads.",
            "com.fyber.inneractive.",
            "com.inmobi.ads.",
            "com.ironsource.",
            "com.mbridge.msdk.",
            "com.moloco.sdk.",
            "com.bytedance.sdk.openadsdk.",
            "com.unity3d.ads.",
        )
        for (prefix in prefixes) {
            assertTrue(
                "No $prefix activity: that network's SDK is not in the build",
                activities.any { it.startsWith(prefix) },
            )
        }
    }

    @Test
    fun mergedManifest_permissionsAreExactlyTheAllowedSet() {
        val expected = listOf(
            "android.permission.ACCESS_NETWORK_STATE",
            "android.permission.FOREGROUND_SERVICE",
            "android.permission.INTERNET",
            "android.permission.VIBRATE",
            "android.permission.WAKE_LOCK",
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
            "com.vglstudio.tuthanh.staging.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
        )
        assertEquals(expected, names("uses-permission").sorted())
    }

    @Test
    fun mergedManifest_hasNoMetaAudienceNetworkProvider() {
        assertFalse(
            "AudienceNetworkContentProvider starts the Meta SDK before consent",
            "com.facebook.ads.AudienceNetworkContentProvider" in names("provider"),
        )
    }

    @Test
    fun mergedManifest_hasNoMintegralNetworkReceiver() {
        assertFalse(
            "NetWorkChangeReceiver is exported and never gets the system broadcast it filters",
            "com.mbridge.msdk.foundation.same.broadcast.NetWorkChangeReceiver" in names("receiver"),
        )
    }

    @Test
    fun mergedManifest_hasNoAppLovinSdkKey() {
        // The adapter reads the SDK key from the AdMob mediation mapping only; the app carries no key (plan T-034).
        assertFalse(
            "applovin.sdk.key must not be in the app",
            "applovin.sdk.key" in names("meta-data"),
        )
    }

    @Test
    fun mergedManifest_hasNoAppsFlyerStorePermissions() {
        // AppsFlyer reads the referrer of the preinstalled Samsung and Huawei stores; the app ships on Google Play only
        // (core/analytics/src/main/AndroidManifest.xml, plan T-033).
        val permissions = names("uses-permission")
        assertFalse("com.samsung.android.mapsagent.permission.READ_APP_INFO" in permissions)
        assertFalse("com.huawei.appmarket.service.commondata.permission.GET_COMMON_DATA" in permissions)
    }

    @Test
    fun mergedManifest_hasNoAppsFlyerStartupComponent() {
        // Control: the merged manifest has providers, so an empty match means something.
        assertTrue(names("provider").isNotEmpty())
        val components = names("provider") + names("receiver") + names("service")
        assertEquals(emptyList<String>(), components.filter { it.startsWith("com.appsflyer.") })
    }

    @Test
    fun mergedManifest_queriesAreExactlyTheAllowedSet() {
        val queries = manifest.getElementsByTagName("queries")
        val packages = mutableSetOf<String>()
        val actions = mutableSetOf<String>()
        for (i in 0 until queries.length) {
            val query = queries.item(i) as Element
            val packageNodes = query.getElementsByTagName("package")
            for (j in 0 until packageNodes.length) {
                packages += (packageNodes.item(j) as Element).getAttributeNS(ANDROID_NS, "name")
            }
            val actionNodes = query.getElementsByTagName("action")
            for (j in 0 until actionNodes.length) {
                actions += (actionNodes.item(j) as Element).getAttributeNS(ANDROID_NS, "name")
            }
        }
        val expectedPackages = setOf(
            "com.facebook.katana",
            "com.android.vending",
            "com.google.market",
            "com.amazon.venezia",
            "com.sec.android.app.samsungapps",
            "com.xiaomi.market",
            "com.huawei.appmarket",
            "com.oppo.market",
            "com.bbk.appstore",
            "com.topjohnwu.magisk",
            "eu.chainfire.supersu",
            "com.noshufou.android.su",
            "com.koushikdutta.superuser",
            "com.thirdparty.superuser",
        )
        assertEquals(14, expectedPackages.size)
        assertEquals(expectedPackages, packages)
        val expectedActions = setOf(
            "android.intent.action.VIEW",
            "android.intent.action.INSERT",
            "android.intent.action.DIAL",
            "android.intent.action.MAIN",
            "android.support.customtabs.action.CustomTabsService",
            "androidx.browser.customtabs.CustomTabsService",
            "com.attribution.REFERRAL_PROVIDER",
            "com.digitalturbine.ignite.cl.IgniteRemoteService",
        )
        assertEquals(expectedActions, actions)
    }

    @Test
    fun mergedManifest_keepsBackupOff() {
        val application = manifest.getElementsByTagName("application").item(0) as Element
        assertEquals("false", application.getAttributeNS(ANDROID_NS, "allowBackup"))
    }

    @Test
    fun mergedManifest_providersAreExactlyTheAllowedSet() {
        val expected = listOf(
            "androidx.startup.InitializationProvider",
            "com.google.firebase.provider.FirebaseInitProvider",
            "com.squareup.picasso.PicassoProvider",
        )
        assertEquals(expected, names("provider").sorted())
    }

    @Test
    fun mergedManifest_startupHasNoAdsSdkInitializer() {
        val providers = manifest.getElementsByTagName("provider")
        val startup = (0 until providers.length).map { providers.item(it) as Element }
            .single { it.getAttributeNS(ANDROID_NS, "name") == "androidx.startup.InitializationProvider" }
        val nodes = startup.getElementsByTagName("meta-data")
        val initializers = (0 until nodes.length).map { (nodes.item(it) as Element).getAttributeNS(ANDROID_NS, "name") }
        // Control: the initializers of the other libraries are still there.
        assertTrue("androidx.work.WorkManagerInitializer" in initializers)
        assertFalse(
            "AdsSdkInitializer starts the Unity SDK with the app",
            "com.unity3d.services.core.configuration.AdsSdkInitializer" in initializers,
        )
    }

    @Test
    fun mergedManifest_firebaseAdSignalsAreOff() {
        val application = manifest.getElementsByTagName("application").item(0)
        val metaData = (0 until application.childNodes.length).map { application.childNodes.item(it) }
            .filterIsInstance<Element>()
            .filter { it.tagName == "meta-data" }
        val keys = listOf(
            "google_analytics_adid_collection_enabled",
            "google_analytics_default_allow_ad_storage",
            "google_analytics_default_allow_ad_user_data",
            "google_analytics_default_allow_ad_personalization_signals",
        )
        for (key in keys) {
            val values = metaData.filter { it.getAttributeNS(ANDROID_NS, "name") == key }
                .map { it.getAttributeNS(ANDROID_NS, "value") }
            assertEquals(key, listOf("false"), values)
        }
    }

    @Test
    fun mergedManifest_backupRulesAreTheAppsOwn() {
        val application = manifest.getElementsByTagName("application").item(0) as Element
        assertEquals("@xml/data_extraction_rules", application.getAttributeNS(ANDROID_NS, "dataExtractionRules"))
        assertEquals("@xml/backup_rules", application.getAttributeNS(ANDROID_NS, "fullBackupContent"))
    }

    private companion object {
        const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
        const val MERGED_MANIFEST =
            "build/intermediates/merged_manifest/stagingDebug/processStagingDebugMainManifest/AndroidManifest.xml"
    }
}
