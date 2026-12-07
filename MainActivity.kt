package com.healthtrack.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var db: Db
    private lateinit var recordAdapter: RecordAdapter

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        db = Db(this)

        findViewById<TextView>(R.id.dateText).text =
            SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault()).format(Date())

        recordAdapter = RecordAdapter(
            onToggle = { r ->
                db.update(r.copy(done = !r.done))
                refresh()
            },
            onEdit = { r -> showRecordDialog(r) },
            onDelete = { r -> confirmDelete(r) }
        )
        val list = findViewById<RecyclerView>(R.id.recordList)
        list.layoutManager = LinearLayoutManager(this)
        list.adapter = recordAdapter

        findViewById<View>(R.id.addButton).setOnClickListener { showRecordDialog(null) }
        findViewById<View>(R.id.remindersButton).setOnClickListener {
            startActivity(Intent(this, RemindersActivity::class.java))
        }

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        Reminders.scheduleAll(this)
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val records = db.forDate(today())
        recordAdapter.submit(records)
        findViewById<View>(R.id.emptyText).visibility =
            if (records.isEmpty()) View.VISIBLE else View.GONE

        bindProgress(records, Type.WATER, R.id.waterText, R.id.waterBar)
        bindProgress(records, Type.EXERCISE, R.id.exerciseText, R.id.exerciseBar)
        bindProgress(records, Type.SLEEP, R.id.sleepText, R.id.sleepBar)

        val done = records.count { it.done }
        findViewById<TextView>(R.id.completedText).text =
            "Completed: $done of ${records.size} activities"
    }

    private fun bindProgress(records: List<Record>, type: String, textId: Int, barId: Int) {
        val total = records.filter { it.type == type }.sumOf { it.value }
        val goal = Type.goal(type)
        findViewById<TextView>(textId).text =
            "${Type.label(type)}: ${Type.fmt(total)} / ${Type.fmt(goal)} ${Type.unit(type)}"
        findViewById<ProgressBar>(barId).progress =
            ((total / goal) * 100).toInt().coerceIn(0, 100)
    }

    private fun confirmDelete(r: Record) {
        AlertDialog.Builder(this)
            .setTitle("Delete activity?")
            .setMessage("${Type.label(r.type)}: ${Type.fmt(r.value)} ${Type.unit(r.type)}")
            .setPositiveButton("Delete") { _, _ ->
                db.delete(r.id)
                refresh()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showRecordDialog(existing: Record?) {
        val view = layoutInflater.inflate(R.layout.dialog_record, null)
        val spinner = view.findViewById<Spinner>(R.id.typeSpinner)
        val valueInput = view.findViewById<EditText>(R.id.valueInput)
        val noteInput = view.findViewById<EditText>(R.id.noteInput)

        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            Type.all.map { Type.label(it) }
        )
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                valueInput.hint = Type.hint(Type.all[pos])
            }

            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
        valueInput.hint = Type.hint(Type.all[0])

        if (existing != null) {
            spinner.setSelection(Type.all.indexOf(existing.type))
            spinner.isEnabled = false
            valueInput.setText(Type.fmt(existing.value))
            noteInput.setText(existing.note)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(if (existing == null) "Add Activity" else "Edit Activity")
            .setView(view)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val value = valueInput.text.toString().toDoubleOrNull()
                if (value == null || value <= 0.0) {
                    Toast.makeText(this, "Please enter a number greater than 0", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val type = Type.all[spinner.selectedItemPosition]
                val note = noteInput.text.toString().trim()
                if (existing == null) {
                    db.insert(Record(0, type, value, note, today(), false))
                } else {
                    db.update(existing.copy(value = value, note = note))
                }
                dialog.dismiss()
                refresh()
            }
        }
        dialog.show()
    }
}
