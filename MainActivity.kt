package com.example.strategicanalyst

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.strategicanalyst.data.*
import com.example.strategicanalyst.databinding.ActivityMainBinding
import com.example.strategicanalyst.databinding.DialogDayBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStreamReader

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var db: AppDatabase
    private lateinit var adapter: DayAdapter
    private var allDays: List<DayEntity> = emptyList()

    private val stageLocations = arrayOf(
        LatLng(24.7136, 46.6753), LatLng(24.7236, 46.6853), LatLng(24.7336, 46.6953),
        LatLng(24.7436, 46.7053), LatLng(24.7536, 46.7153), LatLng(24.7636, 46.7253),
        LatLng(24.7736, 46.7353), LatLng(24.7836, 46.7453), LatLng(24.7936, 46.7553),
        LatLng(24.8036, 46.7653), LatLng(24.8136, 46.7753), LatLng(24.8236, 46.7853)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        db = AppDatabase.getInstance(this)
        adapter = DayAdapter { showDay(it) }
        binding.rvDays.layoutManager = LinearLayoutManager(this)
        binding.rvDays.adapter = adapter

        db.curriculumDao().getAllDays().observe(this) { days ->
            allDays = days
            adapter.submit(days)
            val completed = days.count { it.isCompleted }
            binding.overallProgressBar.progress = completed
            binding.tvProgress.text = "$completed / 400 يوم مكتمل"
        }

        lifecycleScope.launch { seedDatabaseIfNeeded() }
        setupMap()
        binding.etSearch.setOnEditorActionListener { _, _, _ -> filterDays(); true }
        binding.btnSearch.setOnClickListener { filterDays() }
        binding.btnAll.setOnClickListener { adapter.submit(allDays) }
        binding.btnReviews.setOnClickListener {
            db.curriculumDao().getDueReviews(System.currentTimeMillis()).observe(this) { adapter.submit(it) }
        }
    }

    private fun filterDays() {
        val q = binding.etSearch.text.toString().trim()
        adapter.submit(if (q.isEmpty()) allDays else allDays.filter { "${it.dayNumber} ${it.dayTitle} ${it.stageTitle}".contains(q, true) })
    }

    private suspend fun seedDatabaseIfNeeded() = withContext(Dispatchers.IO) {
        if (db.curriculumDao().count() > 0) return@withContext
        resources.openRawResource(R.raw.curriculum_400_days).use { stream ->
            val array = JsonParser.parseReader(InputStreamReader(stream, Charsets.UTF_8)).asJsonArray
            val days = array.map { element ->
                val o = element.asJsonObject
                val stage = o["stage"].asString
                val stageId = Regex("المرحلة\\s*(\\d+)").find(stage)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 1
                DayEntity(o["day"].asInt, stageId, stage, o["title"].asString, o["lesson"].asString, "[]",
                    o["goal"].asString, o["example"].asString, o["exercise"].asString, o["review"].asString)
            }
            db.curriculumDao().insertAll(days)
        }
    }

    private fun setupMap() {
        val fragment = supportFragmentManager.findFragmentById(R.id.map) as? SupportMapFragment ?: return
        fragment.getMapAsync { googleMap ->
            stageLocations.forEachIndexed { i, pos ->
                googleMap.addMarker(MarkerOptions().position(pos).title("المرحلة ${i + 1}").snippet("اضغط لعرض أيام المرحلة"))
            }
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(stageLocations[0], 5.5f))
            googleMap.setOnMarkerClickListener { marker ->
                val stageId = Regex("(\\d+)").find(marker.title ?: "")?.groupValues?.get(1)?.toIntOrNull() ?: 1
                adapter.submit(allDays.filter { it.stageId == stageId })
                Toast.makeText(this, "تم اختيار ${marker.title}", Toast.LENGTH_SHORT).show()
                true
            }
        }
    }

    private fun showDay(day: DayEntity) {
        val b = DialogDayBinding.inflate(layoutInflater)
        b.tvDialogDay.text = "اليوم ${day.dayNumber} — ${day.dayTitle}"
        b.tvDialogStage.text = day.stageTitle
        b.tvGoal.text = day.goal
        b.tvLesson.text = day.content
        b.tvExample.text = day.example
        b.tvExercise.text = day.exercise
        b.tvReview.text = day.review
        b.etNotes.setText(day.notes)
        b.tvSrs.text = "التكرار: ${day.repetitionCount} | الفاصل: ${day.intervalDays} يوم | EF: ${"%.2f".format(day.easeFactor)}"
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this).setView(b.root).create()
        b.btnSave.setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {
                db.curriculumDao().updateDay(day.copy(notes = b.etNotes.text.toString()))
                withContext(Dispatchers.Main) { dialog.dismiss(); Toast.makeText(this@MainActivity, "تم حفظ التحليل", Toast.LENGTH_SHORT).show() }
            }
        }
        listOf(b.btnQ0,b.btnQ1,b.btnQ2,b.btnQ3,b.btnQ4,b.btnQ5).forEachIndexed { index, button ->
            button.setOnClickListener {
                lifecycleScope.launch(Dispatchers.IO) {
                    val updated = SpacedRepetitionCalculator.calculateNextReview(day.copy(notes = b.etNotes.text.toString()), index)
                    db.curriculumDao().updateDay(updated)
                    withContext(Dispatchers.Main) { dialog.dismiss(); Toast.makeText(this@MainActivity, "تم التقييم: $index/5 — المراجعة القادمة بعد ${updated.intervalDays} يوم", Toast.LENGTH_LONG).show() }
                }
            }
        }
        dialog.show()
    }
}
