package com.envelope.rules

import io.gitlab.arturbosch.detekt.api.*
import org.jetbrains.kotlin.psi.KtCallExpression

class ForbiddenSensitiveLogsRule(config: Config) : Rule(config) {
    override val issue = Issue(
        id = "ForbiddenSensitiveLogs",
        severity = Severity.Security,
        description = "Forbid Log.* calls referencing Money, balance, or SMS content.",
        debt = Debt.FIVE_MINS
    )

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        
        var current: org.jetbrains.kotlin.psi.KtExpression = expression
        while (current.parent is org.jetbrains.kotlin.psi.KtDotQualifiedExpression) {
            current = current.parent as org.jetbrains.kotlin.psi.KtDotQualifiedExpression
        }
        
        val text = current.text
        if (isLogCall(text) && containsSensitiveKeywords(text)) {
            report(
                CodeSmell(
                    issue = issue,
                    entity = Entity.from(expression),
                    message = "Log statement '$text' contains sensitive keywords (Money, balance, or SMS content)."
                )
            )
        }
    }

    private fun isLogCall(text: String): Boolean {
        return text.startsWith("Log.") || text.startsWith("android.util.Log.")
    }

    private fun containsSensitiveKeywords(text: String): Boolean {
        val lower = text.lowercase()
        return lower.contains("money") || lower.contains("balance") || lower.contains("sms")
    }
}
