package com.cafarovceyxun.anamuslim.compose.screens.hajj

import com.cafarovceyxun.anamuslim.viewModels.HomeGuideScreen
import com.cafarovceyxun.anamuslim.viewModels.HomeGuidesViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotSame
import kotlin.test.assertNull
import kotlin.test.assertSame

class GuidePlacesTest {

    @Test
    fun goingBackFindsTheSamePlace() {
        val places = GuidePlaces()
        val root = places.at(listOf("root"))
        places.at(listOf("root", "angels"))

        assertSame(root, places.at(listOf("root")))
    }

    @Test
    fun aPageOpenedAgainStartsFromTheTop() {
        val places = GuidePlaces()
        places.at(listOf("root"))
        val first = places.at(listOf("root", "angels"))
        places.at(listOf("root"))

        assertNotSame(first, places.at(listOf("root", "angels")))
    }

    @Test
    fun leavingForTheReaderReturnsToTheSameGuide() {
        val guides = HomeGuidesViewModel()
        guides.open(HomeGuideScreen.IMAN)
        guides.leave()
        assertNull(guides.opened)

        guides.returnToLeft()
        assertEquals(HomeGuideScreen.IMAN, guides.opened)
    }

    @Test
    fun closingAGuideIsNotUndoneByReturningHome() {
        val guides = HomeGuidesViewModel()
        guides.open(HomeGuideScreen.IMAN)
        guides.close()
        guides.returnToLeft()

        assertNull(guides.opened)
    }

    @Test
    fun fitrOpenedFromFastingClosesBackToFasting() {
        val guides = HomeGuidesViewModel()
        guides.open(HomeGuideScreen.FASTING)
        guides.openFitrFromFasting()
        assertEquals(HomeGuideScreen.ZAKAT, guides.opened)

        // Fitrədən hədisi açıb qayıdanda da yol itmir.
        guides.leave()
        guides.returnToLeft()
        guides.close()
        assertEquals(HomeGuideScreen.FASTING, guides.opened)

        guides.close()
        assertNull(guides.opened)
    }
}
