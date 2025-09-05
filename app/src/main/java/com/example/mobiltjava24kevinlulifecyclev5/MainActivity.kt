package com.example.mobiltjava24kevinlulifecyclev5

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.firestore

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->

            val db = Firebase.firestore


            auth = FirebaseAuth.getInstance()

            val emailField = findViewById<EditText>(R.id.editTextUsername)
            val passwordField = findViewById<EditText>(R.id.editTextPassword)
            val loginButton = findViewById<Button>(R.id.button)
            val registerTextView = findViewById<TextView>(R.id.textView)

            registerTextView.setOnClickListener {
                loginButton.visibility = View.GONE
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, Register())
                    .addToBackStack(null) // optional: enables back navigation
                    .commit()
            }
            loginButton.setOnClickListener {
                val email = emailField.text.toString()
                val password = passwordField.text.toString()

                if (email.isNotEmpty() && password.isNotEmpty()) {
                    auth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this, Formular::class.java))
                                finish()
                            } else {
                                Toast.makeText(this, "Login Failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                } else {
                    Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show()
                }
            }



            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        if(auth.currentUser != null){
            menuInflater.inflate(R.menu.main_menu, menu)

        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.formular_profile -> {
                // Handle profile click
                val intent = Intent(this, Formular::class.java)
                startActivity(intent)
                return true
            }
            R.id.register_profile -> {
                // Handle profile click
                val fragment = Register() // or use RegisterFragment.newInstance()
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, fragment) // or .add() to keep old fragment
                    .addToBackStack(null) // optional: adds it to backstack
                    .commit()

                return true
            }
            R.id.login_profile -> {
                // Handle profile click
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                return true
            }
            R.id.menu_logout -> {
                // Handle logout
                FirebaseAuth.getInstance().signOut()
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent) // or go back to login

                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }


}