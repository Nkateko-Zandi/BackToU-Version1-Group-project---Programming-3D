package com.emerispretoria.backtou.ui.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.emerispretoria.backtou.databinding.ActivityMainBinding
import com.emerispretoria.backtou.util.AppLogger

/**
 * Post-login shell: hosts the bottom-navigation graph
 * Class adopted from Android Developers (s.a.)
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        AppLogger.i(TAG, "MainActivity onCreate")

        val navHostFragment =
            supportFragmentManager.findFragmentById(binding.navHostFragment.id) as NavHostFragment
        val navController = navHostFragment.navController
        binding.bottomNavigation.setupWithNavController(navController)
    }

    override fun onResume() {
        super.onResume()
        AppLogger.d(TAG, "MainActivity onResume")
    }

    companion object {
        private const val TAG = "MainActivity"
    }
}
/**
 * Android Developers (s.a.) Navigate between destinations. Available at: https://developer.android.com/guide/navigation/navigate (Accessed: 19 September 2026). Android Developers (n.d.) Bottom navigation. Available at: https://developer.android.com/develop/ui/views/components/bottom-navigation-view (Accessed: 22 September 2026).
 */