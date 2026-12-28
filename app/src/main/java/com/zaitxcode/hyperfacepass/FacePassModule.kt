package com.zaitxcode.hyperfacepass

import android.content.Context
import android.content.SharedPreferences
import androidx.preference.PreferenceManager
import com.zaitxcode.hyperfacepass.intervention.Intervention
import com.zaitxcode.hyperfacepass.intervention.act.*
import com.zaitxcode.hyperfacepass.intervention.witness.*
import com.zaitxcode.hyperfacepass.judgment.Assent
import com.zaitxcode.hyperfacepass.judgment.CredentialBouncer
import com.zaitxcode.hyperfacepass.judgment.Judgment
import com.zaitxcode.hyperfacepass.judgment.Rule
import com.zaitxcode.hyperfacepass.organon.Journal
import com.zaitxcode.hyperfacepass.substance.FluidSpan
import com.zaitxcode.hyperfacepass.substance.KeyTrial
import com.zaitxcode.hyperfacepass.substance.Request
import com.zaitxcode.hyperfacepass.substance.Unlock
import com.zaitxcode.hyperfacepass.substance.Warrant
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedModule
import de.robv.android.xposed.callbacks.XC_LoadPackage
import org.lsposed.xposed.api.XposedAPI
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class FacePassModule : XposedModule() {
    companion object {
        const val PREF_KEY_UNLOCK_METHOD = "pref_key_unlock_method"
        const val PREF_KEY_FLUENT_SPAN = "pref_key_fluent_span"
        const val PREF_KEY_KEY_TRIAL = "pref_key_key_trial"
        const val PREF_KEY_WARRANT = "pref_key_warrant"

        private var instance: FacePassModule? = null
        fun get(): FacePassModule = instance!!
    }

    lateinit var pref: SharedPreferences
    lateinit var judgment: Judgment

    private val interventions = ConcurrentHashMap<String, Intervention>()

    override fun initZygote(startupParam: XC_LoadPackage.LoadCaseParam?) {
        instance = this
        XposedAPI.init(this)

        pref = PreferenceManager.getDefaultSharedPreferences(this)
        judgment = Judgment(this)

        Journal("FacePassModule initialized")

        registerInterventions()
    }

    private fun registerInterventions() {
        addInterventions(
            RequestIntake(this),
            OutcomeWitness(this),
            PowerKeyWitness(this),
            QueryWitness(this),
            UnlockWitness(this),
            ForegroundRecognition(this),
            FaceGate(this),
            CameraTakeover(this),
            FaceHint(this),
            EarlySuccess(this),
            LegacyBridge(this),
            FingerprintFallback(this),
            KeyedFace(this),
            BoundFace(this),
            ContinueStep(this),
            PromptPanel(this),
            BareIcon(this),
            SensorMark(this),
            QuietHint(this),
            UnlistedHint(this),
            StillCloud(this),
            AppAside(this)
        )
    }

    fun addInterventions(vararg interventions: Intervention) {
        interventions.forEach { intervention ->
            val key = "${intervention.javaClass.simpleName}-${System.currentTimeMillis()}"
            interventions[key] = intervention
            intervention.inject(this)
        }
    }

    fun handleRequest(): Rule {
        val request = Request(
            place = com.zaitxcode.hyperfacepass.intervention.Place.SYSTEM_SERVER,
            unlock = Unlock.FACE
        )
        return judgment.judge(request)
    }

    fun getUnlockMethod(): CredentialBouncer {
        val unlockName = pref.getString(PREF_KEY_UNLOCK_METHOD, "face") ?: "face"
        return when (unlockName) {
            "face" -> CredentialBouncer.FACE
            "fingerprint" -> CredentialBouncer.FINGERPRINT
            "stock" -> CredentialBouncer.STOCK
            else -> CredentialBouncer.STOCK
        }
    }

    fun getFluidSpan(): FluidSpan {
        val span = pref.getString(PREF_KEY_FLUENT_SPAN, "3") ?: "3"
        return when (span) {
            "1" -> FluidSpan.SHORT
            "2" -> FluidSpan.MEDIUM
            "3" -> FluidSpan.LONG
            else -> FluidSpan.LONG
        }
    }

    fun getKeyTrial(): KeyTrial {
        val trial = pref.getString(PREF_KEY_KEY_TRIAL, "off") ?: "off"
        return when (trial) {
            "off" -> KeyTrial.OFF
            "loose" -> KeyTrial.LOOSE
            "strict" -> KeyTrial.STRICT
            else -> KeyTrial.OFF
        }
    }

    fun getWarrant(): Warrant {
        val warrant = pref.getString(PREF_KEY_WARRANT, "loose") ?: "loose"
        return when (warrant) {
            "off" -> Warrant.OFF
            "loose" -> Warrant.LOOSE
            "strict" -> Warrant.STRICT
            else -> Warrant.LOOSE
        }
    }

    fun log(tag: String, message: String) {
        Journal(tag, message)
    }
}