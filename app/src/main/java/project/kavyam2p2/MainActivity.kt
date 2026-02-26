package project.kavyam2p2

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.utils.ColorTemplate
import org.json.JSONArray
import java.io.InputStream

class MainActivity : AppCompatActivity() {

    private lateinit var lineChart: LineChart
    private lateinit var barChart: BarChart
    private lateinit var pieChart: PieChart
    private lateinit var chartSpinner: Spinner
    private lateinit var dataSourceSpinner: Spinner
    private lateinit var btnRefresh: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(project.kavyam2p2.layout.activity_main)

        initializeViews()
        setupSpinners()
        setupButtonListeners()

        loadLocalData()
    }

    private fun initializeViews() {
        lineChart = findViewById(project.data.R.id.lineChart)
        barChart = findViewById(project.data.R.id.barChart)
        pieChart = findViewById(project.data.R.id.pieChart)
        chartSpinner = findViewById(project.data.R.id.chartSpinner)
        dataSourceSpinner = findViewById(project.data.R.id.dataSourceSpinner)
        btnRefresh = findViewById(project.data.R.id.btnRefresh)
    }

    private fun setupSpinners() {
        chartSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Line Chart", "Bar Chart", "Pie Chart")
        )

        dataSourceSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Local Data", "Sample API Data")
        )
    }

    private fun setupButtonListeners() {
        btnRefresh.setOnClickListener {
            if (dataSourceSpinner.selectedItem.toString() == "Local Data") {
                loadLocalData()
            } else {
                loadSampleAPIData()
            }
        }
    }

    private fun loadLocalData() {
        val json = loadJSONFromAsset("sales_data.json")
        updateChart(parseJSONData(json))
    }

    private fun loadSampleAPIData() {
        updateChart(
            listOf(
                DataPoint("Jan", 15000f),
                DataPoint("Feb", 22000f),
                DataPoint("Mar", 18000f),
                DataPoint("Apr", 25000f),
                DataPoint("May", 30000f),
                DataPoint("Jun", 28000f)
            )
        )
    }

    private fun updateChart(data: List<DataPoint>) {
        lineChart.visibility = View.GONE
        barChart.visibility = View.GONE
        pieChart.visibility = View.GONE

        when (chartSpinner.selectedItem.toString()) {
            "Line Chart" -> showLineChart(data)
            "Bar Chart" -> showBarChart(data)
            "Pie Chart" -> showPieChart(data)
        }
    }

    private fun showLineChart(data: List<DataPoint>) {
        lineChart.visibility = View.VISIBLE
        lineChart.clear()

        val entries = data.mapIndexed { i, d -> Entry(i.toFloat(), d.value) }
        val set = LineDataSet(entries, "Sales")

        set.color = Color.BLUE
        set.setCircleColor(Color.BLUE)
        set.valueTextSize = 12f
        set.lineWidth = 3f

        lineChart.data = LineData(set)
        configureXAxis(lineChart.xAxis, data)
        lineChart.animateXY(800, 800)
        lineChart.invalidate()
    }

    private fun showBarChart(data: List<DataPoint>) {
        barChart.visibility = View.VISIBLE
        barChart.clear()

        val entries = data.mapIndexed { i, d -> BarEntry(i.toFloat(), d.value) }
        val set = BarDataSet(entries, "Sales")

        set.colors = ColorTemplate.MATERIAL_COLORS.toList()
        set.valueTextSize = 12f

        barChart.data = BarData(set)
        configureXAxis(barChart.xAxis, data)
        barChart.animateY(800)
        barChart.invalidate()
    }

    private fun showPieChart(data: List<DataPoint>) {
        pieChart.visibility = View.VISIBLE
        pieChart.clear()

        val entries = data.map { PieEntry(it.value, it.label) }
        val set = PieDataSet(entries, "Sales")

        set.colors = ColorTemplate.COLORFUL_COLORS.toList()
        set.valueTextSize = 13f

        pieChart.data = PieData(set)
        pieChart.centerText = "Total\n${data.sumOf { it.value.toInt() }}"
        pieChart.setCenterTextSize(18f)
        pieChart.animateY(800)
        pieChart.invalidate()
    }

    private fun configureXAxis(xAxis: XAxis, data: List<DataPoint>) {
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.granularity = 1f
        xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                return data.getOrNull(value.toInt())?.label ?: ""
            }
        }
    }

    private fun loadJSONFromAsset(file: String): String? =
        try {
            assets.open(file).bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            null
        }

    private fun parseJSONData(json: String?): List<DataPoint> {
        if (json == null) return emptyList()

        val list = mutableListOf<DataPoint>()
        val array = JSONArray(json)

        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(DataPoint(obj.getString("month"), obj.getDouble("sales").toFloat()))
        }
        return list
    }
}

data class DataPoint(val label: String, val value: Float)
