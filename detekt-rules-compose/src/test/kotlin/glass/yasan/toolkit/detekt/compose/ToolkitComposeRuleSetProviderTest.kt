package glass.yasan.toolkit.detekt.compose

import dev.detekt.api.RuleName
import dev.detekt.api.RuleSetProvider
import java.util.ServiceLoader
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ToolkitComposeRuleSetProviderTest {

    @Test
    fun givenTheServiceFile_whenLoadingProviders_thenFindsTheToolkitComposeRuleSet() {
        // when
        val providers = ServiceLoader.load(RuleSetProvider::class.java).toList()

        // then
        assertTrue(providers.any { provider -> provider is ToolkitComposeRuleSetProvider })
    }

    @Test
    fun givenTheProvider_whenCreatingTheRuleSet_thenItHoldsItsRules() {
        // when
        val ruleSet = ToolkitComposeRuleSetProvider().instance()

        // then
        assertEquals(ToolkitComposeRuleSetProvider.RULE_SET_ID, ruleSet.id.value)
        assertEquals(
            setOf(RuleName(ExtendToolkitViewModelRule.RULE_NAME)),
            ruleSet.rules.keys,
        )
    }

    @Test
    fun givenTheBundledConfig_whenReadingIt_thenItSwitchesOnTheRuleByItsIds() {
        // when
        val config = assertNotNull(javaClass.getResource("/config/config.yml")).readText()

        // then
        assertEquals(
            """
            ${ToolkitComposeRuleSetProvider.RULE_SET_ID}:
              ${ExtendToolkitViewModelRule.RULE_NAME}:
                active: true
            """.trimIndent(),
            config.trim(),
        )
    }
}
