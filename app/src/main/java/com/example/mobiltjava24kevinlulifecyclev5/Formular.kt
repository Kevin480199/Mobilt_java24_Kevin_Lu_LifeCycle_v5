package com.example.mobiltjava24kevinlulifecyclev5

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.firestore
import java.util.Date

private lateinit var name: EditText
private lateinit var lastName: EditText
private lateinit var driversLicens: CheckBox
private lateinit var paymentMethod: RadioGroup
private lateinit var birthday: EditText
class Formular : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_formular)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
            name = findViewById<EditText>(R.id.editTextName)
            lastName = findViewById<EditText>(R.id.editTextLastname)
            driversLicens = findViewById<CheckBox>(R.id.checkBox)
            paymentMethod = findViewById<RadioGroup>(R.id.radioGroup)
            birthday = findViewById<EditText>(R.id.editTextDate)
        lateinit var auth: FirebaseAuth
        loadFormFromPreferences()
        val submit = findViewById<Button>(R.id.submitButton)


        auth = FirebaseAuth.getInstance()

        if (auth.currentUser == null) {
                // User is not logged in, redirect to login screen or finish
                Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show()
                finish()

            }


            submit.setOnClickListener {
                val db = Firebase.firestore

                val nameText = name.text.toString().trim()
                val lastNameText = lastName.text.toString().trim()
                val birthdayText = birthday.text.toString().trim()

                // Check required fields
                if (nameText.isEmpty()) {
                    name.error = "Name is required"
                    return@setOnClickListener
                }

                if (lastNameText.isEmpty()) {
                    lastName.error = "Last name is required"
                    return@setOnClickListener
                }

                if (birthdayText.isEmpty()) {
                    birthday.error = "Birthday is required"
                    return@setOnClickListener
                }

                if (paymentMethod.checkedRadioButtonId == -1) {
                    Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // Create a new user with a first and last name
                 val user = hashMapOf(
                     "Name" to nameText,
                     "Lastname" to lastNameText,
                     "Drivers licens" to driversLicens.isChecked,
                     "Payment method" to when (paymentMethod.checkedRadioButtonId) {
                         R.id.radioCard -> "Credit Card"
                         R.id.radioPaypal -> "PayPal"
                         R.id.radioSwish -> "Swish"
                         else -> "Unknown"
                     },
                     "Birthday" to birthdayText

                 )
                // Add a new document with a generated ID
                 db.collection("users")
                     .add(user)
                     .addOnSuccessListener { documentReference ->
                         Log.d("Document", "DocumentSnapshot added with ID: ${documentReference.id}")
                         name.setText("")
                         lastName.setText("")
                         driversLicens.isChecked = false
                         paymentMethod.clearCheck()
                         birthday.setText("")
                         Toast.makeText(this, "Submitted", Toast.LENGTH_SHORT).show()
                     }
                     .addOnFailureListener { e ->
                         Log.w("Document", "Error adding document", e)
                     }
            }
    }
    override fun onPause() {
        super.onPause()
        saveFormToPreferences()
        unregisterReceiver(signOutReceiver)
    }

    override fun onDestroy() {
        FirebaseAuth.getInstance().signOut()
        clearFormPreferences()
        super.onDestroy()
    }

    override fun onResume() {
        registerReceiver(signOutReceiver, IntentFilter("com.example.ACTION_SIGN_OUT"), RECEIVER_EXPORTED)
        super.onResume()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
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
                val fragment = Register()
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
                clearFormPreferences()
                loadFormFromPreferences()
                // Handle logout
                FirebaseAuth.getInstance().signOut()
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent) // or go back to login

                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun saveFormToPreferences() {
        val prefs = getSharedPreferences("form_data", MODE_PRIVATE)
        val editor = prefs.edit()
        editor.putString("name", name.text.toString())
        editor.putString("lastName", lastName.text.toString())
        editor.putString("birthday", birthday.text.toString())
        editor.putBoolean("hasLicense", driversLicens.isChecked)
        editor.putInt("paymentMethod", paymentMethod.checkedRadioButtonId)
        editor.apply() // Don’t forget to apply!
    }

    private fun loadFormFromPreferences() {
        val prefs = getSharedPreferences("form_data", MODE_PRIVATE)
        name.setText(prefs.getString("name", ""))
        lastName.setText(prefs.getString("lastName", ""))
        birthday.setText(prefs.getString("birthday", ""))
        driversLicens.isChecked = prefs.getBoolean("hasLicense", false)
        val paymentId = prefs.getInt("paymentMethod", -1)
        if (paymentId != -1) paymentMethod.check(paymentId)
    }

    private fun clearFormPreferences() {
        val prefs = getSharedPreferences("form_data", MODE_PRIVATE)
        prefs.edit().clear().apply()
    }

    private val signOutReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            Log.d("SignoutReceiver", "Braodcast received")
            clearFormPreferences()
            loadFormFromPreferences()
            if (intent?.action == "com.example.ACTION_SIGN_OUT") {
                Toast.makeText(this@Formular, "Signed out automatically", Toast.LENGTH_SHORT).show()
            }
        }
    }

}