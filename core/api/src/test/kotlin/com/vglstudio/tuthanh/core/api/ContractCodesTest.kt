package com.vglstudio.tuthanh.core.api

import org.junit.Assert.assertEquals
import org.junit.Test

/** Codes the app sends, written out from the contract, section 5. */
class ContractCodesTest {
    @Test
    fun sentCodes_matchContract() {
        val outcomes = mapOf(
            AttemptOutcome.CORRECT to "correct",
            AttemptOutcome.WRONG to "wrong",
            AttemptOutcome.SKIPPED to "skipped",
            AttemptOutcome.SELF_CHECKED to "self_checked",
        )
        assertEquals(outcomes, AttemptOutcome.entries.associateWith { it.code })
        val reasons = mapOf(
            OmitReason.UNSUPPORTED_TYPE to "unsupported_type",
            OmitReason.INVALID_CONTENT to "invalid_content",
            OmitReason.ASSET_UNAVAILABLE to "asset_unavailable",
            OmitReason.SCREEN_READER to "screen_reader",
            OmitReason.REJECTED to "rejected",
        )
        assertEquals(reasons, OmitReason.entries.associateWith { it.code })
    }
}
