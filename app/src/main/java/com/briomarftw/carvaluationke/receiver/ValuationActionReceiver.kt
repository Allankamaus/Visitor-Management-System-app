package com.briomarftw.carvaluationke.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.briomarftw.carvaluationke.engine.CarValuationEngine

class ValuationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            ACTION_SHARE_TRAJECTORY -> {
                val reportText = intent.getStringExtra(EXTRA_REPORT_TEXT) ?: return
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Kenya Used Car Valuation & 5-Yr Trajectory")
                    putExtra(Intent.EXTRA_TEXT, reportText)
                }
                val chooser = Intent.createChooser(shareIntent, "Share Valuation Report via").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
            }

            ACTION_VALUATION_SAVED -> {
                val modelName = intent.getStringExtra(EXTRA_MODEL_NAME) ?: "Vehicle"
                val synced = intent.getBooleanExtra(EXTRA_IS_SYNCED, false)
                CarValuationEngine.notifyHistoryChanged()
                val statusMsg = if (synced) {
                    "$modelName saved to SQLite & synced to Firebase!"
                } else {
                    "$modelName saved offline to SQLite."
                }
                Toast.makeText(context, statusMsg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        const val ACTION_SHARE_TRAJECTORY = "com.briomarftw.carvaluationke.ACTION_SHARE_TRAJECTORY"
        const val ACTION_VALUATION_SAVED = "com.briomarftw.carvaluationke.ACTION_VALUATION_SAVED"
        private const val EXTRA_REPORT_TEXT = "extra_report_text"
        private const val EXTRA_MODEL_NAME = "extra_model_name"
        private const val EXTRA_IS_SYNCED = "extra_is_synced"

        fun broadcastShareReport(context: Context, reportText: String) {
            val intent = Intent(ACTION_SHARE_TRAJECTORY).apply {
                setPackage(context.packageName)
                putExtra(EXTRA_REPORT_TEXT, reportText)
            }
            context.sendBroadcast(intent)
        }

        fun broadcastValuationSaved(context: Context, modelName: String, syncedToCloud: Boolean) {
            val intent = Intent(ACTION_VALUATION_SAVED).apply {
                setPackage(context.packageName)
                putExtra(EXTRA_MODEL_NAME, modelName)
                putExtra(EXTRA_IS_SYNCED, syncedToCloud)
            }
            context.sendBroadcast(intent)
        }
    }
}