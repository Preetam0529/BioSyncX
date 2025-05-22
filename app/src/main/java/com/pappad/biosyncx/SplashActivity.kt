package com.pappad.biosyncx

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.pappad.biosyncx.ui.prescriptions.PrescriptionsFragment
import com.pappad.biosyncx.ui.user_info.AgeSelectActivity
import com.pappad.biosyncx.ui.user_info.BloodPressureActivity
import com.pappad.biosyncx.ui.user_info.BloodSugarActivity
import com.pappad.biosyncx.ui.user_info.BmiActivity
import com.pappad.biosyncx.ui.user_info.BodyTempActivity
import com.pappad.biosyncx.ui.user_info.CholesterolActivity
import com.pappad.biosyncx.ui.user_info.DietTypeActivity
import com.pappad.biosyncx.ui.user_info.FamilyHistoryActivity
import com.pappad.biosyncx.ui.user_info.FatigueActivity
import com.pappad.biosyncx.ui.user_info.HeartRateActivity
import com.pappad.biosyncx.ui.user_info.NameActivity
import com.pappad.biosyncx.ui.user_info.OxygenSaturationActivity
import com.pappad.biosyncx.ui.user_info.PhysicalActivityActivity
import com.pappad.biosyncx.ui.user_info.PreexistingConditionsActivity
import com.pappad.biosyncx.ui.user_info.RecentIllnessActivity
import com.pappad.biosyncx.ui.user_info.RespiratoryIssuesActivity
import com.pappad.biosyncx.ui.user_info.SleepHoursActivity
import com.pappad.biosyncx.ui.user_info.SmokeDrinkActivity
import com.pappad.biosyncx.ui.user_info.StressLevelActivity
import java.util.jar.Attributes

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        supportActionBar?.hide()
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 2000)
    }
}