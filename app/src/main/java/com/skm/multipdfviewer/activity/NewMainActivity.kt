package com.skm.multipdfviewer.activity

import android.os.Bundle
import androidx.navigation.NavController
import androidx.navigation.NavGraph
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.skm.multipdfviewer.R

class NewMainActivity : BaseActivity() {

    var bottomNavigationView: BottomNavigationView? = null
    var navController: NavController? = null

    //https://www.youtube.com/watch?v=hV8d3zfa5V0
    var navHost: NavHostFragment? = null
    var graph: NavGraph? = null

    var fab: FloatingActionButton? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_new_main)

        bottomNavigationView = findViewById(R.id.bottomNavigationView)
        bottomNavigationView!!.inflateMenu(R.menu.multi_pdf_menu)

        navHost = supportFragmentManager.findFragmentById(R.id.navHostFragment) as NavHostFragment?
        navController = navHost!!.navController
        val navInflater = navController!!.navInflater
        graph = navInflater.inflate(R.navigation.nav_graph)
        fab = findViewById(R.id.fab)

        navController!!.graph = graph!!

        NavigationUI.setupWithNavController(bottomNavigationView!!, navController!!)

        fab!!.setOnClickListener {
            //callCustomerCreateIndent()
        }

    }

}