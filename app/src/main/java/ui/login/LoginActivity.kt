package com.cgatical.alkewallet.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.cgatical.alkewallet.MainActivity
import com.cgatical.alkewallet.databinding.ActivityLoginBinding
import com.cgatical.alkewallet.utils.ViewModelFactory

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    // ViewModel amarrado a esta Activity, usando mi factory central
    private val loginViewModel: LoginViewModel by viewModels {
        ViewModelFactory.getInstance(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        loginViewModel.loginState.observe(this) { state ->
            when (state) {
                is LoginState.Loading -> {
                    // Muestro el loader y deshabilito botones mientras procesa
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnLogin.isEnabled = false
                    binding.tvRegister.isEnabled = false
                }
                is LoginState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    binding.tvRegister.isEnabled = true

                    val user = state.user
                    Toast.makeText(
                        this,
                        "Bienvenido ${user.name}",
                        Toast.LENGTH_SHORT
                    ).show()

                    val intent = Intent(this, MainActivity::class.java).apply {
                        putExtra("USER_ID", user.id)
                        putExtra("USER_NAME", user.name)
                    }
                    startActivity(intent)
                    finish()
                }
                is LoginState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    binding.tvRegister.isEnabled = true

                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()
            loginViewModel.login(email, password)
        }

        binding.tvRegister.setOnClickListener {
            showRegisterDialog()
        }
    }

    private fun showRegisterDialog() {
        // Diálogo simple para crear usuario nuevo
        val dialogView = LayoutInflater.from(this).inflate(
            com.cgatical.alkewallet.R.layout.dialog_register_simple,
            null,
            false
        )

        val etName = dialogView.findViewById<EditText>(com.cgatical.alkewallet.R.id.etName)
        val etEmail = dialogView.findViewById<EditText>(com.cgatical.alkewallet.R.id.etEmail)
        val etPassword = dialogView.findViewById<EditText>(com.cgatical.alkewallet.R.id.etPassword)

        AlertDialog.Builder(this)
            .setTitle("Crear cuenta")
            .setView(dialogView)
            .setPositiveButton("Registrar") { _, _ ->
                val name = etName.text.toString()
                val email = etEmail.text.toString()
                val password = etPassword.text.toString()
                loginViewModel.register(email, password, name)
            }
            .setNegativeButton("Cancelar", null)
            .create()
            .show()
    }
}
