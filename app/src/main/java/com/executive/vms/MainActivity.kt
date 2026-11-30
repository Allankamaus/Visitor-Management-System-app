package com.executive.vms

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.executive.vms.theme.ExecutiveVmsTheme
import com.executive.vms.ui.ExecutiveVmsApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExecutiveVmsTheme {
                ExecutiveVmsApp()
            }
        }
    }
}
