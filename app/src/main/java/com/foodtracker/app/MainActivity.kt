package com.foodtracker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.foodtracker.app.data.db.FoodDatabase
import com.foodtracker.app.data.repository.FoodRepository
import com.foodtracker.app.ui.navigation.AppNavigation
import com.foodtracker.app.ui.theme.FoodTrackerTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = FoodDatabase.getInstance(applicationContext)
        val repository = FoodRepository(database.foodItemDao())

        setContent {
            FoodTrackerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(repository = repository)
                }
            }
        }
    }
}
