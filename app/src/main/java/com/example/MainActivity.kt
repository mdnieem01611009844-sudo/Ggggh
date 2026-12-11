package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.backup.BackupManager
import com.example.data.db.SmartBusinessDatabase
import com.example.data.repository.BusinessRepository
import com.example.ui.screens.SmartBusinessRootScreen
import com.example.ui.theme.SmartBusinessProTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      SmartBusinessProTheme {
        val context = LocalContext.current
        val db = remember { SmartBusinessDatabase.getInstance(context) }
        val repo = remember { BusinessRepository(db) }
        val backupManager = remember { BackupManager(context, db) }

        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background,
        ) {
          SmartBusinessRootScreen(
            repo = repo,
            backupManager = backupManager,
          )
        }
      }
    }
  }
}
