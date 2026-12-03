package com.olive.app.ui.covers.fitness

import android.app.Application
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.olive.app.support.OliveUiTestHost
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "w412dp-h915dp")
class FitnessGoalQuestionnaireUiTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun invalidMeasurementsBlockReviewAndCorrectedGoalsCanBeSavedOrCustomized() {
        val saved = mutableListOf<Pair<FitnessGoalQuestionnaireInput, FitnessProfile>>()
        val customized = mutableListOf<Pair<FitnessGoalQuestionnaireInput, FitnessProfile>>()
        var cancellations = 0
        compose.setContent {
            OliveUiTestHost(privateDesign = false) {
                FitnessGoalQuestionnairePage(
                    initialInput = FitnessGoalQuestionnaireInput(),
                    enabled = true,
                    padding = PaddingValues(),
                    onSaveGoals = { input, profile -> saved.add(input to profile) },
                    onCustomizeGoals = { input, profile -> customized.add(input to profile) },
                    onCancel = { cancellations++ },
                )
            }
        }

        fun click(tag: String) = compose.onNodeWithTag("questionnaire_$tag").performClick()
        fun enter(tag: String, value: String) =
            compose.onNodeWithTag("questionnaire_$tag").performScrollTo().performTextReplacement(value)

        click("back")
        click("goal_BUILD_MUSCLE").assertIsSelected()
        click("next")
        compose.onNodeWithTag("questionnaire_activity_MODERATELY_ACTIVE")
            .performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithTag("questionnaire_nutrition_HIGH_PROTEIN")
            .performScrollTo().performClick().assertIsSelected()
        click("next")

        enter("age", "")
        enter("height", "0")
        enter("weight", "0")
        click("next")
        compose.onNodeWithTag("questionnaire_save_goals").assertDoesNotExist()
        compose.runOnIdle { assertTrue(saved.isEmpty() && customized.isEmpty()) }

        enter("age", "31")
        enter("height", "176")
        enter("weight", "75")
        compose.onNodeWithTag("questionnaire_basis_FEMALE").performScrollTo().performClick().assertIsSelected()
        click("next")
        click("customize_goals")
        click("back")
        enter("weight", "76")
        click("next")
        click("save_goals")
        click("close")

        val customizedInput = FitnessGoalQuestionnaireInput(
            primaryGoal = FitnessPrimaryGoal.BUILD_MUSCLE,
            activityLevel = FitnessActivityLevel.MODERATELY_ACTIVE,
            nutritionStyle = FitnessNutritionStyle.HIGH_PROTEIN,
            ageYears = 31,
            heightCm = 176f,
            weightKg = 75f,
            metabolicBasis = FitnessMetabolicBasis.FEMALE,
        )
        val savedInput = customizedInput.copy(weightKg = 76f)
        compose.runOnIdle {
            assertEquals(listOf(customizedInput to FitnessGoalCalculator.calculate(customizedInput).profile), customized)
            assertEquals(listOf(savedInput to FitnessGoalCalculator.calculate(savedInput).profile), saved)
            assertEquals(2, cancellations)
        }
    }

    @Test
    fun advancingQuestionnaireStepsResetsScrollAndMovesFocusToNextStepHeading() {
        compose.setContent {
            OliveUiTestHost(privateDesign = false) {
                FitnessGoalQuestionnairePage(
                    initialInput = FitnessGoalQuestionnaireInput(),
                    enabled = true,
                    padding = PaddingValues(),
                    onSaveGoals = { _, _ -> },
                    onCustomizeGoals = { _, _ -> },
                    onCancel = {},
                )
            }
        }

        compose.waitForIdle()
        compose.onNodeWithTag("questionnaire_step_title").assertIsDisplayed().assertIsFocused()

        compose.onNodeWithTag("questionnaire_next").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("questionnaire_step_title").assertIsDisplayed().assertIsFocused()

        compose.onNodeWithTag("questionnaire_nutrition_HIGH_PROTEIN").performScrollTo().performClick()
        compose.onNodeWithTag("questionnaire_next").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("questionnaire_step_title").assertIsDisplayed().assertIsFocused()

        compose.onNodeWithTag("questionnaire_next").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("questionnaire_step_title").assertIsDisplayed().assertIsFocused()

        compose.onNodeWithTag("questionnaire_back").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("questionnaire_step_title").assertIsDisplayed().assertIsFocused()
    }
}
