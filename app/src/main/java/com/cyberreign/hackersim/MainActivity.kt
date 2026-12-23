package com.cyberreign.hackersim

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.game.TickEngine
import com.cyberreign.hackersim.game.TraceSystem
import com.cyberreign.hackersim.ui.AchievementsFragment
import com.cyberreign.hackersim.ui.DashboardFragment
import com.cyberreign.hackersim.ui.MissionsFragment
import com.cyberreign.hackersim.ui.NetworkFragment
import com.cyberreign.hackersim.ui.SettingsFragment
import com.cyberreign.hackersim.ui.ShopFragment
import com.cyberreign.hackersim.ui.SkillsFragment
import com.cyberreign.hackersim.ui.TerminalFragment
import com.cyberreign.hackersim.ui.WalletFragment
import com.cyberreign.hackersim.util.Fmt
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var headerHandle: TextView
    private lateinit var headerCredits: TextView
    private lateinit var headerHeat: TextView
    private lateinit var headerHeatBar: ProgressBar

    private val stateListener = { _: Any -> runOnUiThread { refreshHeader() } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GameRepository.init(this)
        setContentView(R.layout.activity_main)

        headerHandle = findViewById(R.id.header_handle)
        headerCredits = findViewById(R.id.header_credits)
        headerHeat = findViewById(R.id.header_heat)
        headerHeatBar = findViewById(R.id.header_heat_bar)

        val nav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        nav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> showFragment("dashboard")
                R.id.nav_terminal -> showFragment("terminal")
                R.id.nav_network -> showFragment("network")
                R.id.nav_missions -> showFragment("missions")
                R.id.nav_wallet -> showFragment("wallet")
            }
            true
        }

        if (savedInstanceState == null) {
            showFragment("dashboard")
        }
        refreshHeader()
    }

    override fun onResume() {
        super.onResume()
        TickEngine.start()
        GameRepository.subscribe { runOnUiThread { refreshHeader() } }
        refreshHeader()
    }

    override fun onPause() {
        super.onPause()
        GameRepository.persist()
        TickEngine.stop()
        GameRepository.unsubscribe { runOnUiThread { refreshHeader() } }
    }

    private fun refreshHeader() {
        if (!GameRepository.initialized) return
        val p = GameRepository.state
        headerHandle.text = "${p.handle}  Lv${p.level}"
        headerCredits.text = Fmt.credits(p.credits)
        headerHeat.text = "HEAT ${p.heat} [${TraceSystem.heatLabel(p.heat)}]"
        headerHeatBar.progress = p.heat
        headerHeat.setTextColor(
            if (p.heat >= 70) R.color.neon_red.toIntColor()
            else if (p.heat >= 40) R.color.neon_amber.toIntColor()
            else R.color.text_dim.toIntColor()
        )
    }

    private fun Int.toIntColor(): Int =
        androidx.core.content.ContextCompat.getColor(this@MainActivity, this)

    fun showFragment(tag: String) {
        val existing = supportFragmentManager.findFragmentByTag(tag)
        val target: Fragment = existing ?: when (tag) {
            "dashboard" -> DashboardFragment()
            "terminal" -> TerminalFragment()
            "network" -> NetworkFragment()
            "missions" -> MissionsFragment()
            "wallet" -> WalletFragment()
            "shop" -> ShopFragment()
            "skills" -> SkillsFragment()
            "achievements" -> AchievementsFragment()
            "settings" -> SettingsFragment()
            else -> DashboardFragment()
        }
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(R.anim.slide_in, R.anim.fade_out, R.anim.fade_in, R.anim.fade_out)
            .replace(R.id.fragment_container, target, tag)
            .commit()
    }

    fun openSection(tag: String) = showFragment(tag)
}
