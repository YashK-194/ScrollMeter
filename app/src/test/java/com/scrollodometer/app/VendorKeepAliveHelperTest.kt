package com.scrollodometer.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VendorKeepAliveHelperTest {

    @Test
    fun testXiaomiVendorInstructions() {
        val info = VendorKeepAliveHelper.getKeepAliveInstructionsForManufacturer("Xiaomi")
        assertEquals("Xiaomi / Poco", info.vendorName)
        assertTrue(info.steps.isNotEmpty())
    }

    @Test
    fun testSamsungVendorInstructions() {
        val info = VendorKeepAliveHelper.getKeepAliveInstructionsForManufacturer("Samsung")
        assertEquals("Samsung", info.vendorName)
        assertTrue(info.steps.isNotEmpty())
    }

    @Test
    fun testOnePlusVendorInstructions() {
        val info = VendorKeepAliveHelper.getKeepAliveInstructionsForManufacturer("OnePlus")
        assertEquals("OnePlus / Oppo / Vivo / Realme", info.vendorName)
        assertTrue(info.steps.isNotEmpty())
    }

    @Test
    fun testPixelVendorInstructions() {
        val info = VendorKeepAliveHelper.getKeepAliveInstructionsForManufacturer("Google")
        assertEquals("Pixel", info.vendorName)
        assertTrue(info.steps.isNotEmpty())
    }

    @Test
    fun testHuaweiVendorInstructions() {
        val info = VendorKeepAliveHelper.getKeepAliveInstructionsForManufacturer("Huawei")
        assertEquals("Huawei / Honor", info.vendorName)
        assertTrue(info.steps.isNotEmpty())
    }

    @Test
    fun testGenericVendorInstructions() {
        val info = VendorKeepAliveHelper.getKeepAliveInstructionsForManufacturer("UnknownBrand")
        assertEquals("UnknownBrand", info.vendorName)
        assertTrue(info.steps.isNotEmpty())
    }
}
