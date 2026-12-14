package com.example.warmconnet.data

import java.net.URI
import java.security.MessageDigest
import java.util.regex.Pattern

enum class ScamRiskLevel {
    HIGH_RISK,     // 紅色：高風險
    SUSPICIOUS,    // 黃色：有疑慮
    INDETERMINATE  // 灰色：無法判斷
}

data class ScamAnalysisResult(
    val riskLevel: ScamRiskLevel,
    val reasons: List<String>,
    val detectedUrls: List<String>,
    val domain: String,
    val urlHash: String,
    val recommendations: List<String>,
    val timestamp: Long = System.currentTimeMillis()
)

object ScamAnalyzer {

    private val urlPattern = Pattern.compile(
        "(https?://[\\w\\d:#@%/;$()~_?\\+-=\\.\\&]+)",
        Pattern.CASE_INSENSITIVE
    )

    private val shortUrlDomains = listOf(
        "bit.ly", "tinyurl.com", "reurl.cc", "is.gd", "ppt.cc",
        "rub.tw", "t.co", "cutt.ly", "shorturl.at", "0rz.tw"
    )

    private val suspiciousTlds = listOf(
        ".xyz", ".top", ".vip", ".club", ".work", ".site",
        ".fun", ".tk", ".ml", ".ga", ".cf", ".gq", ".win"
    )

    fun analyze(text: String): ScamAnalysisResult {
        val reasons = mutableListOf<String>()
        val detectedUrls = mutableListOf<String>()
        var primaryDomain = ""
        var score = 0

        val matcher = urlPattern.matcher(text)
        while (matcher.find()) {
            val url = matcher.group()
            detectedUrls.add(url)
        }

        if (detectedUrls.isNotEmpty()) {
            val firstUrl = detectedUrls.first()
            primaryDomain = extractDomain(firstUrl)

            if (shortUrlDomains.any { primaryDomain.lowercase().contains(it) }) {
                score += 35
                reasons.add("偵測到隱密性高的縮短網址 ($primaryDomain)")
            }

            val isIp = primaryDomain.matches(Regex("\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}"))
            val hasSuspiciousTld = suspiciousTlds.any { primaryDomain.lowercase().endsWith(it) }
            if (isIp || hasSuspiciousTld) {
                score += 35
                reasons.add("連結網址為非官方異常網域 ($primaryDomain)")
            } else if (!primaryDomain.contains("gov.tw") && !primaryDomain.contains("example.com")) {
                score += 15
                reasons.add("連結為外部未知網域 ($primaryDomain)")
            }
        }

        if (text.contains("水費") || text.contains("電費") || text.contains("欠費") || text.contains("停水") || text.contains("停電") || text.contains("催繳")) {
            score += 30
            reasons.add("包含水電欠費與停用催繳訊息")
        }

        if (text.contains("包裹") || text.contains("配送失敗") || text.contains("宅配") || text.contains("未簽收") || text.contains("滯留")) {
            score += 25
            reasons.add("包含包裹配送異常與查收通知")
        }

        if (text.contains("銀行") || text.contains("郵局") || text.contains("健保署") || text.contains("國稅局") || text.contains("警政署") || text.contains("自來水") || text.contains("電力公司")) {
            score += 20
            reasons.add("疑似冒用官方機構或銀行名義")
        }

        if (text.contains("立即付款") || text.contains("匯款") || text.contains("補繳") || text.contains("扣款") || text.contains("儘速繳費")) {
            score += 30
            reasons.add("要求立即進行轉帳、付款或補繳")
        }

        if (text.contains("帳號") || text.contains("存摺") || text.contains("提款卡") || text.contains("密碼") || text.contains("驗證碼") || text.contains("OTP")) {
            score += 35
            reasons.add("要求提供銀行帳號、密碼或簡訊驗證碼")
        }

        if (text.contains("中獎") || text.contains("幸運得主") || text.contains("領取獎金") || text.contains("手續費")) {
            score += 30
            reasons.add("告知中獎但要求先繳納手續費或稅金")
        }

        if (text.contains("保證獲利") || text.contains("穩賺不賠") || text.contains("飆股") || text.contains("帶盤") || text.contains("內線")) {
            score += 35
            reasons.add("宣稱高額報酬、穩賺不賠之投資訊息")
        }

        if (text.contains("限時") || text.contains("24小時內") || text.contains("即刻") || text.contains("開罰") || text.contains("法律訴訟") || text.contains("凍結")) {
            score += 25
            reasons.add("含有限時催促或恐嚇凍結之強制文字")
        }

        val riskLevel = when {
            score >= 50 || (detectedUrls.isNotEmpty() && (score >= 35)) -> ScamRiskLevel.HIGH_RISK
            score in 25..49 -> ScamRiskLevel.SUSPICIOUS
            else -> ScamRiskLevel.INDETERMINATE
        }

        val recommendations = when (riskLevel) {
            ScamRiskLevel.HIGH_RISK -> listOf(
                "請先不要點擊簡訊內的任何連結！",
                "切勿提供身分證件、銀行帳號、密碼或簡訊驗證碼。",
                "有疑慮請立即撥打 165 反詐騙專線查證。"
            )
            ScamRiskLevel.SUSPICIOUS -> listOf(
                "請先確認發送者來源是否真實。",
                "勿直接點擊不明連結，建議透由官方 App 或電話詢問。",
                "若收到繳款要求，請查明官方賬單。"
            )
            ScamRiskLevel.INDETERMINATE -> listOf(
                "目前無法確認這則訊息是否安全。",
                "請透過官方管道進一步查證，勿隨意相信非官方訊息。"
            )
        }

        val urlHash = if (detectedUrls.isNotEmpty()) hashSha256(detectedUrls.first()) else hashSha256(text)

        return ScamAnalysisResult(
            riskLevel = riskLevel,
            reasons = if (reasons.isEmpty()) listOf("未符合常見詐騙關鍵特徵") else reasons,
            detectedUrls = detectedUrls,
            domain = primaryDomain,
            urlHash = urlHash,
            recommendations = recommendations
        )
    }

    private fun extractDomain(urlStr: String): String {
        return try {
            val cleanUrl = if (!urlStr.startsWith("http://") && !urlStr.startsWith("https://")) {
                "http://$urlStr"
            } else {
                urlStr
            }
            val uri = URI(cleanUrl)
            uri.host ?: ""
        } catch (_: Exception) {
            ""
        }
    }

    private fun hashSha256(input: String): String {
        return try {
            val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
            bytes.joinToString("") { "%02x".format(it) }
        } catch (_: Exception) {
            ""
        }
    }
}