package com.example.myapplication

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.data.CryptoRepository
import com.example.myapplication.data.db.DbProvider
import com.example.myapplication.databinding.FragmentPortfolioBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PortfolioFragment : Fragment(R.layout.fragment_portfolio) {

    private var _b: FragmentPortfolioBinding? = null
    private val b get() = _b!!

    private lateinit var repo: CryptoRepository

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentPortfolioBinding.bind(view)

        val db = DbProvider.get(requireContext())
        repo = CryptoRepository(db.portfolioDao(), db.alertsDao())

        b.btnReload.setOnClickListener { loadPortfolio() }

        loadPortfolio()
    }

    private fun loadPortfolio() {
        viewLifecycleOwner.lifecycleScope.launch {
            val items = withContext(Dispatchers.IO) { repo.getPortfolio() }

            val total = items.sumOf { it.amount * it.lastPrice }
            b.tvTotal.text = "Total: $${"%.2f".format(total)}"

            b.tvItems.text = if (items.isEmpty()) {
                "(portofoliu gol)"
            } else {
                items.joinToString("\n\n") {
                    "${it.name} (${it.symbol.uppercase()})\n" +
                            "Amount: ${it.amount}\n" +
                            "Value: $${"%.2f".format(it.amount * it.lastPrice)}"
                }
            }
        }
    }

    override fun onDestroyView() {
        _b = null
        super.onDestroyView()
    }
}
