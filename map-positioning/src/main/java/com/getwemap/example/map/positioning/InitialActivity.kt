package com.getwemap.example.map.positioning

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import com.getwemap.example.common.map.SessionViewModel
import com.getwemap.example.map.positioning.databinding.ActivityInitialBinding

class InitialActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityInitialBinding

    private val sessionViewModel: SessionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // An activity the system destroyed comes back without its session and starts over: the screens in its
        // saved state need one. A rotation keeps the state, on the first screen too, which has no session yet.
        super.onCreate(
            savedInstanceState.takeIf { sessionViewModel.session != null || lastNonConfigurationInstance != null }
        )

        binding = ActivityInitialBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        val navController = findNavController(R.id.nav_host_fragment_content_initial)
        appBarConfiguration = AppBarConfiguration(navController.graph)
        setupActionBarWithNavController(navController, appBarConfiguration)
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_initial)
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }
}