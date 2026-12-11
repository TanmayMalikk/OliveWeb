// Drives real Android PIN prompts during safe-app security tests.
package com.olive.app

import android.app.UiAutomation
import android.app.KeyguardManager
import android.os.ParcelFileDescriptor
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*

// Drive the actual Android prompt and Keystore operation on a prepared disposable emulator.
internal class DeviceCredentialTestDriver(
    private val compose: ComposeTestRule,
    private val automation: UiAutomation = InstrumentationRegistry.getInstrumentation().uiAutomation
) {
    // Prepares only an Android emulator with the known UI-test PIN; physical devices are rejected.
    fun ensurePhonePin() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val keyguard = context.getSystemService(KeyguardManager::class.java)
        val emulator = shellOutput("getprop ro.kernel.qemu").trim() == "1"
        assertTrue("Device-lock tests may only run on a disposable emulator.", emulator)
        if (!keyguard.isDeviceSecure) {
            val result = shellOutput("locksettings set-pin 246810")
            assertTrue(
                "Could not configure the disposable emulator PIN: $result",
                result.contains("Pin set to '246810'")
            )
            compose.waitUntil(10_000) { keyguard.isDeviceSecure }
        }
        // Fail at preparation with the Keystore cause instead of waiting for a prompt that cannot open.
        val challenge = try {
            com.olive.app.security.DeviceLockKey("ui-test-readiness").prepare("credential-probe", null)
        } catch (failure: Exception) {
            throw AssertionError("The emulator could not prepare a device-authenticated key: ${failure.message}", failure)
        }
        challenge.close()
    }

    // Checks the confirm phone pin step with the test's sample data.
    fun confirmPhonePin() {
        waitForPhonePin()
        // This PIN belongs only to the disposable emulator used by this test run.
        val digitNode: (AccessibilityNodeInfo, Char) -> Boolean = { node, digit ->
            val label = digit.toString()
            val resource = node.viewIdResourceName.orEmpty()
            node.isClickable && (
                node.text?.toString() == label ||
                    node.contentDescription?.toString() == label ||
                    resource.endsWith("key$label") || resource.endsWith("digit_$label")
                )
        }
        val hasOnScreenKeypad = findNode(automation.rootInActiveWindow) { digitNode(it, '2') } != null
        if (hasOnScreenKeypad) {
            "246810".forEach { digit ->
                compose.waitUntil(5_000) {
                    findNode(automation.rootInActiveWindow) { digitNode(it, digit) }
                        ?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true
                }
                automation.waitForIdle(150, 3_000)
            }
            compose.waitUntil(5_000) {
                findNode(automation.rootInActiveWindow) { it.viewIdResourceName == "com.android.systemui:id/key_enter" && it.isEnabled }
                    ?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true
            }
        } else {
            shell("input text 246810")
            shell("input keyevent 66")
        }
    }

    // Checks the wait for phone pin step with the test's sample data.
    fun waitForPhonePin() {
        try {
            compose.waitUntil(20_000) {
                val root = automation.rootInActiveWindow
                // The cover's search box is also an EditText; only accept the system credential window.
                if (root == null || root.packageName?.toString() == "com.olive.app") return@waitUntil false
                val field =
                    findNode(root) { it.className?.toString() == "android.widget.EditText" || it.viewIdResourceName == "cred_pin_pad" }
                if (field != null) true else {
                    findNode(root) {
                        it.text?.toString()?.contains("Use PIN", ignoreCase = true) == true
                    }
                        ?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    val hasPinText = findNode(root) {
                        it.text?.toString()?.contains("PIN", ignoreCase = true) == true
                    } != null
                    val hasDigitKey = findNode(root) {
                        it.className?.toString() == "android.widget.Button" &&
                                it.text?.toString()?.length == 1 && it.text?.toString()?.all(Char::isDigit) == true
                    } != null
                    hasPinText || hasDigitKey
                }
            }
            } catch (failure: androidx.compose.ui.test.ComposeTimeoutException) {
            val root = automation.rootInActiveWindow
            val labels = mutableListOf<String>()
            fun collect(node: AccessibilityNodeInfo?) {
                if (node == null || labels.size >= 30) return
                if (!node.isPassword && node.className?.toString() != "android.widget.EditText") {
                    node.text?.toString()?.takeIf(String::isNotBlank)?.let { labels += it.take(160) }
                }
                for (index in 0 until node.childCount) collect(node.getChild(index))
            }
            collect(root)
            throw AssertionError("Android credential prompt did not appear. Active package=${root?.packageName}; visible labels=$labels", failure)
        }
        // SystemUI creates keypad nodes before its opening animation starts accepting PIN input.
        automation.waitForIdle(1_000, 5_000)
    }


    // Finds the node needed by this test.
    private fun findNode(
        node: AccessibilityNodeInfo?,
        predicate: (AccessibilityNodeInfo) -> Boolean
    ): AccessibilityNodeInfo? {
        if (node == null) return null
        if (predicate(node)) return node
        for (index in 0 until node.childCount) findNode(
            node.getChild(index),
            predicate
        )?.let { return it }
        return null
    }

    // Runs a device command needed by this test.
    fun shell(command: String) {
        shellOutput(command)
    }

    // Runs a device command and returns its text output to the test.
    private fun shellOutput(command: String): String {
        val fd = automation.executeShellCommand(command)
        return ParcelFileDescriptor.AutoCloseInputStream(fd).use {
            it.readBytes().toString(Charsets.UTF_8)
        }
    }
}
