package glass.yasan.toolkit.detekt.rules

import dev.detekt.api.RuleName
import dev.detekt.api.RuleSet
import dev.detekt.api.RuleSetId
import dev.detekt.api.RuleSetProvider

public class ToolkitRuleSetProvider : RuleSetProvider {

    override val ruleSetId: RuleSetId = RuleSetId(RULE_SET_ID)

    override fun instance(): RuleSet = RuleSet(
        id = ruleSetId,
        rules = mapOf(
            RuleName(ExtendToolkitViewModelRule.RULE_NAME) to ::ExtendToolkitViewModelRule,
            RuleName(RethrowCancellationRequiredRule.RULE_NAME) to ::RethrowCancellationRequiredRule,
        ),
    )

    public companion object {
        public const val RULE_SET_ID: String = "toolkit"
    }
}
