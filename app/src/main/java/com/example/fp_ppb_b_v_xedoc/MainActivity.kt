package com.example.fp_ppb_b_v_xedoc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.fp_ppb_b_v_xedoc.data.database.GymDatabase
import com.example.fp_ppb_b_v_xedoc.data.repository.GymRepository
import com.example.fp_ppb_b_v_xedoc.navigation.GymApp
import com.example.fp_ppb_b_v_xedoc.ui.theme.Fp_ppb_b_v_xedocTheme
import com.example.fp_ppb_b_v_xedoc.ui.viewmodel.GymViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val database = GymDatabase.get(applicationContext)
        val repository = GymRepository(applicationContext, database.gymDao())
        val factory = GymViewModelFactory(repository)
        setContent {
            Fp_ppb_b_v_xedocTheme {
                GymApp(factory)
            }
        }
    }
}
