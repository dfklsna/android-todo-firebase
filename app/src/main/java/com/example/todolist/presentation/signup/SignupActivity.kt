package com.example.todolist.presentation.signup

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.todolist.MainActivity
import com.example.todolist.R
import kotlinx.coroutines.launch

class SignupActivity : AppCompatActivity() {
    private val viewModel: SignupViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        val email = findViewById<EditText>(R.id.et_email)
        val password = findViewById<EditText>(R.id.et_password)
        val passwordCheck = findViewById<EditText>(R.id.et_password_check)
        val signupButton = findViewById<Button>(R.id.btJoginNext)
        signupButton.isEnabled = false
        email.doAfterTextChanged { signupButton.isEnabled = false }

        findViewById<Button>(R.id.bt_check_email).setOnClickListener {
            viewModel.checkEmailDuplicate(email.text.toString().trim())
        }
        signupButton.setOnClickListener {
            if (password.text.toString() != passwordCheck.text.toString()) {
                showMessage("비밀번호가 일치하지 않습니다.")
                return@setOnClickListener
            }
            viewModel.signUp(
                email.text.toString().trim(),
                password.text.toString().trim()
            )
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.signupState.collect { state ->
                    when (state) {
                        SignupState.Idle, SignupState.Loading -> Unit
                        SignupState.EmailChecking -> showMessage("이메일 확인 중...")
                        SignupState.EmailAvailable -> {
                            showMessage("사용 가능한 이메일입니다!")
                            signupButton.isEnabled = true
                        }
                        SignupState.EmailDuplicate -> {
                            showMessage("이미 가입된 이메일입니다.")
                            signupButton.isEnabled = false
                        }
                        SignupState.Success -> {
                            showMessage("회원가입 성공!")
                            startActivity(Intent(this@SignupActivity, MainActivity::class.java))
                            finish()
                        }
                        is SignupState.Error -> showMessage(state.message)
                    }
                }
            }
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
