package com.example.videogamesapp

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var edtUser: EditText
    private lateinit var edtPass: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializar SharedPreferences
        sharedPreferences = getSharedPreferences("UserData", Context.MODE_PRIVATE)

        // Inicializar vistas
        edtUser = findViewById(R.id.edtUser)
        edtPass = findViewById(R.id.edtPass)
        val btnLogin: Button = findViewById(R.id.btnLogin)
        val btnRegister: Button = findViewById(R.id.btnRegister)
        val btnExit: Button = findViewById(R.id.btnExit)

        // Configurar listeners
        btnLogin.setOnClickListener { handleLogin() }
        btnRegister.setOnClickListener { handleRegister() }
        btnExit.setOnClickListener { finish() }

        // Mostrar usuarios existentes
        debugShowAllUsers()
    }

    private fun handleLogin() {
        val user = edtUser.text.toString().trim()
        val pass = edtPass.text.toString().trim()

        if (user.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        if (loginUser(user, pass)) {
            Toast.makeText(this, "¡Login exitoso! Bienvenido $user", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, MenuActivity::class.java)
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleRegister() {
        val user = edtUser.text.toString().trim()
        val pass = edtPass.text.toString().trim()

        if (user.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        if (user.length < 3) {
            Toast.makeText(this, "El usuario debe tener al menos 3 caracteres", Toast.LENGTH_SHORT).show()
            return
        }

        if (pass.length < 4) {
            Toast.makeText(this, "La contraseña debe tener al menos 4 caracteres", Toast.LENGTH_SHORT).show()
            return
        }

        if (registerUser(user, pass)) {
            Toast.makeText(this, "¡Usuario $user registrado exitosamente!", Toast.LENGTH_SHORT).show()
            // Limpiar campos después del registro
            edtUser.text.clear()
            edtPass.text.clear()

            //  Mostrar usuarios después del registro
            debugShowAllUsers()
        } else {
            Toast.makeText(this, "El usuario '$user' ya existe", Toast.LENGTH_SHORT).show()
        }
    }

    private fun registerUser(username: String, password: String): Boolean {
        return try {
            // Obtener usuarios existentes
            val usersJson = sharedPreferences.getString("users", "{}") ?: "{}"
            val users = JSONObject(usersJson)

            // Verificar si el usuario ya existe
            if (users.has(username)) {
                return false
            }

            // Agregar nuevo usuario
            users.put(username, password)

            // Guardar en SharedPreferences
            val editor = sharedPreferences.edit()
            editor.putString("users", users.toString())
            editor.apply()

            Log.d("RegisterDebug", "Usuario registrado: $username")
            true
        } catch (e: Exception) {
            Log.e("RegisterDebug", "Error al registrar usuario", e)
            Toast.makeText(this, "Error al registrar", Toast.LENGTH_SHORT).show()
            false
        }
    }

    private fun loginUser(username: String, password: String): Boolean {
        return try {
            // Obtener usuarios existentes
            val usersJson = sharedPreferences.getString("users", "{}") ?: "{}"
            val users = JSONObject(usersJson)

            // Verificar si el usuario existe y la contraseña coincide
            if (users.has(username)) {
                val storedPassword = users.getString(username)
                storedPassword == password
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e("LoginDebug", "Error al iniciar sesión", e)
            false
        }
    }

    // Función para debug: mostrar todos los usuarios registrados
    private fun debugShowAllUsers() {
        try {
            val usersJson = sharedPreferences.getString("users", "{}") ?: "{}"
            val users = JSONObject(usersJson)
            val iterator = users.keys()

            if (!iterator.hasNext()) {
                Log.d("UsersDebug", "No hay usuarios registrados")
                return
            }

            Log.d("UsersDebug", "=== USUARIOS REGISTRADOS ===")
            while (iterator.hasNext()) {
                val key = iterator.next()
                val password = users.getString(key)
                Log.d("UsersDebug", "Usuario: $key, Password: $password")
            }
            Log.d("UsersDebug", "============================")

        } catch (e: Exception) {
            Log.e("UsersDebug", "Error al leer usuarios", e)
        }
    }
}