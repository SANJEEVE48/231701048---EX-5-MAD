package com.example.datavisualization

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.utils.ColorTemplate

class MainActivity : AppCompatActivity() {

    private lateinit var barChart: BarChart
    private lateinit var spinner: Spinner
    private lateinit var editTextAmount: EditText
    private lateinit var btnAddExpense: Button

    private val days = arrayOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    private val expenses = mutableMapOf<String, Float>().apply {
        days.forEach { put(it, 0f) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        barChart = findViewById(R.id.barChart)
        spinner = findViewById(R.id.spinner)
        editTextAmount = findViewById(R.id.editTextAmount)
        btnAddExpense = findViewById(R.id.btnAddExpense)

        setupSpinner()
        setupChart()
        updateChartData()

        btnAddExpense.setOnClickListener {
            val selectedDay = spinner.selectedItem.toString()
            val amountStr = editTextAmount.text.toString()
            
            if (amountStr.isNotEmpty()) {
                val amount = amountStr.toFloat()
                expenses[selectedDay] = (expenses[selectedDay] ?: 0f) + amount
                updateChartData()
                editTextAmount.text.clear()
            }
        }
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, days)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }

    private fun setupChart() {
        barChart.description.isEnabled = false
        barChart.setDrawGridBackground(false)
        barChart.setDrawBarShadow(false)
        
        val xAxis = barChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.granularity = 1f
        xAxis.valueFormatter = IndexAxisValueFormatter(days)

        barChart.axisLeft.setDrawGridLines(false)
        barChart.axisRight.isEnabled = false
        barChart.animateY(1000)
    }

    private fun updateChartData() {
        val entries = mutableListOf<BarEntry>()
        days.forEachIndexed { index, day ->
            entries.add(BarEntry(index.toFloat(), expenses[day] ?: 0f))
        }

        val dataSet = BarDataSet(entries, "Weekly Expenses")
        dataSet.colors = ColorTemplate.MATERIAL_COLORS.toList()
        dataSet.valueTextSize = 12f

        val barData = BarData(dataSet)
        barData.barWidth = 0.9f

        barChart.data = barData
        barChart.invalidate()
    }
}
