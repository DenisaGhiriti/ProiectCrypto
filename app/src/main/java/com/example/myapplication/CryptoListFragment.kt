package com.example.myapplication

import android.os.Bundle
import android.view.View
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.data.CryptoRepository
import com.example.myapplication.data.db.DbProvider
import com.example.myapplication.databinding.FragmentCryptoListBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CryptoListFragment : Fragment(R.layout.fragment_crypto_list) {

    private var _b: FragmentCryptoListBinding? = null
    private val b get() = _b!!

    private lateinit var adapter: CoinAdapter
    private lateinit var repo: CryptoRepository

    private var all: List<CoinUi> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentCryptoListBinding.bind(view)

        // repo (Room + API)
        val db = DbProvider.get(requireContext())
        repo = CryptoRepository(db.portfolioDao(), db.alertsDao())

        adapter = CoinAdapter { coin ->
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, CoinDetailsFragment.newInstance(coin.id))
                .addToBackStack(null)
                .commit()
        }

        b.recycler.layoutManager = LinearLayoutManager(requireContext())
        b.recycler.adapter = adapter

        b.btnRefresh.setOnClickListener { loadMarket() }

        // Dacă ai EditText cu id etSearch în layout:
        // (dacă nu îl ai, poți comenta blocul ăsta)
        b.etSearch.addTextChangedListener { text ->
            val q = text?.toString()?.trim()?.lowercase().orEmpty()
            val filtered = if (q.isEmpty()) {
                all
            } else {
                all.filter { c ->
                    c.name.lowercase().contains(q) || c.symbol.lowercase().contains(q)
                }
            }
            adapter.submitList(filtered)
        }

        loadMarket()
    }

    private fun loadMarket() {
        viewLifecycleOwner.lifecycleScope.launch {
            // poți pune disable button în timp ce încarcă (opțional)
            b.btnRefresh.isEnabled = false

            val list = try {
                withContext(Dispatchers.IO) { repo.getMarket() }
            } catch (e: Exception) {
                // dacă pică internetul / API, păstrează lista veche
                emptyList()
            }

            if (list.isNotEmpty()) {
                all = list
                adapter.submitList(list)
            }

            b.btnRefresh.isEnabled = true
        }
    }

    override fun onDestroyView() {
        _b = null
        super.onDestroyView()
    }
}
