package com.example.arplacementappforandroid

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var spinnerDrills:Spinner
    private lateinit var startArButton : Button


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets

        }


        spinnerDrills = findViewById(R.id.drill_spinner)
        startArButton = findViewById(R.id.start_button_ar)

        val drills = listOf("Drill 1 ", "Drill 2" , "Drill 3")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, drills)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerDrills.adapter = adapter


        startArButton.setOnClickListener{

            val selectedDrill = spinnerDrills.selectedItem.toString()
            val intent = Intent(this,ARActivity::class.java)
            intent.putExtra("Drill Name ",selectedDrill)
            startActivity(intent)
        }


    }
}