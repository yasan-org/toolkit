package glass.yasan.toolkit.detekt.compose

import dev.detekt.api.RuleName
import dev.detekt.api.RuleSet
import dev.detekt.api.RuleSetId
import dev.detekt.api.RuleSetProvider

public class ToolkitComposeRuleSetProvider : RuleSetProvider {

    override val ruleSetId: RuleSetId = RuleSetId(RULE_SET_ID)

    override fun instance(): RuleSet = RuleSet(
        id = ruleSetId,
        rules = mapOf(
            RuleName(ExtendToolkitViewModelRule.RULE_NAME) to ::ExtendToolkitViewModelRule,
        ),
    )

    public companion object {
        public const val RULE_SET_ID: String = "toolkit-compose"
    }
}
