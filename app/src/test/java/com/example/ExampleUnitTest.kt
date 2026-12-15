package com.example

import com.example.data.local.RegistrationEntity
import com.example.data.local.RosterMember
import com.example.data.local.TournamentEntity
import com.example.data.local.TransactionType
import com.example.data.local.WalletTransactionEntity
import com.example.data.repository.FlcoRepository
import com.example.ui.screens.formatAmount
import com.example.ui.screens.sanitizeDigitsInput
import com.example.ui.screens.sanitizePasswordInput
import com.example.ui.screens.sanitizePhonePaste
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun `sequential user ids format properly from 1 to 1002`() {
        assertEquals("0000000001", FlcoRepository.formatSequentialUserId(1))
        assertEquals("0000000002", FlcoRepository.formatSequentialUserId(2))
        assertEquals("0000000003", FlcoRepository.formatSequentialUserId(3))
        assertEquals("0000000010", FlcoRepository.formatSequentialUserId(10))
        assertEquals("0000000100", FlcoRepository.formatSequentialUserId(100))
        assertEquals("0000001000", FlcoRepository.formatSequentialUserId(1000))
        assertEquals("0000001001", FlcoRepository.formatSequentialUserId(1001))
        assertEquals("0000001002", FlcoRepository.formatSequentialUserId(1002))
    }

    @Test
    fun `parsePaymentSms extracts method amount trxId and sender from bKash Nagad Rocket SMS`() {
        val bkashSms = "You have received Tk 20.00 from 01712345678. Fee Tk 0.00. Balance Tk 1,250.00. TrxID BGH7K9M2P1 at 10/12/2026 14:30"
        val parsedBkash = FlcoRepository.parsePaymentSms(bkashSms, fallbackMethod = "bKash")
        assertEquals("bKash", parsedBkash.method)
        assertEquals("20", parsedBkash.amountText)
        assertEquals("BGH7K9M2P1", parsedBkash.trxId)
        assertEquals("01712345678", parsedBkash.senderHint)

        val nagadSms = "Money Received. Amount: Tk 150.00 Sender: 01898765432 Ref: N/A TxnID: 72K9M4PQ10 Nagad"
        val parsedNagad = FlcoRepository.parsePaymentSms(nagadSms, fallbackMethod = "bKash")
        assertEquals("Nagad", parsedNagad.method)
        assertEquals("150", parsedNagad.amountText)
        assertEquals("72K9M4PQ10", parsedNagad.trxId)
        assertEquals("01898765432", parsedNagad.senderHint)

        val rocketSms = "Rocket Cash In from 01911223344 BDT 50.50 TrxID: RKT8899AA1"
        val parsedRocket = FlcoRepository.parsePaymentSms(rocketSms, fallbackMethod = "bKash")
        assertEquals("Rocket", parsedRocket.method)
        assertEquals("50.50", parsedRocket.amountText)
        assertEquals("RKT8899AA1", parsedRocket.trxId)
        assertEquals("01911223344", parsedRocket.senderHint)

        val suffixSms = "Nagad: Received 500 taka from 01611223344 Ref: Payment TxnID: NGD998877"
        val parsedSuffix = FlcoRepository.parsePaymentSms(suffixSms, fallbackMethod = "bKash")
        assertEquals("Nagad", parsedSuffix.method)
        assertEquals("500", parsedSuffix.amountText)
        assertEquals("NGD998877", parsedSuffix.trxId)
        assertEquals("01611223344", parsedSuffix.senderHint)
    }

    @Test
    fun `paste sanitizers handle trailing spaces newlines and prefixes cleanly`() {
        assertEquals("1122334455", sanitizePasswordInput("", " 1122334455\n"))
        assertEquals("1122334455", sanitizePasswordInput("1122334455", "1122334455X"))
        assertEquals("0000000001", sanitizeDigitsInput("ID: 0000-0000-01 ", 10))
        assertEquals("01712345678", sanitizePhonePaste("+8801712-345 678\n"))
    }

    @Test
    fun `team size defaults and entry fee calculation match solo duo and squad modes`() {
        assertEquals(4, FlcoRepository.requiredTeamSizeForMode("BR Squad"))
        assertEquals(4, FlcoRepository.requiredTeamSizeForMode("Pro League"))
        assertEquals(4, FlcoRepository.requiredTeamSizeForMode("CS 4v4"))
        assertEquals(4, FlcoRepository.requiredTeamSizeForMode("Clash Squad"))
        assertEquals(2, FlcoRepository.requiredTeamSizeForMode("BR Duo"))
        assertEquals(1, FlcoRepository.requiredTeamSizeForMode("BR Solo"))
        assertEquals(1, FlcoRepository.requiredTeamSizeForMode("Survival"))
        assertEquals(1, FlcoRepository.requiredTeamSizeForMode("Lone Wolf"))
        assertEquals(1, FlcoRepository.requiredTeamSizeForMode("One Tap Only"))

        assertEquals(40.0, FlcoRepository.calculateEntryFee("BR Squad", 40.0, 4), 0.001)
        assertEquals(50.0, FlcoRepository.calculateEntryFee("CS 4v4", 50.0, 4), 0.001)
        assertEquals(120.0, FlcoRepository.calculateEntryFee("BR Solo", 30.0, 4), 0.001)
        assertEquals(30.0, FlcoRepository.calculateEntryFee("BR Solo", 30.0, 1), 0.001)
    }

    @Test
    fun `rosterMembers and registrationMatchesQuery resolve solo duo squad names and teammate FF UIDs`() {
        val squadReg = RegistrationEntity(
            id = "tour1_uid1",
            tournamentId = "tour1",
            authUid = "uid1",
            userId = "0000000007",
            inGameName = "fhgd",
            ffUid = "111222333",
            teamSize = 4,
            teammateNames = "ggud, fduuk, ddfuy",
            teammateUids = "444555666, 777888999, 101010101",
            slotNumber = 3
        )

        assertEquals(
            listOf(
                RosterMember(1, "fhgd", "111222333"),
                RosterMember(2, "ggud", "444555666"),
                RosterMember(3, "fduuk", "777888999"),
                RosterMember(4, "ddfuy", "101010101")
            ),
            squadReg.rosterMembers()
        )
        assertTrue(FlcoRepository.registrationMatchesQuery(squadReg, "101010101"))
        assertTrue(FlcoRepository.registrationMatchesQuery(squadReg, "fduuk"))
        assertTrue(FlcoRepository.registrationMatchesQuery(squadReg, "7"))
        assertFalse(FlcoRepository.registrationMatchesQuery(squadReg, "999000111"))
    }

    @Test
    fun `normalizeUserIdInput formats numeric IDs and rejects non-numeric FF UIDs`() {
        assertEquals("0000000001", FlcoRepository.normalizeUserIdInput("1"))
        assertEquals("0000000012", FlcoRepository.normalizeUserIdInput(" 12 "))
        assertEquals("0000000012", FlcoRepository.normalizeUserIdInput("00000-00012"))
        assertEquals("0000001005", FlcoRepository.normalizeUserIdInput("0000001005"))
        assertEquals(null, FlcoRepository.normalizeUserIdInput("FF-000012"))
        assertEquals(null, FlcoRepository.normalizeUserIdInput("   "))
    }

    @Test
    fun `findTournamentByRoomSerial and findEntryTransactionForRegistration trace squad payment source`() {
        val room1 = TournamentEntity(id = "tour_alpha_123456", title = "Match One", roomSerialNumber = 1)
        val room2 = TournamentEntity(id = "tour_beta_654321", title = "Match Two", roomSerialNumber = 2)
        val rooms = listOf(room1, room2)

        assertEquals(room2, FlcoRepository.findTournamentByRoomSerial(rooms, "2"))
        assertEquals(room1, FlcoRepository.findTournamentByRoomSerial(rooms, " #1 "))
        assertNull(FlcoRepository.findTournamentByRoomSerial(rooms, "0"))
        assertNull(FlcoRepository.findTournamentByRoomSerial(rooms, "99"))

        val reg = RegistrationEntity(
            id = "tour_beta_654321_uid7",
            tournamentId = "tour_beta_654321",
            authUid = "uid7",
            userId = "0000000007",
            inGameName = "Leader",
            ffUid = "111222333",
            teamSize = 4,
            teammateNames = "M2, M3, M4",
            teammateUids = "444555666, 777888999, 101010101",
            slotNumber = 4,
            entryFeePaid = 80.0
        )
        val unrelatedTx = WalletTransactionEntity(
            id = "tx1",
            authUid = "uid7",
            userId = "0000000007",
            type = TransactionType.DEPOSIT,
            amount = 200.0,
            method = "bKash",
            referenceCode = "MATCH-${"tour_beta_654321".take(12)}"
        )
        val entryTx = WalletTransactionEntity(
            id = "tx2",
            authUid = "uid7",
            userId = "0000000007",
            type = TransactionType.ENTRY_FEE,
            amount = 80.0,
            method = "Arena Wallet",
            referenceCode = "MATCH-${"tour_beta_654321".take(12)}"
        )
        val found = FlcoRepository.findEntryTransactionForRegistration(reg, listOf(unrelatedTx, entryTx))
        assertEquals("tx2", found?.id)
        assertEquals("0000000007", found?.userId)
        assertEquals(80.0, found?.amount ?: 0.0, 0.001)
    }

    @Test
    fun `referral code generation, 1 percent commission, new match modes, and amount formatting work cleanly`() {
        assertEquals("FLCO000001", FlcoRepository.generateReferralCode(1))
        assertEquals("FLCO000042", FlcoRepository.generateReferralCode(42))
        assertEquals(0.30, FlcoRepository.calculateReferralCommission(30.0), 0.0001)
        assertEquals(0.0, FlcoRepository.calculateReferralCommission(0.0), 0.0001)

        assertEquals(1, FlcoRepository.requiredTeamSizeForMode("CS Headshot"))
        assertEquals(1, FlcoRepository.requiredTeamSizeForMode("Lose 2 Win"))
        assertEquals(1, FlcoRepository.requiredTeamSizeForMode("Free Match"))

        assertEquals("30", formatAmount(30.0))
        assertEquals("0.30", formatAmount(0.30))
        assertEquals("125.50", formatAmount(125.5))
    }

    @Test
    fun `schedule formatting, resolution, and live countdown parts calculate accurately`() {
        val anchorMs = 1_765_600_000_000L
        val formatted = FlcoRepository.formatScheduleText(anchorMs)
        val parsed = FlcoRepository.resolveMatchStartEpochMs(0L, formatted, anchorMs)
        // SimpleDateFormat("dd MMM yyyy, hh:mm a") drops seconds, so parsed matches minute precision
        assertTrue(kotlin.math.abs(parsed - anchorMs) < 60_000L)

        // Direct epochMs takes priority over text
        assertEquals(anchorMs + 900_000L, FlcoRepository.resolveMatchStartEpochMs(anchorMs + 900_000L, "invalid", anchorMs))

        // 12m 14s countdown
        val subHour = FlcoRepository.formatCountdownParts((12L * 60L + 14L) * 1000L)
        assertEquals("0h", subHour.firstValue)
        assertEquals("HRS", subHour.firstUnit)
        assertEquals("12m", subHour.secondValue)
        assertEquals("MIN", subHour.secondUnit)
        assertEquals("14s", subHour.thirdValue)
        assertEquals("SEC", subHour.thirdUnit)

        // Multi-day countdown switches cleanly to DAYS : HRS : MIN
        val multiDay = FlcoRepository.formatCountdownParts((26L * 3600L + 5L * 60L) * 1000L)
        assertEquals("1d", multiDay.firstValue)
        assertEquals("DAYS", multiDay.firstUnit)
        assertEquals("02h", multiDay.secondValue)
        assertEquals("HRS", multiDay.secondUnit)
        assertEquals("05m", multiDay.thirdValue)
        assertEquals("MIN", multiDay.thirdUnit)
    }

    @Test
    fun `room join validators strictly require Free Fire Game ID Name and numeric Free Fire UID`() {
        assertTrue(FlcoRepository.isValidFreeFireName("FLCO_KING"))
        assertTrue(FlcoRepository.isValidFreeFireName("Ab"))
        assertFalse(FlcoRepository.isValidFreeFireName(""))
        assertFalse(FlcoRepository.isValidFreeFireName("A"))
        assertFalse(FlcoRepository.isValidFreeFireName("  ,  "))

        assertTrue(FlcoRepository.isValidFreeFireUid("1234567890"))
        assertTrue(FlcoRepository.isValidFreeFireUid("12345"))
        assertFalse(FlcoRepository.isValidFreeFireUid(""))
        assertFalse(FlcoRepository.isValidFreeFireUid("1234"))
        assertFalse(FlcoRepository.isValidFreeFireUid("FF-000001"))
        assertFalse(FlcoRepository.isValidFreeFireUid("12345abc"))
    }

    @Test
    fun `toBengaliDigits formats team and slot numbers cleanly`() {
        assertEquals("১", FlcoRepository.toBengaliDigits(1))
        assertEquals("২", FlcoRepository.toBengaliDigits(2))
        assertEquals("৩", FlcoRepository.toBengaliDigits(3))
        assertEquals("৪", FlcoRepository.toBengaliDigits(4))
        assertEquals("১২", FlcoRepository.toBengaliDigits(12))
    }

    @Test
    fun `canEditRegistrationRoster allows edits strictly earlier than 10 minutes before match start`() {
        val nowMs = 1_765_600_000_000L
        val elevenMinsLater = TournamentEntity(
            id = "t1",
            status = com.example.data.local.TournamentStatus.UPCOMING,
            matchStartEpochMs = nowMs + 660_000L
        )
        val exactlyTenMinsLater = TournamentEntity(
            id = "t2",
            status = com.example.data.local.TournamentStatus.UPCOMING,
            matchStartEpochMs = nowMs + 600_000L
        )
        val nineMinsLater = TournamentEntity(
            id = "t3",
            status = com.example.data.local.TournamentStatus.UPCOMING,
            matchStartEpochMs = nowMs + 540_000L
        )
        val liveMatch = elevenMinsLater.copy(status = com.example.data.local.TournamentStatus.LIVE)
        val completedMatch = elevenMinsLater.copy(status = com.example.data.local.TournamentStatus.COMPLETED)

        assertTrue(FlcoRepository.canEditRegistrationRoster(elevenMinsLater, nowMs))
        assertFalse(FlcoRepository.canEditRegistrationRoster(exactlyTenMinsLater, nowMs))
        assertFalse(FlcoRepository.canEditRegistrationRoster(nineMinsLater, nowMs))
        assertFalse(FlcoRepository.canEditRegistrationRoster(liveMatch, nowMs))
        assertFalse(FlcoRepository.canEditRegistrationRoster(completedMatch, nowMs))
    }
}

