package rw.ijisho.umuhinzi

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private val forest = Color.rgb(16, 41, 29)
    private val green = Color.rgb(32, 139, 80)
    private val cream = Color.rgb(247, 249, 243)
    private val muted = Color.rgb(104, 119, 108)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = forest
        window.navigationBarColor = forest
        showHome()
    }

    private fun text(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun showHome() {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(cream)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 28)
        }

        root.addView(text("IJISHO RY'UMUHINZI", 23f, forest, true))
        root.addView(text("SMART POCKET CROP DOCTOR", 11f, green, true))

        addSpace(root, 30)

        root.addView(text("Murakaza neza! 🌱", 25f, forest, true))
        root.addView(text(
            "Umufasha wawe mu kumenya ubuzima bw'ibihingwa.",
            15f, muted
        ))

        addSpace(root, 26)

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 24)
            setBackgroundColor(forest)
        }

        hero.addView(text("🌿", 38f, Color.WHITE))
        hero.addView(text("Crop Health Scanner", 21f, Color.WHITE, true))
        hero.addView(text(
            "Fata ifoto y'ikibabi kugira ngo dutangire kugisuzuma.",
            14f, Color.WHITE
        ))

        addSpace(hero, 20)

        val scanButton = Button(this).apply {
            text = "START CROP SCAN"
            setTextColor(forest)
            setOnClickListener {
                showMessage(
                    "Camera diagnosis izongerwamo mu ntambwe ikurikira."
                )
            }
        }
        hero.addView(scanButton)
        root.addView(hero)

        addSpace(root, 26)
        root.addView(text("IBIHINGWA DUSHYIGIKIRA", 16f, forest, true))
        addSpace(root, 12)

        val crops = listOf(
            "🌽  Ibigori  •  Maize",
            "🫘  Ibishyimbo  •  Beans",
            "🌿  Imyumbati  •  Cassava",
            "🍅  Inyanya  •  Tomatoes",
            "🥔  Ibirayi  •  Irish potatoes"
        )

        crops.forEach { crop ->
            val item = text(crop, 16f, forest, true)
            item.setPadding(15, 16, 15, 16)
            item.setBackgroundColor(Color.WHITE)

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = 9
            root.addView(item, params)
        }

        addSpace(root, 20)
        root.addView(text("OFFLINE-FIRST AGRICULTURAL AI", 12f, green, true))
        root.addView(text(
            "Built to bring crop health intelligence closer to every farmer.",
            13f, muted
        ))

        scroll.addView(root)
        setContentView(scroll)
    }

    private fun addSpace(parent: LinearLayout, height: Int) {
        parent.addView(android.view.View(this),
            LinearLayout.LayoutParams(1, height))
    }

    private fun showMessage(message: String) {
        android.widget.Toast.makeText(
            this, message, android.widget.Toast.LENGTH_LONG
        ).show()
    }
}
