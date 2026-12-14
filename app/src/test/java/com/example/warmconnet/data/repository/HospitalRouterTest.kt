package com.example.warmconnet.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HospitalRouterTest {

    @Test
    fun testEntranceToRegistration() {
        val path = DijkstraRouter.computeShortestPath("醫院大門", "掛號櫃檯")
        assertTrue(path.isNotEmpty())
        assertEquals("醫院大門", path.first().name)
        assertEquals("掛號櫃檯", path.last().name)
    }

    @Test
    fun testEntranceToRestroom() {
        val path = DijkstraRouter.computeShortestPath("醫院大門", "洗手間")
        assertTrue(path.isNotEmpty())
        assertEquals("醫院大門", path.first().name)
        assertEquals("洗手間", path.last().name)
    }

    @Test
    fun testElevatorToWaitingArea() {
        val path = DijkstraRouter.computeShortestPath("電梯", "候診區")
        assertTrue(path.isNotEmpty())
        assertEquals("電梯", path.first().name)
        assertEquals("候診區", path.last().name)
    }

    @Test
    fun testConsultationToPharmacy() {
        val path = DijkstraRouter.computeShortestPath("第一診間", "領藥處")
        assertTrue(path.isNotEmpty())
        assertEquals("第一診間", path.first().name)
        assertEquals("領藥處", path.last().name)
    }

    @Test
    fun testRegistrationToPayment() {
        val path = DijkstraRouter.computeShortestPath("掛號櫃檯", "繳費處")
        assertTrue(path.isNotEmpty())
        assertEquals("掛號櫃檯", path.first().name)
        assertEquals("繳費處", path.last().name)
    }

    @Test
    fun testPharmacyToExit() {
        val path = DijkstraRouter.computeShortestPath("領藥處", "醫院大門")
        assertTrue(path.isNotEmpty())
        assertEquals("領藥處", path.first().name)
        assertEquals("醫院大門", path.last().name)
    }

    @Test
    fun testSameStartAndDestination() {
        val path = DijkstraRouter.computeShortestPath("掛號櫃檯", "掛號櫃檯")
        assertEquals(1, path.size)
        assertEquals("掛號櫃檯", path.first().name)
    }

    @Test
    fun testInvalidLocation() {
        val path = DijkstraRouter.computeShortestPath("不存在的位置", "掛號櫃檯")
        assertTrue(path.isEmpty())
    }
}