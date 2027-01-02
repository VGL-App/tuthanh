package com.vglstudio.tuthanh.core.exercise.question

import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.exercise.run.card
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test

class ExerciseTypeRegistryTest {
    @Test
    fun supportedTypes_areTheRegisteredOnes() {
        assertEquals(setOf(ExerciseTypes.CHOOSE_MEANING, ExerciseTypes.INTRO), fakeTypes.supportedTypes)
        assertEquals(setOf(ExerciseTypes.INTRO), ExerciseTypeRegistry(setOf(FakeCard())).supportedTypes)
        assertEquals(emptySet<String>(), ExerciseTypeRegistry(emptySet()).supportedTypes)
    }

    @Test
    fun question_isDrawnByItsType() {
        val cards = FakeCard()
        val choices = FakeChoice()
        val registry = ExerciseTypeRegistry(setOf(choices, cards))

        assertSame(cards, registry.of(card("c1")))
        assertSame(choices, registry.of(meaningOfThing()))
    }

    @Test
    fun twoLooksForOneType_stopTheApp() {
        assertThrows(IllegalArgumentException::class.java) { ExerciseTypeRegistry(setOf(FakeCard(), FakeCard())) }
    }
}
