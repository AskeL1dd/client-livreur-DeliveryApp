package com.livreur

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.livreur.domain.model.UserRole
import com.livreur.ui.auth.RoleSelectionScreen
import com.livreur.ui.theme.LivreurTheme

import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LivreurTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RoleSelectionScreen { role ->
                        val intent = when (role) {
                            UserRole.CLIENT -> Intent(this, ClientMainActivity::class.java)
                            UserRole.COURIER -> Intent(this, CourierMainActivity::class.java)
                            else -> null
                        }
                        intent?.let {
                            startActivity(it)
                            finish()
                        }
                    }
                }
            }
        }
    }
}
