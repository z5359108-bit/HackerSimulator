package com.cyberreign.hackersim.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.cyberreign.hackersim.R
import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.game.AchievementEngine
import com.cyberreign.hackersim.game.Economy
import com.cyberreign.hackersim.game.TickEngine
import com.cyberreign.hackersim.util.EventLog
import com.cyberreign.hackersim.util.Fmt

class WalletFragment : Fragment() {

    private val listener = { _: Any -> refresh() }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_wallet, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<Button>(R.id.btn_deposit).setOnClickListener { amountView()?.let { Economy.deposit(it) ; refresh() } }
        view.findViewById<Button>(R.id.btn_withdraw).setOnClickListener { amountView()?.let { Economy.withdraw(it) ; refresh() } }
        view.findViewById<Button>(R.id.btn_loan).setOnClickListener { amountView()?.let { Economy.takeLoan(it) ; refresh() } }
        view.findViewById<Button>(R.id.btn_repay).setOnClickListener { amountView()?.let { Economy.repay(it) ; refresh() } }
        view.findViewById<Button>(R.id.btn_buy_btc).setOnClickListener {
            amountView()?.let { n ->
                if (Economy.buyBtc(n)) GameRepository.meta.put("btc_invested", GameRepository.meta.optLong("btc_invested", 0) + n)
                refresh()
            }
        }
        view.findViewById<Button>(R.id.btn_sell_btc).setOnClickListener {
            val p = GameRepository.state
            if (p.btc > 0) {
                val invested = GameRepository.meta.optLong("btc_invested", 0)
                val gained = Economy.sellBtc(p.btc)
                val profit = gained - invested
                if (profit > 0) GameRepository.meta.put("btc_profit", GameRepository.meta.optLong("btc_profit", 0) + profit)
                GameRepository.meta.put("btc_invested", 0L)
                AchievementEngine.checkAll(p)
            }
            refresh()
        }

        TickEngine.subscribe(listener)
        refresh()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        TickEngine.unsubscribe(listener)
    }

    private fun amountView(): Long? {
        val v = view?.findViewById<EditText>(R.id.wallet_amount)?.text?.toString()?.toLongOrNull()
        if (v == null || v <= 0) {
            EventLog.add("BANKA", "geçersiz miktar")
            return null
        }
        return v
    }

    private fun refresh() {
        val view = view ?: return
        val p = GameRepository.state
        view.findViewById<TextView>(R.id.wallet_balance).text =
            "Cüzdan: ${Fmt.credits(p.credits)}\nBanka: ${Fmt.credits(p.bankCredits)}\nBorç: ${Fmt.credits(p.debt)}"
        view.findViewById<TextView>(R.id.wallet_btc).text =
            "BTC: ${Fmt.btc(p.btc)}\nFiyat: ${Fmt.price(Economy.btcPrice)}\nDeğer: ${Fmt.credits((p.btc * Economy.btcPrice).toLong())}"
        view.findViewById<BtcChartView>(R.id.btc_chart).invalidate()
    }
}
