package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.myapplication.data.CryptoRepository
import com.example.myapplication.data.db.DbProvider
import com.example.myapplication.databinding.FragmentCoinDetailsBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CoinDetailsFragment : Fragment(R.layout.fragment_coin_details) {

    companion object {
        private const val ARG_ID = "id"
        fun newInstance(id: String) = CoinDetailsFragment().apply {
            arguments = Bundle().apply { putString(ARG_ID, id) }
        }
    }

    private var _b: FragmentCoinDetailsBinding? = null
    private val b get() = _b!!

    private lateinit var repo: CryptoRepository
    private lateinit var coin: CoinUi

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentCoinDetailsBinding.bind(view)

        val db = DbProvider.get(requireContext())
        repo = CryptoRepository(db.portfolioDao(), db.alertsDao())

        val id = requireArguments().getString(ARG_ID)!!

        lifecycleScope.launch {
            coin = withContext(Dispatchers.IO) { repo.getCoinDetails(id) }
            b.tvTitle.text = "${coin.name} (${coin.symbol.uppercase()})"
            b.tvPrice.text = "$${coin.price}"
            Glide.with(this@CoinDetailsFragment).load(coin.imageUrl).into(b.ivLogo)
        }

        b.btnAdd.setOnClickListener {
            val amount = b.etAmount.text.toString().toDoubleOrNull()
            if (amount == null || amount <= 0) {
                Toast.makeText(requireContext(), "Cantitate invalidă", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val buy = b.etBuyPrice.text.toString().toDoubleOrNull() ?: coin.price

            lifecycleScope.launch(Dispatchers.IO) {
                repo.addToPortfolio(coin, amount, buy)
            }
            Toast.makeText(requireContext(), "Adăugat în portofoliu", Toast.LENGTH_SHORT).show()
        }

        b.btnAlert.setOnClickListener {
            val target = b.etAlert.text.toString().toDoubleOrNull()
            if (target == null || target <= 0) {
                Toast.makeText(requireContext(), "Preț alertă invalid", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val above = b.switchAbove.isChecked
            lifecycleScope.launch(Dispatchers.IO) { repo.createAlert(coin, target, above) }
            Toast.makeText(requireContext(), "Alertă salvată", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        _b = null
        super.onDestroyView()
    }
}
