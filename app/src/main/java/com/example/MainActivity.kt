package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.DailyRecordRepository
import com.example.data.SystemDateProvider
import com.example.ui.DailyCareScreen
import com.example.ui.DailyCareViewModel
import com.example.ui.theme.SeniorCareTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = DailyRecordRepository(database.dailyRecordDao())
        val dateProvider = SystemDateProvider()

        setContent {
            SeniorCareTheme {
                val viewModel: DailyCareViewModel = viewModel(
                    factory = DailyCareViewModel.factory(repository, dateProvider),
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                    viewModel.refreshDateIfNeeded()
                }

                DailyCareScreen(
                    uiState = uiState,
                    onToggleMedication = viewModel::onToggleMedication,
                    onAddWaterCup = viewModel::onAddWaterCup,
                    onRemoveWaterCup = viewModel::onRemoveWaterCup,
                )
            }
        }
    }
}
