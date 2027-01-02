package glass.yasan.toolkit.detekt.rules

import com.intellij.psi.PsiElement
import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import dev.detekt.api.RuleName
import dev.detekt.api.config
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtBlockExpression
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtCatchClause
import org.jetbrains.kotlin.psi.KtExpression
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtNameReferenceExpression
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtQualifiedExpression
import org.jetbrains.kotlin.psi.KtThrowExpression
import org.jetbrains.kotlin.psi.KtTryExpression

/**
 * Requires a broad `catch` in coroutine code to rethrow cancellation first, with `rethrowCancellation()`.
 */
public class RethrowCancellationRequiredRule(
    config: Config,
) : Rule(
    config,
    "Requires broad catches in coroutine code to rethrow cancellation as their first statement.",
) {
    private val broadExceptionNames: List<String> by config(
        listOf("Exception", "Throwable"),
    )
    private val coroutineBuilderNames: List<String> by config(
        listOf(
            "async",
            "coroutineScope",
            "flow",
            "launch",
            "runBlocking",
            "supervisorScope",
            "withContext",
        ),
    )
    private val cancellationExceptionNames: List<String> by config(listOf("CancellationException"))
    private val rethrowFunctionNames: List<String> by config(listOf("rethrowCancellation", "ensureActive"))

    override val ruleName: RuleName = RuleName(RULE_NAME)

    override fun visitCatchSection(catchClause: KtCatchClause) {
        super.visitCatchSection(catchClause)

        if (!catchClause.requiresCancellationRethrow()) return

        report(
            Finding(
                entity = Entity.from(catchClause),
                message = "Call `${rethrowFunctionNames.first()}()` as the first statement of this catch block.",
            ),
        )
    }

    private fun KtCatchClause.requiresCancellationRethrow(): Boolean = catchesBroadly() &&
        isInCoroutineContext() &&
        !isBehindCancellationCatch() &&
        !rethrowsCancellationFirst() &&
        !rethrowsCaughtExceptionLast()

    private fun KtCatchClause.catchesBroadly(): Boolean {
        val typeName = catchParameter?.typeReference?.text?.substringAfterLast('.') ?: return true
        return typeName.removeSuffix("?") in broadExceptionNames
    }

    private fun KtCatchClause.isInCoroutineContext(): Boolean {
        var element: PsiElement? = parent
        while (element != null && element !is KtFile) {
            val isCoroutineScope = when (element) {
                is KtNamedFunction -> element.hasModifier(KtTokens.SUSPEND_KEYWORD)
                is KtCallExpression -> element.calleeExpression?.text in coroutineBuilderNames
                else -> false
            }
            if (isCoroutineScope) return true
            element = element.parent
        }
        return false
    }

    /**
     * Whether an earlier catch of the same `try` takes every cancellation before this one can.
     */
    private fun KtCatchClause.isBehindCancellationCatch(): Boolean {
        val tryExpression = parent as? KtTryExpression ?: return false
        return tryExpression.catchClauses
            .takeWhile { clause -> clause !== this }
            .any { clause -> clause.catchesCancellation() }
    }

    private fun KtCatchClause.catchesCancellation(): Boolean =
        catchParameter?.typeReference?.text?.substringAfterLast('.') in cancellationExceptionNames

    private fun KtCatchClause.rethrowsCancellationFirst(): Boolean {
        val body = catchBody ?: return false
        val firstStatement = (body as? KtBlockExpression)?.statements?.firstOrNull() ?: body
        return firstStatement.isRethrowCall()
    }

    /**
     * Whether the catch ends in an unconditional `throw` of its own parameter, so nothing is swallowed.
     */
    private fun KtCatchClause.rethrowsCaughtExceptionLast(): Boolean {
        val body = catchBody ?: return false
        val lastStatement = (body as? KtBlockExpression)?.statements?.lastOrNull() ?: body
        val thrown = (lastStatement as? KtThrowExpression)?.thrownExpression as? KtNameReferenceExpression
        return thrown != null && thrown.getReferencedName() == catchParameter?.name
    }

    private fun KtExpression.isRethrowCall(): Boolean {
        val call = when (this) {
            is KtQualifiedExpression -> selectorExpression as? KtCallExpression
            is KtCallExpression -> this
            else -> null
        }
        return call?.calleeExpression?.text in rethrowFunctionNames
    }

    public companion object {
        public const val RULE_NAME: String = "RethrowCancellationRequired"
    }
}
