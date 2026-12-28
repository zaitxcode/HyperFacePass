package com.zaitxcode.hyperfacepass.judgment

import com.zaitxcode.hyperfacepass.FacePassModule
import com.zaitxcode.hyperfacepass.intervention.Place
import com.zaitxcode.hyperfacepass.organon.Journal
import com.zaitxcode.hyperfacepass.substance.Request
import com.zaitxcode.hyperfacepass.substance.Unlock

class Judgment(private val module: FacePassModule) {

    fun judge(request: Request): Rule {
        val verdict = judgeVerdict(request)
        val asent = when (verdict) {
            Verdict.Face -> Assent.YES
            Verdict.FingerprintOnly -> Assent.NO
            Verdict.Stock -> Assent.MAYBE
        }

        Journal("Judgment", "Request for %s, verdict: %s", request.unlock, verdict)
        return Rule { asent }
    }

    private fun judgeVerdict(request: Request): Verdict {
        val unlock = request.unlock
        val warrant = module.getWarrant()
        val keyTrial = module.getKeyTrial()

        Journal("Judgment", "judgeVerdict: unlock=%s, warrant=%s, keyTrial=%s", unlock, warrant, keyTrial)

        return when (unlock) {
            Unlock.FACE -> {
                when (warrant) {
                    com.zaitxcode.hyperfacepass.substance.Warrant.OFF -> Verdict.Stock
                    else -> Verdict.Face
                }
            }
            Unlock.FINGERPRINT -> {
                when (keyTrial) {
                    com.zaitxcode.hyperfacepass.substance.KeyTrial.OFF -> Verdict.Stock
                    else -> Verdict.FingerprintOnly
                }
            }
            Unlock.CREDENTIAL -> Verdict.Stock
            Unlock.UNREPORTED -> Verdict.Stock
        }
    }
}