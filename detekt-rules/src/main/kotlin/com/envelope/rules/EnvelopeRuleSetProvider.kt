package com.envelope.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.RuleSet
import io.gitlab.arturbosch.detekt.api.RuleSetProvider

class EnvelopeRuleSetProvider : RuleSetProvider {
    override val ruleSetId: String = "envelope-rules"

    override fun instance(config: Config): RuleSet {
        return RuleSet(ruleSetId, listOf(ForbiddenSensitiveLogsRule(config)))
    }
}
