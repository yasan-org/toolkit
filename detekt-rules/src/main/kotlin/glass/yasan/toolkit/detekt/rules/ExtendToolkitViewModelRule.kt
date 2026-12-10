package glass.yasan.toolkit.detekt.rules

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import dev.detekt.api.RuleName
import dev.detekt.api.config
import org.jetbrains.kotlin.psi.KtClass

/**
 * Requires every `*ViewModel` class to extend `ToolkitViewModel`.
 *
 * `ToolkitViewModel<S, E, A>` is the single state, event and action contract for a screen; a hand-rolled
 * ViewModel drifts from it silently. Interfaces, annotations and enums are not checked.
 */
public class ExtendToolkitViewModelRule(
    config: Config,
) : Rule(
    config,
    "Requires ViewModel classes to extend ToolkitViewModel.",
) {
    private val baseClassNames: List<String> by config(listOf("ToolkitViewModel"))
    private val classNameSuffix: String by config("ViewModel")

    override val ruleName: RuleName = RuleName(RULE_NAME)

    override fun visitClass(klass: KtClass) {
        super.visitClass(klass)

        val name = klass.name
        if (name == null || !klass.needsBaseClass(name)) return

        report(
            Finding(
                entity = Entity.from(klass),
                message = "`$name` must extend ${baseClassNames.joinToString(" or ")}.",
            ),
        )
    }

    private fun KtClass.needsBaseClass(name: String): Boolean {
        val isViewModelImplementation = name !in baseClassNames &&
            name.endsWith(classNameSuffix) &&
            !isInterface() && !isAnnotation() && !isEnum()
        val extendsBaseClass = superTypeListEntries.any { entry ->
            entry.typeAsUserType?.referencedName in baseClassNames
        }
        return isViewModelImplementation && !extendsBaseClass
    }

    public companion object {
        public const val RULE_NAME: String = "ExtendToolkitViewModel"
    }
}
