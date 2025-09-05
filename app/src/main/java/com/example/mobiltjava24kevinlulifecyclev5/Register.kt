package com.example.mobiltjava24kevinlulifecyclev5

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth

// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"
private lateinit var auth: FirebaseAuth

/**
 * A simple [Fragment] subclass.
 * Use the [Register.newInstance] factory method to
 * create an instance of this fragment.
 */
class Register : Fragment() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {

        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_register, container, false)
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment Register.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            Register().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
    /*
    class RegisterFragment : Fragment() {
        override fun onCreateView(
            inflater: LayoutInflater, container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View? {
            return inflater.inflate(R.layout.fragment_register, container, false)
        }
    }

     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ✅ Put your logic here (after the view is created)
        val registerButton = view.findViewById<Button>(R.id.registerButton) // example
        val emailEditText = view.findViewById<EditText>(R.id.editTextText)
        val passwordEditText = view.findViewById<EditText>(R.id.editTextTextPassword)
        registerButton.setOnClickListener {
            val auth = FirebaseAuth.getInstance()
            val email = emailEditText.text.toString()
            val password = passwordEditText.text.toString()
            // Regex
            val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\$")

            if (email.isNotEmpty() && emailRegex.matches(email) && password.length >= 6) {
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Toast.makeText(context, "User registered!", Toast.LENGTH_SHORT).show()
                            val user = auth.currentUser
                            parentFragmentManager.popBackStack()
                            // Navigate or update UI
                        } else {
                            Toast.makeText(context, "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                        }
                    }
            } else {
                Toast.makeText(context, "Enter valid email and password (6+ chars)", Toast.LENGTH_SHORT).show()
            }

            // You can also navigate, validate input, etc.
        }

        val backButton = view.findViewById<Button>(R.id.backButton) // example
        backButton.setOnClickListener {
            // Example logic
            Toast.makeText(requireContext(), "back clicked", Toast.LENGTH_SHORT).show()
            // Safely access Activity's views
            val activity = activity ?: return@setOnClickListener // Prevent crash if null
            val loginButton = activity.findViewById<Button>(R.id.button)
            loginButton?.visibility = View.VISIBLE
            parentFragmentManager.popBackStack()
        }
    }
}