package com.kl.kopwar

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class ScreenReaderService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: ScreenReaderService? = null
            private set

        fun getCurrentScreenText(): String {
            val service = instance ?: return ""
            val sb = StringBuilder()

            val root = service.rootInActiveWindow
            if (root != null && root.packageName?.toString() != "com.kl.kopwar") {
                collectText(root, sb)
            } else {
                val windowList = service.windows
                if (windowList != null) {
                    for (window in windowList) {
                        val winRoot = window.root ?: continue
                        val pkg = winRoot.packageName?.toString()
                        if (pkg == "com.kl.kopwar" || pkg == "com.android.systemui") continue
                        collectText(winRoot, sb)
                        if (sb.length >= 6000) break
                    }
                }
            }

            return sb.toString().trim().take(6000)
        }

        private fun collectText(node: AccessibilityNodeInfo?, sb: StringBuilder) {
            if (node == null || sb.length >= 6000) return

            val text = node.text?.toString()?.trim()
            if (!text.isNullOrEmpty()) {
                sb.append(text).append('\n')
            } else {
                val desc = node.contentDescription?.toString()?.trim()
                if (!desc.isNullOrEmpty()) {
                    sb.append(desc).append('\n')
                }
            }

            for (i in 0 until node.childCount) {
                collectText(node.getChild(i), sb)
                if (sb.length >= 6000) break
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Screen text is read on demand when the user asks a question.
    }

    override fun onInterrupt() {
        // No-op
    }

    override fun onDestroy() {
        super.onDestroy()
        if (instance === this) {
            instance = null
        }
    }
}
