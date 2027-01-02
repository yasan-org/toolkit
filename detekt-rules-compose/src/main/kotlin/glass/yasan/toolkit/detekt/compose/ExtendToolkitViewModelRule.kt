package glass.yasan.toolkit.detekt.compose

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import dev.detekt.api.RuleName
import dev.detekt.api.config
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtSuperTypeCallEntry
import org.jetbrains.kotlin.psi.KtSuperTypeListEntry

/**
 * Requires every `*ViewModel` class to extend `ToolkitViewModel`.
 *
 * `ToolkitViewModel<S, E, A>` is the single state, event and action contract for a screen; a hand-rolled
 * ViewModel drifts from it silently. Interfaces, annotations and enums are not checked.
 *
 * Extending another `*ViewModel` class also passes: that class is checked by this rule where it is declared,
 * so a chain through it still has to reach `ToolkitViewModel`. The framework bases in
 * `frameworkBaseClassNames` never reach it and are rejected. Names imported under an alias are compared
 * by their original name.
 */
public class ExtendToolkitViewModelRule(
    config: Config,
) : Rule(
    config,
    "Requires ViewModel classes to extend ToolkitViewModel.",
) {
    private val baseClassNames: List<String> by config(listOf("ToolkitViewModel"))
    private val classNameSuffix: String by config("ViewModel")
    private val frameworkBaseClassNames: List<String> by config(listOf("ViewModel", "AndroidViewModel"))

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
        if (!isViewModelImplementation) return false

        val importAliases = containingKtFile.importDirectives
            .mapNotNull { directive ->
                val alias = directive.aliasName ?: return@mapNotNull null
                val importedName = directive.importedFqName?.shortName()?.asString() ?: return@mapNotNull null
                alias to importedName
            }
            .toMap()
        return superTypeListEntries.none { entry -> entry.isAcceptedSuperType(importAliases) }
    }

    private fun KtSuperTypeListEntry.isAcceptedSuperType(importAliases: Map<String, String>): Boolean {
        val referencedName = typeAsUserType?.referencedName ?: return false
        val name = importAliases[referencedName] ?: referencedName
        val extendsIntermediateViewModel = this is KtSuperTypeCallEntry &&
            name.endsWith(classNameSuffix) &&
            name !in frameworkBaseClassNames
        return name in baseClassNames || extendsIntermediateViewModel
    }

    public companion object {
        public const val RULE_NAME: String = "ExtendToolkitViewModel"
    }
}
