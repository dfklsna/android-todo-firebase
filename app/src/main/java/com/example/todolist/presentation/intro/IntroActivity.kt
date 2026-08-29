package com.example.todolist.presentation.intro

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.todolist.R
import com.example.todolist.presentation.login.LoginActivity
import com.example.todolist.presentation.signup.SignupActivity

class IntroActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_intro)

        findViewById<Button>(R.id.btn_login).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
        findViewById<Button>(R.id.btn_join).setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }
    }
}
