package com.griffith.restock

import android.os.Bundle
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import com.griffith.restock.data.RestockViewModel
import com.griffith.restock.ui.*
import com.griffith.restock.ui.theme.RestockTheme

class MainActivity : ComponentActivity(), SensorEventListener {
    private lateinit var sensors: SensorManager
    private var accelerometer: Sensor? = null
    private var detector = ShakeDetector()
    private var shakeEnabled by mutableStateOf(false)
    private var shakeCount by mutableIntStateOf(0)
    private var resumed = false

    private var reminders by mutableStateOf(false)
    private val askForNotifications = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) applyReminderSetting(true)
        else android.widget.Toast.makeText(this, "Allow notifications in Android settings to receive reminders.", android.widget.Toast.LENGTH_LONG).show()
    }

    private fun applyReminderSetting(enable: Boolean) {
        ExpiryReminders.configure(this, enable)
        reminders = ExpiryReminders.enabled(this) && ExpiryReminders.allowed(this)
    }

    private fun toggleReminders(enable: Boolean) {
        if (enable && android.os.Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            askForNotifications.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        } else if (enable && !ExpiryReminders.allowed(this)) {
            startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.fromParts("package", packageName, null)))
        } else applyReminderSetting(enable)
    }

    override fun onResume() {
        super.onResume()
        reminders = ExpiryReminders.enabled(this) && ExpiryReminders.allowed(this)
        resumed = true
        updateSensor()
    }

    override fun onPause() {
        resumed = false
        sensors.unregisterListener(this)
        super.onPause()
    }

    private fun updateSensor() {
        sensors.unregisterListener(this)
        detector = ShakeDetector()
        if (resumed && shakeEnabled) accelerometer?.let {
            sensors.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (detector.update(event.values[0], event.values[1], event.values[2], event.timestamp / 1_000_000)) shakeCount++
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sensors = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        shakeEnabled = getPreferences(MODE_PRIVATE).getBoolean("shake", false)
        enableEdgeToEdge()
        setContent {
            val model: RestockViewModel = viewModel()
            val products by model.products.collectAsStateWithLifecycle()
            val manualItems by model.shoppingItems.collectAsStateWithLifecycle()
            val busy by model.busy.collectAsStateWithLifecycle()
            val error by model.error.collectAsStateWithLifecycle()
            RestockTheme {
                RestockApp(
                    reminders = reminders, onReminders = ::toggleReminders,
                    shakeCount = shakeCount, shakeEnabled = shakeEnabled,
                    hasAccelerometer = accelerometer != null,
                    onShakeEnabled = {
                        shakeEnabled = it
                        getPreferences(MODE_PRIVATE).edit().putBoolean("shake", it).apply()
                        updateSensor()
                    },
                    onOpenProduct = { id -> startActivity(Intent(this, ProductDetailsActivity::class.java).apply {
                        if (id != null) putExtra("product_id", id)
                    }) },
                    onShare = {
                        val names = products.filter { it.status != "IN_STOCK" }.map { it.name } + manualItems.map { it.name }
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Restock shopping list\n" + names.joinToString("\n") { "- $it" })
                        }
                        startActivity(Intent.createChooser(send, "Share shopping list"))
                    },
                    products = products.map { SampleProduct(it.id, it.name, ProductCategory.valueOf(it.category), StockStatus.valueOf(it.status), it.expiryDate) },
                    manualItems = manualItems,
                    onStatusChange = { id, status -> model.changeStatus(id, status.name) },
                    onRestock = model::restock,
                    onAddItem = model::addShoppingItem,
                    onRemoveItem = model::removeShoppingItem,
                    busy = busy, error = error
                )
            }
        }
    }
}
