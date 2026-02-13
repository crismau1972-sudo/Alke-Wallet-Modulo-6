package com.cgatical.alkewallet

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.cgatical.alkewallet.databinding.ActivityMainBinding
import com.cgatical.alkewallet.ui.adapter.TransactionAdapter
import com.cgatical.alkewallet.ui.login.LoginActivity
import com.cgatical.alkewallet.ui.main.MainViewModel
import com.cgatical.alkewallet.utils.ViewModelFactory
import com.squareup.picasso.Picasso
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var transactionAdapter: TransactionAdapter

    // Me traigo el id del usuario logueado desde el intent
    private var userId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userId = intent.getIntExtra("USER_ID", 0)

        setupViewModel()
        setupRecyclerView()
        setupObservers()
        setupListeners()

        viewModel.setCurrentUser(userId)
    }

    private fun setupViewModel() {
        val factory = ViewModelFactory.getInstance(this)
        viewModel = ViewModelProvider(this, factory)[MainViewModel::class.java]
    }

    private fun setupRecyclerView() {
        transactionAdapter = TransactionAdapter()
        binding.rvTransactions.apply {
            adapter = transactionAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
    }

    private fun setupObservers() {
        // Me suscribo a la lista de transacciones para refrescar el Recycler
        lifecycleScope.launch {
            viewModel.transactions.collectLatest { transactions ->
                transactionAdapter.submitList(transactions)
            }
        }

        // Escucho cambios de saldo y los dejo reflejados en la UI
        lifecycleScope.launch {
            viewModel.balance.collectLatest { balance ->
                binding.tvBalance.text = "Saldo: $${String.format("%.2f", balance)}"
            }
        }

        // Cuando cambia el nombre del usuario, también actualizo saludo y foto
        lifecycleScope.launch {
            viewModel.userName.collectLatest { name ->
                binding.tvWelcome.text = "Bienvenido, $name"

                // Genero una URL de perfil simple en base al nombre (placeholder remoto)
                val defaultProfileUrl =
                    "https://ui-avatars.com/api/?name=${name.replace(" ", "+")}&background=0D8ABC&color=FFFFFF"

                // Acá cargo la imagen de perfil; si después la BD trae profileImageUrl, la puedes usar en vez de esta
                Picasso.get()
                    .load(defaultProfileUrl)
                    .placeholder(R.drawable.ic_person_placeholder) // Ícono local mientras carga
                    .error(R.drawable.ic_person_placeholder)       // Si falla la URL, muestro el ícono
                    .fit()
                    .centerCrop()
                    .into(binding.imageProfile)
            }
        }

        // Errores que quiero informar con Toast
        viewModel.errorMessage.observe(this) { msg ->
            msg?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }
    }

    private fun setupListeners() {
        binding.btnDeposit.setOnClickListener {
            showAmountDialog("DEPOSIT")
        }

        binding.btnWithdraw.setOnClickListener {
            showAmountDialog("WITHDRAW")
        }

        binding.btnLogout.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        // Si más adelante agrego un botón de sync, lo engancho acá:
        // binding.btnSync.setOnClickListener { viewModel.syncWithServer() }
    }

    private fun showAmountDialog(type: String) {
        val title = if (type == "DEPOSIT") "Depositar" else "Retirar"
        val inputEditText = EditText(this).apply {
            hint = "Ingrese monto"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                    android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }

        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage("¿Cuánto desea $title?")
            .setView(inputEditText)
            .setPositiveButton("Confirmar") { _, _ ->
                val amountText = inputEditText.text.toString()
                if (amountText.isNotBlank()) {
                    val amount = amountText.toDoubleOrNull()
                    if (amount != null && amount > 0) {
                        lifecycleScope.launch {
                            val currentBalance = viewModel.balance.value
                            if (type == "WITHDRAW" && amount > currentBalance) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Saldo insuficiente",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                viewModel.createTransaction(
                                    type = type,
                                    amount = amount,
                                    description = if (type == "DEPOSIT") "Depósito" else "Retiro"
                                )
                            }
                        }
                    } else {
                        Toast.makeText(this, "Monto inválido", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Debe ingresar un monto", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .create()
            .show()
    }
}
