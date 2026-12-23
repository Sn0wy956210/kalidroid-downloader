package com.sn0wkali.app

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    private enum class Page(val label: String) {
        HOME("Home"),
        TERMINAL("Terminal"),
        TOOLS("Tools"),
        DOWNLOADS("Files"),
        DEVICE("Device")
    }

    private lateinit var pageContent: LinearLayout
    private lateinit var navigation: LinearLayout
    private var selectedPage = Page.HOME

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(color(R.color.snow_bg))
        }
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        root.addView(buildHeader(), LinearLayout.LayoutParams(MATCH, WRAP))

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            setPadding(dp(20), dp(8), dp(20), dp(24))
        }
        pageContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scroll.addView(pageContent)
        root.addView(scroll, LinearLayout.LayoutParams(MATCH, 0, 1f))

        navigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(10), dp(8), dp(10))
            setBackgroundColor(color(R.color.snow_panel))
        }
        root.addView(navigation, LinearLayout.LayoutParams(MATCH, WRAP))

        setContentView(root)
        renderPage()
    }

    private fun buildHeader(): View = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(22), dp(20), dp(22), dp(12))
        addView(label("SN0W-KALI", 20, R.color.snow_text, bold = true, mono = true))
        addView(label("ANDROID SECURITY WORKSPACE", 10, R.color.snow_blue, bold = true, mono = true))
    }

    private fun renderPage() {
        pageContent.removeAllViews()
        when (selectedPage) {
            Page.HOME -> showHome()
            Page.TERMINAL -> showTerminal()
            Page.TOOLS -> showTools()
            Page.DOWNLOADS -> showDownloads()
            Page.DEVICE -> showDevice()
        }
        renderNavigation()
    }

    private fun showHome() {
        pageContent.addView(label("Your Kali workspace", 28, R.color.snow_text, bold = true))
        pageContent.addView(label(
            "A mobile control center for your security environment.",
            14,
            R.color.snow_muted
        ), spaced(top = 6, bottom = 18))

        val status = panel().apply {
            addView(label("ENVIRONMENT STATUS", 11, R.color.snow_blue, bold = true, mono = true))
            addView(label("Not connected", 20, R.color.snow_text, bold = true), spaced(top = 10))
            addView(label(
                "This preview does not install Linux or execute terminal commands.",
                13,
                R.color.snow_muted
            ), spaced(top = 6))
            addView(actionButton("Environment setup is not available yet", enabled = false), spaced(top = 16))
        }
        pageContent.addView(status, spaced(bottom = 18))

        pageContent.addView(sectionTitle("WORKSPACE"), spaced(bottom = 10))
        pageContent.addView(quickLink("Terminal", "Open the terminal preview", Page.TERMINAL), spaced(bottom = 10))
        pageContent.addView(quickLink("Security tools", "Browse tools planned for the environment", Page.TOOLS), spaced(bottom = 10))
        pageContent.addView(quickLink("Downloads", "View environment download status", Page.DOWNLOADS), spaced(bottom = 18))

        val device = panel().apply {
            addView(label("DEVICE", 11, R.color.snow_blue, bold = true, mono = true))
            addView(label("${Build.MANUFACTURER} ${Build.MODEL}", 17, R.color.snow_text, bold = true), spaced(top = 10))
            addView(label("Android ${Build.VERSION.RELEASE} · ${primaryAbi()}", 13, R.color.snow_muted), spaced(top = 4))
            addView(actionButton("View device details") {
                selectedPage = Page.DEVICE
                renderPage()
            }, spaced(top = 14))
        }
        pageContent.addView(device)

        pageContent.addView(sectionTitle("KALI NETHUNTER"), spaced(top = 18, bottom = 10))
        pageContent.addView(panel().apply {
            addView(label(
                "Open the installed NetHunter app from here when it is available on this device.",
                14,
                R.color.snow_muted
            ))
            addView(actionButton("Open NetHunter") { openNetHunter() }, spaced(top = 14))
        })
    }

    private fun showTerminal() {
        pageContent.addView(label("Terminal", 28, R.color.snow_text, bold = true))
        pageContent.addView(label("Command line preview", 14, R.color.snow_muted), spaced(top = 6, bottom = 18))
        pageContent.addView(panel().apply {
            addView(label("PREVIEW MODE", 11, R.color.snow_blue, bold = true, mono = true))
            addView(label(
                "No Kali environment is connected. Commands entered here would not run, so terminal input is not enabled.",
                14,
                R.color.snow_muted
            ), spaced(top = 10, bottom = 16))
            val console = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(16), dp(14), dp(16))
                background = rounded(R.color.snow_bg, 12)
                addView(label("[sn0w@android:~]", 13, R.color.snow_green, mono = true))
                addView(label("\$ >", 13, R.color.snow_cyan, mono = true), spaced(top = 8))
                addView(label("Waiting for a Linux environment", 12, R.color.snow_muted, mono = true), spaced(top = 14))
            }
            addView(console, matchWrap())
        })
        pageContent.addView(label(
            "The terminal will become interactive after an on-device environment is implemented.",
            13,
            R.color.snow_muted
        ), spaced(top = 14))
    }

    private fun showTools() {
        pageContent.addView(label("Security tools", 28, R.color.snow_text, bold = true))
        pageContent.addView(label("Planned package catalog", 14, R.color.snow_muted), spaced(top = 6, bottom = 18))
        pageContent.addView(panel().apply {
            addView(label(
                "Packages cannot be installed until the Kali environment and package manager are connected.",
                14,
                R.color.snow_muted
            ))
        }, spaced(bottom = 14))
        listOf(
            "nmap" to "Network discovery and security auditing",
            "sqlmap" to "SQL injection testing automation",
            "john" to "Password security auditing",
            "metasploit-framework" to "Penetration testing framework"
        ).forEach { (name, description) ->
            pageContent.addView(panel().apply {
                addView(label(name, 17, R.color.snow_text, bold = true, mono = true))
                addView(label(description, 13, R.color.snow_muted), spaced(top = 5))
                addView(label("NOT INSTALLED", 10, R.color.snow_blue, bold = true, mono = true), spaced(top = 12))
            }, spaced(bottom = 10))
        }
    }

    private fun showDownloads() {
        pageContent.addView(label("Downloads", 28, R.color.snow_text, bold = true))
        pageContent.addView(label("Environment files and packages", 14, R.color.snow_muted), spaced(top = 6, bottom = 18))
        pageContent.addView(panel().apply {
            addView(label("No downloads yet", 18, R.color.snow_text, bold = true))
            addView(label(
                "Downloads will be listed here after a trusted environment source and verification flow are configured.",
                14,
                R.color.snow_muted
            ), spaced(top = 8))
        })
    }

    private fun showDevice() {
        pageContent.addView(label("Device", 28, R.color.snow_text, bold = true))
        pageContent.addView(label("Compatibility information", 14, R.color.snow_muted), spaced(top = 6, bottom = 18))
        val values = listOf(
            "Manufacturer" to Build.MANUFACTURER,
            "Model" to Build.MODEL,
            "Android version" to Build.VERSION.RELEASE,
            "API level" to Build.VERSION.SDK_INT.toString(),
            "Architecture" to primaryAbi()
        )
        values.forEach { (key, value) ->
            pageContent.addView(panel().apply {
                addView(label(key.uppercase(), 10, R.color.snow_blue, bold = true, mono = true))
                addView(label(value, 16, R.color.snow_text), spaced(top = 7))
            }, spaced(bottom = 10))
        }
        pageContent.addView(label(
            "Compatibility checks for a Kali environment are not available in this preview.",
            13,
            R.color.snow_muted
        ), spaced(top = 6))
    }

    private fun renderNavigation() {
        navigation.removeAllViews()
        Page.values().forEach { page ->
            val selected = selectedPage == page
            val item = TextView(this).apply {
                text = page.label
                gravity = Gravity.CENTER
                textSize = 11f
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                setTextColor(color(if (selected) R.color.snow_cyan else R.color.snow_muted))
                setPadding(dp(3), dp(8), dp(3), dp(8))
                isSelected = selected
                setOnClickListener {
                    if (selectedPage != page) {
                        selectedPage = page
                        renderPage()
                    }
                }
            }
            navigation.addView(item, LinearLayout.LayoutParams(0, WRAP, 1f))
        }
    }

    private fun quickLink(title: String, detail: String, page: Page): View =
        panel().apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val text = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                addView(label(title, 16, R.color.snow_text, bold = true))
                addView(label(detail, 12, R.color.snow_muted), spaced(top = 4))
            }
            addView(text, LinearLayout.LayoutParams(0, WRAP, 1f))
            addView(label(">", 24, R.color.snow_blue, bold = true))
            setOnClickListener {
                selectedPage = page
                renderPage()
            }
        }

    private fun openNetHunter() {
        val intent = packageManager.getLaunchIntentForPackage("com.offsec.nethunter")
        if (intent == null) {
            Toast.makeText(this, "Kali NetHunter is not installed.", Toast.LENGTH_SHORT).show()
        } else {
            startActivity(intent)
        }
    }

    private fun primaryAbi(): String = Build.SUPPORTED_ABIS.firstOrNull() ?: "Unknown"

    private fun panel(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(16), dp(16), dp(16))
        background = rounded(R.color.snow_panel, 14)
    }

    private fun actionButton(text: String, enabled: Boolean = true, action: (() -> Unit)? = null): MaterialButton =
        MaterialButton(this).apply {
            this.text = text
            isEnabled = enabled
            isAllCaps = false
            textSize = 13f
            setTextColor(color(if (enabled) R.color.snow_bg else R.color.snow_muted))
            backgroundTintList = ContextCompat.getColorStateList(
                this@MainActivity,
                if (enabled) R.color.snow_blue else R.color.snow_panel_light
            )
            cornerRadius = dp(10)
            minimumHeight = dp(48)
            action?.let { callback -> setOnClickListener { callback() } }
        }

    private fun sectionTitle(text: String): TextView = label(text, 11, R.color.snow_blue, bold = true, mono = true)

    private fun label(
        text: String,
        size: Int,
        textColor: Int,
        bold: Boolean = false,
        mono: Boolean = false
    ): TextView = TextView(this).apply {
        this.text = text
        textSize = size.toFloat()
        setTextColor(color(textColor))
        if (mono) typeface = Typeface.create("monospace", if (bold) Typeface.BOLD else Typeface.NORMAL)
        else if (bold) setTypeface(typeface, Typeface.BOLD)
        includeFontPadding = true
    }

    private fun rounded(colorResource: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color(colorResource))
            cornerRadius = dp(radius).toFloat()
        }

    private fun spaced(top: Int = 0, bottom: Int = 0): LinearLayout.LayoutParams =
        matchWrap().apply {
            if (top != 0 || bottom != 0) setMargins(0, dp(top), 0, dp(bottom))
        }

    private fun matchWrap() = LinearLayout.LayoutParams(MATCH, WRAP)

    private fun color(resource: Int) = ContextCompat.getColor(this, resource)

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private companion object {
        const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
        const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT
    }
}
