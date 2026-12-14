package com.example.warmconnet.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningTaskValidationTest {

    @Test
    fun testTaskStepValidation() {
        val step = TaskStep(
            stepId = 1,
            instruction = "請選擇女兒",
            expectedAction = ActionType.SELECT_CONTACT,
            expectedValue = "女兒",
            hintText = "點擊女兒卡片",
            errorFeedback = "請選擇正確的聯絡人女兒",
            voiceGuidance = "請選擇女兒"
        )

        assertEquals(1, step.stepId)
        assertEquals(ActionType.SELECT_CONTACT, step.expectedAction)
        assertEquals("女兒", step.expectedValue)
    }

    @Test
    fun testQuizScenarioDifference() {
        val teachingStep = TaskStep(
            stepId = 1,
            instruction = "請選擇女兒",
            expectedAction = ActionType.SELECT_CONTACT,
            expectedValue = "女兒",
            hintText = "點擊女兒卡片",
            errorFeedback = "請選擇女兒",
            voiceGuidance = "請選擇女兒"
        )

        val quizStep = TaskStep(
            stepId = 1,
            instruction = "請選擇兒子",
            expectedAction = ActionType.SELECT_CONTACT,
            expectedValue = "兒子",
            hintText = "點擊兒子卡片",
            errorFeedback = "請選擇兒子",
            voiceGuidance = "請選擇兒子"
        )

        assertFalse(teachingStep.expectedValue == quizStep.expectedValue)
    }

    @Test
    fun testAllElevenCoursesExistAndValid() {
        val repository = LearningRepository()
        val courses = repository.getInteractiveCourses()

        assertEquals(11, courses.size)

        // Verify each course has id 1..11, title, goal, and non-empty steps
        courses.forEachIndexed { index, course ->
            assertEquals((index + 1).toLong(), course.id)
            assertTrue(course.title.isNotBlank())
            assertTrue(course.goal.isNotBlank())
            assertTrue(course.steps.isNotEmpty())

            course.steps.forEach { step ->
                assertNotNull(step.expectedAction)
                assertTrue(step.voiceGuidance.isNotBlank())
            }
        }
    }
}
