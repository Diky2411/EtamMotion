package com.etamotion

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.etamotion.databinding.ActivityMainBinding
import com.etamotion.ui.HomeFragment
import com.etamotion.ui.LatihanFragment
import com.etamotion.ui.LokasiFragment
import com.etamotion.ui.MakananFragment
import com.etamotion.ui.TrackingFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.nav_home     -> HomeFragment()
                R.id.nav_tracking -> TrackingFragment()
                R.id.nav_lokasi   -> LokasiFragment()
                R.id.nav_makanan  -> MakananFragment()
                R.id.nav_latihan  -> LatihanFragment()
                else              -> HomeFragment()
            }
            loadFragment(fragment)
            true
        }
    }

    fun navigateTo(itemId: Int) {
        binding.bottomNav.selectedItemId = itemId
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(R.anim.fade_in, R.anim.fade_in)
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}
